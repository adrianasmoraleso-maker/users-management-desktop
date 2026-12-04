package com.jcaa.usersmanagement.application.service.dto.result;

/** Resultado del intento de notificación, informado por separado de la exportación. */
public record NotificationOutcome(boolean sent, String recipient, String message) {

  public static NotificationOutcome delivered(final String recipient) {
    return new NotificationOutcome(true, recipient, "Notification sent to " + recipient + ".");
  }

  public static NotificationOutcome failed(final String recipient, final String reason) {
    return new NotificationOutcome(false, recipient, reason);
  }
}