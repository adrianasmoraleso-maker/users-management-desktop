package com.jcaa.usersmanagement.domain.exception;

public final class ReportQueryException extends DomainException {

  private static final String MESSAGE_UNAVAILABLE =
      "The report database is not reachable. Check the report.db.* settings and your connection.";
  private static final String MESSAGE_QUERY_FAILED = "The query '%s' could not be executed.";

  private ReportQueryException(final String message, final Throwable cause) {
    super(message, cause);
  }

  public static ReportQueryException becauseDatabaseUnavailable(final Throwable cause) {
    return new ReportQueryException(MESSAGE_UNAVAILABLE, cause);
  }

  public static ReportQueryException becauseQueryFailed(
      final String queryName, final Throwable cause) {
    return new ReportQueryException(String.format(MESSAGE_QUERY_FAILED, queryName), cause);
  }
}
