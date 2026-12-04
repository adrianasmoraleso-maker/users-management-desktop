package com.jcaa.usersmanagement.application.service.dto.result;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import java.nio.file.Path;

/** Resultado de un intento de exportación, informado por separado de la notificación por correo electrónico. */
public record ExportOutcome(boolean success, ExportFormat format, Path file, String message) {

  public static ExportOutcome succeeded(final ExportFormat format, final Path file) {
    return new ExportOutcome(true, format, file, "File generated: " + file.toAbsolutePath());
  }

  public static ExportOutcome failed(final ExportFormat format, final String message) {
    return new ExportOutcome(false, format, null, message);
  }
}