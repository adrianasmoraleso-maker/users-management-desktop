package com.jcaa.usersmanagement.domain.exception;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;

public final class ReportExportException extends DomainException {

  private static final String MESSAGE_FAILED = "The report could not be exported as %s.";

  private ReportExportException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static ReportExportException becauseExportFailed(
      final ExportFormat format, final Throwable cause) {
    return new ReportExportException(String.format(MESSAGE_FAILED, format.getLabel()), cause);
  }
}
