package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import com.jcaa.usersmanagement.application.port.out.ReportQueryPort;
import com.jcaa.usersmanagement.domain.exception.ReportQueryException;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.ConnectionProvider;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import com.jcaa.usersmanagement.domain.enums.ReportType;

/**
 * Implementación JDBC de las cinco consultas de reportes del CEA (sin ORM). Todo valor digitado por
 * el usuario se enlaza mediante un {@link PreparedStatement}; no se construye SQL concatenando
 * entradas del usuario.
 */
@RequiredArgsConstructor
public final class ReportRepositoryJdbc implements ReportQueryPort {

  private static final String NAME_CHILD_DETAILS = ReportType.CHILD_DETAILS.displayName();
  private static final String NAME_DAYS_EATEN = ReportType.DAYS_EATEN_IN_MONTH.displayName();
  private static final String NAME_MONTHLY_COST = ReportType.MONTHLY_COST.displayName();
  private static final String NAME_ALLERGIES = ReportType.CHILDREN_WITH_ALLERGIES.displayName();
  private static final String NAME_ALLERGY_CATEGORY =
          ReportType.CHILDREN_BY_ALLERGY_CATEGORY.displayName();

  // CEA 2 — filtro por número de matrícula.
  private static final String SQL_CHILD_DETAILS =
          """
          SELECT n.matricula,
                 CONCAT_WS(' ', n.primer_nombre, n.segundo_nombre, n.primer_apellido, n.segundo_apellido) AS nino,
                 n.fecha_nacimiento, n.fecha_ingreso, n.fecha_baja
          FROM nino AS n
          WHERE n.matricula = ?
          """;

  // CEA 9 — agregación (COUNT DISTINCT) filtrada por niño y mes.
  private static final String SQL_DAYS_EATEN =
          """
          SELECT n.matricula, ? AS mes, COUNT(DISTINCT c.fecha) AS dias_comidos
          FROM nino AS n
          LEFT JOIN consumo_menu AS c
                 ON c.matricula = n.matricula AND c.fecha BETWEEN ? AND ?
          WHERE n.matricula = ?
          GROUP BY n.matricula
          """;

  // CEA 11 — costo fijo + días comidos x tarifa diaria de comida (tarifa vigente al final del mes).
  private static final String SQL_MONTHLY_COST =
          """
          SELECT n.matricula,
                 CONCAT_WS(' ', n.primer_nombre, n.primer_apellido) AS nino,
                 ? AS mes,
                 t.costo_fijo_mensual,
                 COUNT(DISTINCT c.fecha) AS dias_comidos,
                 t.tarifa_diaria_comida,
                 t.costo_fijo_mensual + COUNT(DISTINCT c.fecha) * t.tarifa_diaria_comida
                   AS costo_mensual_total
          FROM nino AS n
          LEFT JOIN consumo_menu AS c
                 ON c.matricula = n.matricula AND c.fecha BETWEEN ? AND ?
          JOIN tarifa_vigencia AS t
                 ON t.vigente_desde = (SELECT MAX(t2.vigente_desde)
                                       FROM tarifa_vigencia AS t2
                                       WHERE t2.vigente_desde <= ?)
          WHERE n.matricula = ?
          GROUP BY n.matricula, n.primer_nombre, n.primer_apellido,
                   t.costo_fijo_mensual, t.tarifa_diaria_comida
          """;

  // CEA 12 — join + agregación (COUNT y GROUP_CONCAT).
  private static final String SQL_CHILDREN_WITH_ALLERGIES =
          """
          SELECT n.matricula,
                 CONCAT_WS(' ', n.primer_nombre, n.segundo_nombre, n.primer_apellido, n.segundo_apellido) AS nino,
                 COUNT(a.ingrediente) AS total_alergias,
                 GROUP_CONCAT(a.ingrediente ORDER BY a.ingrediente SEPARATOR ', ') AS alergias
          FROM nino AS n
          JOIN nino_alergia AS a ON a.matricula = n.matricula
          GROUP BY n.matricula, n.primer_nombre, n.segundo_nombre, n.primer_apellido, n.segundo_apellido
          ORDER BY n.matricula
          """;

