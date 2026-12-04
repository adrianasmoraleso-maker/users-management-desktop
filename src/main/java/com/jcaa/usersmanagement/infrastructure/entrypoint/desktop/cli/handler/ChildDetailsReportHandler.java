package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import lombok.RequiredArgsConstructor;

/** Consulta CEA 2: detalles de un menor según su número de inscripción. */
@RequiredArgsConstructor
public final class ChildDetailsReportHandler implements OperationHandler {

  private final ReportFlow reportFlow;
  private final ConsoleIO console;

  @Override
  public void handle() {
    reportFlow.run(RunReportQuery.childDetails(ReportInputs.readEnrollment(console)));
  }
}
