package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.command.NotifyReportCommand;
import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import jakarta.validation.constraints.NotNull;

public interface NotifyReportUseCase {

  /** Nunca lanza una excepción ante un fallo en el envío de correo electrónico: el fallo se notifica dentro del resultado. */
  NotificationOutcome execute(@NotNull NotifyReportCommand command);
}
