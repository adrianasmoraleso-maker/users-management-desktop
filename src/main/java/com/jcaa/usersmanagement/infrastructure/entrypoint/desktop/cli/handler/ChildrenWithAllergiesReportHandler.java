package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import lombok.RequiredArgsConstructor;

/** Consulta CEA 12: niños con alergias registradas. */
@RequiredArgsConstructor
public final class ChildrenWithAllergiesReportHandler implements OperationHandler {

  private final ReportFlow reportFlow;
  private final ConsoleIO console;

  @Override
  public void handle() {
    reportFlow.run(RunReportQuery.childrenWithAllergies());
  }
}
