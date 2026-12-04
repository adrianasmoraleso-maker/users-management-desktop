package com.jcaa.usersmanagement.application.service.support;

import java.util.Objects;

/** Construye una descripción breve y sin contraseñas de un fallo: su mensaje más su causa raíz. */
public final class FailureDescription {

  private FailureDescription() {}

  public static String of(final Throwable failure) {
    final String message = Objects.requireNonNullElse(failure.getMessage(), failure.getClass().getSimpleName());
    final Throwable root = rootCauseOf(failure);
    if (root == failure) {
      return message;
    }
    final String rootMessage =
            Objects.requireNonNullElse(root.getMessage(), root.getClass().getSimpleName());
    return message + " Cause: " + firstLine(rootMessage);
  }

  private static Throwable rootCauseOf(final Throwable failure) {
    Throwable current = failure;
    while (Objects.nonNull(current.getCause()) && current.getCause() != current) {
      current = current.getCause();
    }
    return current;
  }

  private static String firstLine(final String text) {
    final int lineBreak = text.indexOf('\n');
    return lineBreak < 0 ? text : text.substring(0, lineBreak);
  }
}