package com.jcaa.usersmanagement.domain.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Tabla inmutable generada por una consulta de informe: contiene un nombre,
 * las etiquetas de las columnas, las filas y el momento en que fue generada.
 * Los valores de las celdas son objetos Java simples (String, Number, Boolean)
 * o {@code null}.
 */
public record ReportResult(
    String queryName, List<String> columns, List<List<Object>> rows, LocalDateTime generatedAt) {

  private static final String MESSAGE_ROW_SIZE =
      "Row %d has %d values but the report has %d columns.";

  public ReportResult {
    Objects.requireNonNull(generatedAt, "generatedAt must not be null");
    if (Objects.isNull(queryName) || queryName.isBlank()) {
      throw new IllegalArgumentException("queryName must not be blank.");
    }
    if (Objects.isNull(columns) || columns.isEmpty()) {
      throw new IllegalArgumentException("A report must have at least one column.");
    }
    Objects.requireNonNull(rows, "rows must not be null");
    columns = List.copyOf(columns);
    final List<List<Object>> copy = new ArrayList<>(rows.size());
    for (int index = 0; index < rows.size(); index++) {
      final List<Object> row = rows.get(index);
      if (row.size() != columns.size()) {
        throw new IllegalArgumentException(
            String.format(MESSAGE_ROW_SIZE, index + 1, row.size(), columns.size()));
      }
      copy.add(Collections.unmodifiableList(new ArrayList<>(row)));
    }
    rows = Collections.unmodifiableList(copy);
  }

  public int rowCount() {
    return rows.size();
  }

  public boolean isEmpty() {
    return rows.isEmpty();
  }
}
