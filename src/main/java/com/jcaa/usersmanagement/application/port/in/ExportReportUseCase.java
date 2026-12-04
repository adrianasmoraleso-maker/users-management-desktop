package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.command.ExportReportCommand;
import com.jcaa.usersmanagement.application.service.dto.result.ExportOutcome;
import jakarta.validation.constraints.NotNull;

public interface ExportReportUseCase {

  /** Nunca lanza una excepción ante un fallo de exportación: el fallo se notifica dentro del resultado. */
  ExportOutcome execute(@NotNull ExportReportCommand command);
}
