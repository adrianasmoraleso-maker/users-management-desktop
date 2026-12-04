package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.application.service.dto.command.ExportReportCommand;
import com.jcaa.usersmanagement.application.service.dto.result.ExportOutcome;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ExportReportService (Strategy context)")
class ExportReportServiceTest {

  private static final Path DIRECTORY = Path.of("reports");
  private static final ReportResult RESULT =
      new ReportResult("CEA 12", List.of("a"), List.of(List.of("x")), LocalDateTime.of(2026, 12, 1, 9, 0));

  private static ReportExportStrategy strategy(final ExportFormat format, final boolean fails) {
    return new ReportExportStrategy() {
      @Override
      public ExportFormat format() {
        return format;
      }

      @Override
      public Path export(final ReportResult result, final Path outputDirectory) {
        if (fails) {
          throw ReportExportException.becauseExportFailed(format, new RuntimeException("disk full"));
        }
        return outputDirectory.resolve("report." + format.getExtension());
      }
    };
  }

  @Test
  @DisplayName("uses the strategy that matches the requested format")
  void shouldDelegateToTheMatchingStrategy() {
    final ExportReportService service =
        new ExportReportService(
            List.of(strategy(ExportFormat.JSON, false), strategy(ExportFormat.PDF, false)),
            DIRECTORY);

    final ExportOutcome pdf = service.execute(new ExportReportCommand(RESULT, ExportFormat.PDF));
    final ExportOutcome json = service.execute(new ExportReportCommand(RESULT, ExportFormat.JSON));

    assertTrue(pdf.success());
    assertEquals(DIRECTORY.resolve("report.pdf"), pdf.file());
    assertEquals(DIRECTORY.resolve("report.json"), json.file());
  }

  @Test
  @DisplayName("reports a failed export in the outcome instead of throwing")
  void shouldReportExportFailureInOutcome() {
    final ExportReportService service =
        new ExportReportService(List.of(strategy(ExportFormat.EXCEL, true)), DIRECTORY);

    final ExportOutcome outcome =
        service.execute(new ExportReportCommand(RESULT, ExportFormat.EXCEL));

    assertFalse(outcome.success());
    assertTrue(outcome.message().contains("Excel"));
    assertTrue(outcome.message().contains("disk full"));
  }

  @Test
  @DisplayName("a missing export library (LinkageError) fails only that export")
  void shouldSurviveMissingLibrary() {
    final ReportExportStrategy broken =
        new ReportExportStrategy() {
          @Override
          public ExportFormat format() {
            return ExportFormat.EXCEL;
          }

          @Override
          public Path export(final ReportResult result, final Path outputDirectory) {
            throw new NoClassDefFoundError("org/apache/poi/xssf/usermodel/XSSFWorkbook");
          }
        };
    final ExportReportService service = new ExportReportService(List.of(broken), DIRECTORY);

    final ExportOutcome outcome =
        service.execute(new ExportReportCommand(RESULT, ExportFormat.EXCEL));

    assertFalse(outcome.success());
    assertTrue(outcome.message().contains("Unexpected error while exporting"));
  }

  @Test
  @DisplayName("reports a format without a registered strategy")
  void shouldReportMissingStrategy() {
    final ExportReportService service = new ExportReportService(List.of(), DIRECTORY);

    final ExportOutcome outcome = service.execute(new ExportReportCommand(RESULT, ExportFormat.PDF));

    assertFalse(outcome.success());
    assertTrue(outcome.message().contains("PDF"));
  }
}
