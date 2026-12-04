package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io;

import com.jcaa.usersmanagement.application.service.dto.result.ExportOutcome;
import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class ReportResultPrinter {

  private static final int MAX_COLUMN_WIDTH = 34;
  private static final String EMPTY_VALUE = "-";
  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final ConsoleIO console;

  public void print(final ReportResult result) {
    console.println();
    console.println("  " + result.queryName());
    console.printf(
        "  Generated at: %s | Records: %d%n",
        result.generatedAt().format(DATE_FORMAT), result.rowCount());
    if (result.isEmpty()) {
      console.println("  No records were found for the given filters.");
      return;
    }
    final int[] widths = columnWidths(result);
    final String separator = separator(widths);
    console.println(separator);
    console.println(formatRow(result.columns().stream().map(label -> (Object) label).toList(), widths));
    console.println(separator);
    result.rows().forEach(row -> console.println(formatRow(row, widths)));
    console.println(separator);
  }

  public void printExport(final ExportOutcome outcome) {
    final String status = outcome.success() ? "[OK]    " : "[FAILED]";
    console.printf("  %s Export (%s): %s%n", status, outcome.format().getLabel(), outcome.message());
  }

  public void printNotification(final NotificationOutcome outcome) {
    final String status = outcome.sent() ? "[OK]    " : "[FAILED]";
    console.printf("  %s E-mail notification: %s%n", status, outcome.message());
  }

  private static int[] columnWidths(final ReportResult result) {
    final int[] widths = new int[result.columns().size()];
    for (int column = 0; column < widths.length; column++) {
      widths[column] = result.columns().get(column).length();
    }
    for (final List<Object> row : result.rows()) {
      for (int column = 0; column < widths.length; column++) {
        widths[column] = Math.max(widths[column], cell(row.get(column)).length());
      }
    }
    for (int column = 0; column < widths.length; column++) {
      widths[column] = Math.min(widths[column], MAX_COLUMN_WIDTH);
    }
    return widths;
  }

  private static String separator(final int[] widths) {
    final StringBuilder line = new StringBuilder("  +");
    for (final int width : widths) {
      line.append("-".repeat(width + 2)).append('+');
    }
    return line.toString();
  }

  private static String formatRow(final List<Object> values, final int[] widths) {
    final StringBuilder line = new StringBuilder("  |");
    for (int column = 0; column < widths.length; column++) {
      final String text = fit(cell(values.get(column)), widths[column]);
      line.append(' ').append(String.format("%-" + widths[column] + "s", text)).append(" |");
    }
    return line.toString();
  }

  private static String cell(final Object value) {
    return Objects.isNull(value) ? EMPTY_VALUE : value.toString();
  }

  private static String fit(final String text, final int width) {
    return text.length() <= width ? text : text.substring(0, Math.max(0, width - 3)) + "...";
  }
}
