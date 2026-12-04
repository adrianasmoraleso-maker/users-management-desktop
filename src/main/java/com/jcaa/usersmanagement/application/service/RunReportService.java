package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.RunReportUseCase;
import com.jcaa.usersmanagement.application.port.out.ReportQueryPort;
import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.time.YearMonth;
import java.util.Objects;
import lombok.RequiredArgsConstructor;

/** Ejecuta uno de los cinco reportes del CEA, verificando que se hayan proporcionado los filtros que necesita. */
@RequiredArgsConstructor
public final class RunReportService implements RunReportUseCase {

  private final ReportQueryPort reportQueryPort;

  @Override
  public ReportResult execute(final RunReportQuery query) {
    return switch (query.type()) {
      case CHILD_DETAILS -> reportQueryPort.findChildDetails(requireEnrollment(query));
      case DAYS_EATEN_IN_MONTH ->
              reportQueryPort.countDaysEatenInMonth(requireEnrollment(query), requireMonth(query));
      case MONTHLY_COST ->
              reportQueryPort.calculateMonthlyCost(requireEnrollment(query), requireMonth(query));
      case CHILDREN_WITH_ALLERGIES -> reportQueryPort.findChildrenWithAllergies();
      case CHILDREN_BY_ALLERGY_CATEGORY ->
              reportQueryPort.findChildrenByAllergyCategory(requireCategory(query));
    };
  }

  private static String requireEnrollment(final RunReportQuery query) {
    return requireText(query.enrollmentNumber(), "The enrollment number is required.");
  }

  private static String requireCategory(final RunReportQuery query) {
    return requireText(query.categoryName(), "The ingredient category is required.");
  }

  private static YearMonth requireMonth(final RunReportQuery query) {
    if (Objects.isNull(query.month())) {
      throw new IllegalArgumentException("The month (yyyy-MM) is required.");
    }
    return query.month();
  }

  private static String requireText(final String value, final String message) {
    if (Objects.isNull(value) || value.isBlank()) {
      throw new IllegalArgumentException(message);
    }
    return value.trim();
  }
}