package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.NotifyReportUseCase;
import com.jcaa.usersmanagement.application.port.in.RunReportUseCase;
import com.jcaa.usersmanagement.application.service.dto.command.ExportReportCommand;
import com.jcaa.usersmanagement.application.service.dto.command.NotifyReportCommand;
import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.application.service.dto.result.ExportOutcome;
import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import lombok.RequiredArgsConstructor;

/**
 * Punto de entrada de la funcionalidad de informes para la consola. Se limita a traducir las acciones de
 * la consola en llamadas a casos de uso; dado que {@link ReportResult} es un valor inmutable, se transmite
 * tal cual.
 */
@RequiredArgsConstructor
public final class ReportController {

  private final RunReportUseCase runReportUseCase;
  private final ExportReportUseCase exportReportUseCase;
  private final NotifyReportUseCase notifyReportUseCase;

  public ReportResult runReport(final RunReportQuery query) {
    return runReportUseCase.execute(query);
  }

  public ExportOutcome exportReport(final ReportResult result, final ExportFormat format) {
    return exportReportUseCase.execute(new ExportReportCommand(result, format));
  }

  public NotificationOutcome notifyReport(final ReportResult result, final ExportFormat format) {
    return notifyReportUseCase.execute(new NotifyReportCommand(result, format));
  }
}
