package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.jcaa.usersmanagement.application.port.out.ReportQueryPort;
import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.domain.enums.ReportType;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("RunReportService")
class RunReportServiceTest {

  /** Puerto de salida simulado que registra qué consulta se realizó y con qué filtros. */
  private static final class RecordingQueryPort implements ReportQueryPort {
    private final List<String> calls = new ArrayList<>();

    private ReportResult answer(final String name) {
      return new ReportResult(name, List.of("c"), List.of(), LocalDateTime.of(2026, 12, 1, 8, 0));
    }

    @Override
    public ReportResult findChildDetails(final String enrollmentNumber) {
      calls.add("details:" + enrollmentNumber);
      return answer("details");
    }

    @Override
    public ReportResult countDaysEatenInMonth(final String enrollmentNumber, final YearMonth month) {
      calls.add("days:" + enrollmentNumber + ":" + month);
      return answer("days");
    }

    @Override
    public ReportResult calculateMonthlyCost(final String enrollmentNumber, final YearMonth month) {
      calls.add("cost:" + enrollmentNumber + ":" + month);
      return answer("cost");
    }

    @Override
    public ReportResult findChildrenWithAllergies() {
      calls.add("allergies");
      return answer("allergies");
    }

    @Override
    public ReportResult findChildrenByAllergyCategory(final String categoryName) {
      calls.add("category:" + categoryName);
      return answer("category");
    }
  }

  private RecordingQueryPort port;
  private RunReportService service;

  @BeforeEach
  void setUp() {
    port = new RecordingQueryPort();
    service = new RunReportService(port);
  }

  @Test
  @DisplayName("routes every report type to its query with the right filters")
  void shouldRouteEachReportType() {
    service.execute(RunReportQuery.childDetails(" N001 "));
    service.execute(RunReportQuery.daysEatenInMonth("N001", YearMonth.of(2026, 11)));
    service.execute(RunReportQuery.monthlyCost("N002", YearMonth.of(2026, 11)));
    service.execute(RunReportQuery.childrenWithAllergies());
    service.execute(RunReportQuery.childrenByAllergyCategory("Lácteos"));

    assertEquals(
        List.of(
            "details:N001",
            "days:N001:2026-11",
            "cost:N002:2026-11",
            "allergies",
            "category:Lácteos"),
        port.calls);
  }

  @Test
  @DisplayName("fails when a required filter is missing")
  void shouldFailWhenFilterIsMissing() {
    assertThrows(
        IllegalArgumentException.class, () -> service.execute(RunReportQuery.childDetails(" ")));
    assertThrows(
        IllegalArgumentException.class,
        () -> service.execute(RunReportQuery.daysEatenInMonth("N001", null)));
    assertThrows(
        IllegalArgumentException.class,
        () -> service.execute(RunReportQuery.childrenByAllergyCategory(null)));
    assertEquals(0, port.calls.size());
  }

  @Test
  @DisplayName("covers every ReportType (a new type must be routed)")
  void shouldHandleAllReportTypes() {
    assertEquals(5, ReportType.values().length);
  }
}
