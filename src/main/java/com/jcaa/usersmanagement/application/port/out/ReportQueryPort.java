package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.time.YearMonth;

/** Puerto de salida: las cinco consultas de reportes del CEA, implementadas contra la base de datos remota. */
public interface ReportQueryPort {

  /** CEA 2: detalles de un niño por número de matrícula. */
  ReportResult findChildDetails(String enrollmentNumber);

  /** CEA 9: número de días que un niño comió en la guardería durante un mes. */
  ReportResult countDaysEatenInMonth(String enrollmentNumber, YearMonth month);

  /** CEA 11: costo fijo más costo de comidas de un niño en un mes. */
  ReportResult calculateMonthlyCost(String enrollmentNumber, YearMonth month);

  /** CEA 12: niños con al menos una alergia registrada y sus alergias. */
  ReportResult findChildrenWithAllergies();

  /** CEA 39: niños alérgicos a cualquier ingrediente de la categoría dada (p. ej. "Lácteos"). */
  ReportResult findChildrenByAllergyCategory(String categoryName);
}