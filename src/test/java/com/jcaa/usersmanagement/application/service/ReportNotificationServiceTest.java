package com.jcaa.usersmanagement.application.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.service.dto.command.NotifyReportCommand;
import com.jcaa.usersmanagement.application.service.dto.result.NotificationOutcome;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.EmailSenderException;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ReportNotificationService")
class ReportNotificationServiceTest {

  private static final ReportResult RESULT =
      new ReportResult(
          "CEA 12 - Children with registered allergies",
          List.of("a"),
          List.of(List.of("x"), List.of("y"), List.of("z")),
          LocalDateTime.of(2026, 12, 1, 9, 15, 30));

  private static final class CapturingSender implements EmailSenderPort {
    private final List<EmailDestinationModel> sent = new ArrayList<>();
    private boolean failing;

    @Override
    public void send(final EmailDestinationModel destination) {
      if (failing) {
        throw EmailSenderException.becauseSmtpFailed(destination.getDestinationEmail(), "535 auth");
      }
      sent.add(destination);
    }
  }

  @Test
  @DisplayName("sends query name, date, format and record count (and nothing sensitive)")
  void shouldSendTheFourRequiredFields() {
    final CapturingSender sender = new CapturingSender();
    final ReportNotificationService service =
        new ReportNotificationService(sender, "test@example.com", "Test Account");

    final NotificationOutcome outcome =
        service.execute(new NotifyReportCommand(RESULT, ExportFormat.EXCEL));

    assertTrue(outcome.sent());
    assertEquals(1, sender.sent.size());
    final EmailDestinationModel email = sender.sent.get(0);
    assertEquals("test@example.com", email.getDestinationEmail());
    assertTrue(email.getSubject().contains("CEA 12"));
    assertTrue(email.getBody().contains("CEA 12 - Children with registered allergies"));
    assertTrue(email.getBody().contains("2026-12-01 09:15:30"));
    assertTrue(email.getBody().contains("Excel"));
    assertTrue(email.getBody().contains("3"));
    assertFalse(email.getBody().contains("{{"));
  }

  @Test
  @DisplayName("a failing SMTP provider is reported in the outcome, not thrown")
  void shouldReportSmtpFailure() {
    final CapturingSender sender = new CapturingSender();
    sender.failing = true;
    final ReportNotificationService service =
        new ReportNotificationService(sender, "test@example.com", "Test Account");

    final NotificationOutcome outcome =
        service.execute(new NotifyReportCommand(RESULT, ExportFormat.PDF));

    assertFalse(outcome.sent());
    assertTrue(outcome.message().contains("535 auth"));
  }

  @Test
  @DisplayName("fails gracefully when the recipient is not configured")
  void shouldFailWithoutRecipient() {
    final CapturingSender sender = new CapturingSender();
    final ReportNotificationService service = new ReportNotificationService(sender, " ", null);

    final NotificationOutcome outcome =
        service.execute(new NotifyReportCommand(RESULT, ExportFormat.JSON));

    assertFalse(outcome.sent());
    assertTrue(outcome.message().contains("report.notification.to"));
    assertEquals(0, sender.sent.size());
  }
}
