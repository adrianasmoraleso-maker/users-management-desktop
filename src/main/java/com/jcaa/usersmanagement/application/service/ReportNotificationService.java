package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.NotifyReportUseCase;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.service.dto.command.NotifyReportCommand;
import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.application.service.support.FailureDescription;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.Objects;
import lombok.extern.java.Log;

/**
 * Notifica por correo electrónico que se generó un reporte. El mensaje incluye solo el nombre de la
 * consulta, la fecha, el formato y el número de registros: nunca credenciales ni datos del reporte.
 */
@Log
public final class ReportNotificationService implements NotifyReportUseCase {

  private static final String TEMPLATE_PATH = "/templates/report-generated.html";
  private static final String SUBJECT_PREFIX = "Reporte generado - ";
  private static final String DEFAULT_RECIPIENT_NAME = "Report Recipient";
  private static final String NO_RECIPIENT = "(not configured)";
  private static final DateTimeFormatter DATE_FORMAT =
          DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  private final EmailSenderPort emailSenderPort;
  private final String recipientEmail;
  private final String recipientName;

  public ReportNotificationService(
          final EmailSenderPort emailSenderPort,
          final String recipientEmail,
          final String recipientName) {
    this.emailSenderPort = Objects.requireNonNull(emailSenderPort, "emailSenderPort is required");
    this.recipientEmail = recipientEmail;
    this.recipientName =
            Objects.isNull(recipientName) || recipientName.isBlank()
                    ? DEFAULT_RECIPIENT_NAME
                    : recipientName;
  }

  @Override
  public NotificationOutcome execute(final NotifyReportCommand command) {
    if (Objects.isNull(recipientEmail) || recipientEmail.isBlank()) {
      return NotificationOutcome.failed(
              NO_RECIPIENT, "The notification recipient is not configured (report.notification.to).");
    }
    try {
      final ReportResult result = command.result();
      final EmailDestinationModel destination =
              new EmailDestinationModel(
                      recipientEmail,
                      recipientName,
                      SUBJECT_PREFIX + result.queryName(),
                      renderBody(result, command));
      emailSenderPort.send(destination);
      return NotificationOutcome.delivered(recipientEmail);
    } catch (final EmailSenderException exception) {
      log.warning("[ReportNotificationService] E-mail not sent: " + exception.getMessage());
      return NotificationOutcome.failed(recipientEmail, FailureDescription.of(exception));
    }
  }

  private String renderBody(final ReportResult result, final NotifyReportCommand command) {
    final Map<String, String> values =
            Map.of(
                    "queryName", result.queryName(),
                    "generatedAt", result.generatedAt().format(DATE_FORMAT),
                    "format", command.format().getLabel(),
                    "recordCount", String.valueOf(result.rowCount()));
    String body = loadTemplate();
    for (final Map.Entry<String, String> token : values.entrySet()) {
      body = body.replace("{{" + token.getKey() + "}}", token.getValue());
    }
    return body;
  }

  private String loadTemplate() {
    try (InputStream stream = getClass().getResourceAsStream(TEMPLATE_PATH)) {
      if (Objects.isNull(stream)) {
        throw EmailSenderException.becauseSendFailed(
                new IllegalStateException("Template not found: " + TEMPLATE_PATH));
      }
      return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (final IOException exception) {
      throw EmailSenderException.becauseSendFailed(exception);
    }
  }
}