  // CEA 39 — join de cuatro tablas filtrado por categoría de ingrediente.
  private static final String SQL_ALLERGY_CATEGORY =
          """
          SELECT n.matricula,
                 CONCAT_WS(' ', n.primer_nombre, n.segundo_nombre, n.primer_apellido, n.segundo_apellido) AS nino,
                 a.ingrediente,
                 ci.nombre AS categoria
          FROM nino AS n
          JOIN nino_alergia AS a ON a.matricula = n.matricula
          JOIN ingrediente AS i ON i.nombre = a.ingrediente
          JOIN categoria_ingrediente AS ci ON ci.id_categoria = i.id_categoria
          WHERE ci.nombre = ?
          ORDER BY n.matricula, a.ingrediente
          """;

  private final ConnectionProvider connectionProvider;

  @Override
  public ReportResult findChildDetails(final String enrollmentNumber) {
    return execute(NAME_CHILD_DETAILS, SQL_CHILD_DETAILS, statement -> statement.setString(1, enrollmentNumber));
  }

  @Override
  public ReportResult countDaysEatenInMonth(final String enrollmentNumber, final YearMonth month) {
    return execute(
            NAME_DAYS_EATEN,
            SQL_DAYS_EATEN,
            statement -> {
              statement.setString(1, month.toString());
              statement.setDate(2, Date.valueOf(month.atDay(1)));
              statement.setDate(3, Date.valueOf(month.atEndOfMonth()));
              statement.setString(4, enrollmentNumber);
            });
  }

  @Override
  public ReportResult calculateMonthlyCost(final String enrollmentNumber, final YearMonth month) {
    return execute(
            NAME_MONTHLY_COST,
            SQL_MONTHLY_COST,
            statement -> {
              statement.setString(1, month.toString());
              statement.setDate(2, Date.valueOf(month.atDay(1)));
              statement.setDate(3, Date.valueOf(month.atEndOfMonth()));
              statement.setDate(4, Date.valueOf(month.atEndOfMonth()));
              statement.setString(5, enrollmentNumber);
            });
  }

  @Override
  public ReportResult findChildrenWithAllergies() {
    return execute(NAME_ALLERGIES, SQL_CHILDREN_WITH_ALLERGIES, statement -> {});
  }

  @Override
  public ReportResult findChildrenByAllergyCategory(final String categoryName) {
    return execute(NAME_ALLERGY_CATEGORY, SQL_ALLERGY_CATEGORY, statement -> statement.setString(1, categoryName));
  }

  private ReportResult execute(
          final String queryName, final String sql, final StatementBinder binder) {
    try (Connection connection = connectionProvider.open();
         PreparedStatement statement = connection.prepareStatement(sql)) {
      binder.bind(statement);
      try (ResultSet resultSet = statement.executeQuery()) {
        return toReportResult(queryName, resultSet);
      }
    } catch (final SQLException exception) {
      throw ReportQueryException.becauseQueryFailed(queryName, exception);
    }
  }

  private static ReportResult toReportResult(final String queryName, final ResultSet resultSet)
          throws SQLException {
    final ResultSetMetaData metadata = resultSet.getMetaData();
    final int columnCount = metadata.getColumnCount();
    final List<String> columns = new ArrayList<>(columnCount);
    for (int index = 1; index <= columnCount; index++) {
      columns.add(metadata.getColumnLabel(index));
    }
    final List<List<Object>> rows = new ArrayList<>();
    while (resultSet.next()) {
      final List<Object> row = new ArrayList<>(columnCount);
      for (int index = 1; index <= columnCount; index++) {
        row.add(normalize(resultSet.getObject(index)));
      }
      rows.add(row);
    }
    return new ReportResult(queryName, columns, rows, LocalDateTime.now());
  }

  /** Conserva números, booleanos y texto; convierte fechas, horas y arreglos de bytes en texto. */
  static Object normalize(final Object value) {
    if (Objects.isNull(value)
            || value instanceof Number
            || value instanceof Boolean
            || value instanceof String) {
      return value;
    }
    if (value instanceof Timestamp timestamp) {
      return timestamp.toLocalDateTime().toString().replace('T', ' ');
    }
    if (value instanceof Date date) {
      return date.toLocalDate().toString();
    }
    if (value instanceof Time time) {
      return time.toLocalTime().toString();
    }
    if (value instanceof byte[] bytes) {
      return new String(bytes, StandardCharsets.UTF_8);
    }
    if (value instanceof TemporalAccessor) {
      return value.toString().replace('T', ' ');
    }
    return value.toString();
  }

  @FunctionalInterface
  private interface StatementBinder {
    void bind(PreparedStatement statement) throws SQLException;
  }
}