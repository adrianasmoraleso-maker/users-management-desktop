package com.jcaa.usersmanagement.application.service.dto.query;

import com.jcaa.usersmanagement.domain.enums.ReportType;
import java.time.YearMonth;
import java.util.Objects;

/**
 * Solicitud para ejecutar uno de los reportes del CEA. Solo se llenan los filtros que necesita el
 * {@link ReportType} elegido; el resto son {@code null}.
 */
public record RunReportQuery(
        ReportType type, String enrollmentNumber, YearMonth month, String categoryName) {

  public RunReportQuery {
    Objects.requireNonNull(type, "type must not be null");
  }

  public static RunReportQuery childDetails(final String enrollmentNumber) {
    return new RunReportQuery(ReportType.CHILD_DETAILS, enrollmentNumber, null, null);
  }

  public static RunReportQuery daysEatenInMonth(
          final String enrollmentNumber, final YearMonth month) {
    return new RunReportQuery(ReportType.DAYS_EATEN_IN_MONTH, enrollmentNumber, month, null);
  }

  public static RunReportQuery monthlyCost(final String enrollmentNumber, final YearMonth month) {
    return new RunReportQuery(ReportType.MONTHLY_COST, enrollmentNumber, month, null);
  }

  public static RunReportQuery childrenWithAllergies() {
    return new RunReportQuery(ReportType.CHILDREN_WITH_ALLERGIES, null, null, null);
  }

  public static RunReportQuery childrenByAllergyCategory(final String categoryName) {
    return new RunReportQuery(ReportType.CHILDREN_BY_ALLERGY_CATEGORY, null, null, categoryName);
  }
}