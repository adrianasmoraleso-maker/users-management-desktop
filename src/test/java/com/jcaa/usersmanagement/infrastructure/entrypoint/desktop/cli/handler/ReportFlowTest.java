package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.application.service.dto.result.ExportOutcome;
import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportQueryException;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportResultPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ReportFlow (console)")
class ReportFlowTest {

  private static final ReportResult RESULT =
      new ReportResult(
          "CEA 12 - Children with registered allergies",
          List.of("matricula", "nino"),
          List.of(List.of("N001", "Mateo Pérez"), List.of("N002", "Valeria Rojas")),
          LocalDateTime.of(2026, 12, 1, 10, 0));

  private final List<String> events = new ArrayList<>();
  private final ByteArrayOutputStream captured = new ByteArrayOutputStream();

  private ReportFlow flow(
      final String input,
      final ReportResult runResult,
      final boolean databaseDown,
      final boolean exportOk,
      final boolean mailOk) {
    final ConsoleIO console =
        new ConsoleIO(new Scanner(input), new PrintStream(captured, true, StandardCharsets.UTF_8));
    final ReportController controller =
        new ReportController(
            query -> {
              events.add("run");
              if (databaseDown) {
                throw ReportQueryException.becauseDatabaseUnavailable(
                    new RuntimeException("Communications link failure"));
              }
              return runResult;
            },
            command -> {
              events.add("export:" + command.format());
              return exportOk
                  ? ExportOutcome.succeeded(command.format(), Path.of("reports", "r.pdf"))
                  : ExportOutcome.failed(command.format(), "disk full");
            },
            command -> {
              events.add("notify");
              return mailOk
                  ? NotificationOutcome.delivered("test@example.com")
                  : NotificationOutcome.failed("test@example.com", "SMTP authentication failed");
            });
    return new ReportFlow(controller, console, new ReportResultPrinter(console));
  }

  private String output() {
    return captured.toString(StandardCharsets.UTF_8);
  }

  @Test
  @DisplayName("database down: shows the failure and returns to the menu without exporting")
  void shouldReturnToMenuWhenDatabaseIsDown() {
    flow("", RESULT, true, true, true).run(RunReportQuery.childrenWithAllergies());

    assertEquals(List.of("run"), events);
    assertTrue(output().contains("could not be generated"));
    assertTrue(output().contains("Communications link failure"));
    assertTrue(output().contains("Returning to the main menu"));
  }

  @Test
  @DisplayName("prints the table, exports to PDF and sends the notification")
  void shouldExportAndNotify() {
    flow("3\ny\n", RESULT, false, true, true).run(RunReportQuery.childrenWithAllergies());

    assertEquals(List.of("run", "export:PDF", "notify"), events);
    assertTrue(output().contains("N001"));
    assertTrue(output().contains("Mateo Pérez"));
    assertTrue(output().contains("[OK]     Export (PDF)"));
    assertTrue(output().contains("[OK]     E-mail notification"));
  }

  @Test
  @DisplayName("failed e-mail: the export result and the notification status are shown separately")
  void shouldShowExportAndNotificationStatusSeparately() {
    flow("1\ny\n", RESULT, false, true, false).run(RunReportQuery.childrenWithAllergies());

    assertTrue(output().contains("[OK]     Export (JSON)"));
    assertTrue(output().contains("[FAILED] E-mail notification: SMTP authentication failed"));
  }

  @Test
  @DisplayName("a failed export does not offer the notification")
  void shouldNotNotifyWhenExportFails() {
    flow("2\n", RESULT, false, false, true).run(RunReportQuery.childrenWithAllergies());

    assertEquals(List.of("run", "export:EXCEL"), events);
    assertTrue(output().contains("[FAILED] Export (Excel): disk full"));
  }

  @Test
  @DisplayName("choosing 0 skips the export; an invalid option asks again")
  void shouldSkipExport() {
    flow("0\n", RESULT, false, true, true).run(RunReportQuery.childrenWithAllergies());
    assertEquals(List.of("run"), events);

    events.clear();
    flow("9\n0\n", RESULT, false, true, true).run(RunReportQuery.childrenWithAllergies());
    assertEquals(List.of("run"), events);
    assertTrue(output().contains("Invalid option"));
  }

  @Test
  @DisplayName("an empty result is printed and nothing is offered")
  void shouldNotOfferExportForEmptyResult() {
    final ReportResult empty = new ReportResult("CEA 02", List.of("a"), List.of(), RESULT.generatedAt());

    flow("", empty, false, true, true).run(RunReportQuery.childDetails("NOPE"));

    assertEquals(List.of("run"), events);
    assertTrue(output().contains("No records were found"));
    assertFalse(output().contains("Export this report?"));
  }
}
