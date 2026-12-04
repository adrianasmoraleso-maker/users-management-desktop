package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import lombok.RequiredArgsConstructor;

/** Consulta CEA 9: días que un niño comió en la guardería durante un mes. */
@RequiredArgsConstructor
public final class DaysEatenReportHandler implements OperationHandler {

  private final ReportFlow reportFlow;
  private final ConsoleIO console;

  @Override
  public void handle() {
    final String enrollment = ReportInputs.readEnrollment(console);
    reportFlow.run(
        RunReportQuery.daysEatenInMonth(enrollment, ReportInputs.readMonth(console)));
  }
}
