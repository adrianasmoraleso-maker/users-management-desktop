package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import lombok.RequiredArgsConstructor;

/** Consulta CEA 39: niños alérgicos a una categoría de ingredientes (predeterminado: productos lácteos). */
@RequiredArgsConstructor
public final class AllergyCategoryReportHandler implements OperationHandler {

  private final ReportFlow reportFlow;
  private final ConsoleIO console;

  @Override
  public void handle() {
    reportFlow.run(RunReportQuery.childrenByAllergyCategory(ReportInputs.readCategory(console)));
  }
}
