package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/** Utilidades de entrada por consola compartidas por los gestores de informes. */
final class ReportInputs {

  static final String DEFAULT_CATEGORY = "L\u00e1cteos";

  private ReportInputs() {}

  static String readEnrollment(final ConsoleIO console) {
    return console.readRequired("Enrollment number (e.g. N001): ");
  }

  static YearMonth readMonth(final ConsoleIO console) {
    while (true) {
      final String raw = console.readRequired("Month (yyyy-MM, e.g. 2026-11): ");
      try {
        return YearMonth.parse(raw);
      } catch (final DateTimeParseException ignored) {
        console.println("  Invalid month. Use the format yyyy-MM.");
      }
    }
  }

  static String readCategory(final ConsoleIO console) {
    final String raw = console.readOptional("Ingredient category [" + DEFAULT_CATEGORY + "]: ");
    return raw.isBlank() ? DEFAULT_CATEGORY : raw;
  }
}
