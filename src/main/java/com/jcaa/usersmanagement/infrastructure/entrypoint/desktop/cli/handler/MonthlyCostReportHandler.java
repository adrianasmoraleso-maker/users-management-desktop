package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;
import lombok.RequiredArgsConstructor;

/** Consulta CEA 11: coste mensual total (coste fijo + comidas) de un niño. */
@RequiredArgsConstructor
public final class MonthlyCostReportHandler implements OperationHandler {

  private final ReportFlow reportFlow;
  private final ConsoleIO console;

  @Override
  public void handle() {
    final String enrollment = ReportInputs.readEnrollment(console);
    reportFlow.run(RunReportQuery.monthlyCost(enrollment, ReportInputs.readMonth(console)));
  }
}
