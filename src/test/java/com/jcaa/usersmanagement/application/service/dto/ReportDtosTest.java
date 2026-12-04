package com.jcaa.usersmanagement.application.service.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.application.service.dto.result.ExportOutcome;
import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.enums.ReportType;
import java.nio.file.Path;
import java.time.YearMonth;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Report DTOs")
class ReportDtosTest {

  @Test
  @DisplayName("RunReportQuery factories fill only the filters of each report")
  void shouldBuildQueriesWithTheirFilters() {
    final RunReportQuery details = RunReportQuery.childDetails("N001");
    assertEquals(ReportType.CHILD_DETAILS, details.type());
    assertEquals("N001", details.enrollmentNumber());
    assertNull(details.month());

    final RunReportQuery cost = RunReportQuery.monthlyCost("N002", YearMonth.of(2026, 11));
    assertEquals(ReportType.MONTHLY_COST, cost.type());
    assertEquals(YearMonth.of(2026, 11), cost.month());

    final RunReportQuery category = RunReportQuery.childrenByAllergyCategory("Lácteos");
    assertEquals("Lácteos", category.categoryName());
    assertNull(category.enrollmentNumber());

    assertEquals(
        ReportType.CHILDREN_WITH_ALLERGIES, RunReportQuery.childrenWithAllergies().type());
  }

  @Test
  @DisplayName("RunReportQuery requires a type")
  void shouldRequireType() {
    assertThrows(NullPointerException.class, () -> new RunReportQuery(null, null, null, null));
  }

  @Test
  @DisplayName("ExportOutcome and NotificationOutcome expose success and failure")
  void shouldBuildOutcomes() {
    final ExportOutcome ok = ExportOutcome.succeeded(ExportFormat.PDF, Path.of("reports", "r.pdf"));
    assertTrue(ok.success());
    assertEquals(ExportFormat.PDF, ok.format());

    final ExportOutcome ko = ExportOutcome.failed(ExportFormat.JSON, "disk full");
    assertFalse(ko.success());
    assertNull(ko.file());

    assertTrue(NotificationOutcome.delivered("a@b.c").sent());
    assertFalse(NotificationOutcome.failed("a@b.c", "SMTP down").sent());
  }
}
