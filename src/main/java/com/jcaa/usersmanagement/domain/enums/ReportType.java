package com.jcaa.usersmanagement.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Las cinco consultas del CEA (caso de la guardería) expuestas como reportes. */
@Getter
@RequiredArgsConstructor
public enum ReportType {
  CHILD_DETAILS(2, "Detalles de un niño por matrícula"),
  DAYS_EATEN_IN_MONTH(9, "Días que un niño comió en la guardería durante un mes"),
  MONTHLY_COST(11, "Costo mensual total de un niño"),
  CHILDREN_WITH_ALLERGIES(12, "Niños con alergias registradas"),
  CHILDREN_BY_ALLERGY_CATEGORY(39, "Niños con alergia a una categoría de ingredientes");

  private final int ceaQueryNumber;
  private final String title;

  /** Nombre usado en los nombres de archivo, la consola y el correo de notificación. */
  public String displayName() {
    return String.format("CEA %02d - %s", ceaQueryNumber, title);
  }
}