package com.jcaa.usersmanagement.application.service.dto.command;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.util.Objects;

public record NotifyReportCommand(ReportResult result, ExportFormat format) {

  public NotifyReportCommand {
    Objects.requireNonNull(result, "result must not be null");
    Objects.requireNonNull(format, "format must not be null");
  }
}
