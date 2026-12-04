package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.application.service.dto.result.ExportOutcome;
import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.application.service.support.FailureDescription;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportQueryException;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ReportResultPrinter;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

/**
 * Flujo habitual de los cinco gestores de informes: ejecutar la consulta, imprimirla, exportarla (opcionalmente) y
 * notificar por correo electrónico (opcionalmente). Cada paso informa de su propio estado; por tanto, un fallo en la notificación
 * nunca oculta (ni elimina) un archivo que se ha exportado correctamente, y un fallo en la base de datos provoca el retorno al menú.
 */
@RequiredArgsConstructor
public final class ReportFlow {

  private static final int NO_EXPORT = 0;

  private final ReportController reportController;
  private final ConsoleIO console;
  private final ReportResultPrinter printer;

  public void run(final RunReportQuery query) {
    final ReportResult result;
    try {
      result = reportController.runReport(query);
    } catch (final ReportQueryException exception) {
      console.println("  [FAILED] The report could not be generated: " + FailureDescription.of(exception));
      console.println("  Returning to the main menu.");
      return;
    }

    printer.print(result);
    if (result.isEmpty()) {
      return;
    }

    final Optional<ExportFormat> format = askExportFormat();
    if (format.isEmpty()) {
      return;
    }
    final ExportOutcome exportOutcome = reportController.exportReport(result, format.get());
    printer.printExport(exportOutcome);

    if (exportOutcome.success() && askYesNo("Send an e-mail notification? (y/n): ")) {
      final NotificationOutcome notification = reportController.notifyReport(result, format.get());
      printer.printNotification(notification);
    }
  }

  private Optional<ExportFormat> askExportFormat() {
    console.println();
    console.println("  Export this report?");
    for (final ExportFormat format : ExportFormat.values()) {
      console.printf("    %d. %s%n", format.getMenuNumber(), format.getLabel());
    }
    console.printf("    %d. Do not export%n", NO_EXPORT);
    while (true) {
      final int choice = console.readInt("  Choose an option: ");
      if (choice == NO_EXPORT) {
        return Optional.empty();
      }
      final Optional<ExportFormat> format = ExportFormat.fromMenuNumber(choice);
      if (format.isPresent()) {
        return format;
      }
      console.println("  Invalid option. Choose 0, 1, 2 or 3.");
    }
  }

  private boolean askYesNo(final String prompt) {
    final String answer = console.readOptional(prompt).toLowerCase();
    return answer.startsWith("y") || answer.startsWith("s");
  }
}
