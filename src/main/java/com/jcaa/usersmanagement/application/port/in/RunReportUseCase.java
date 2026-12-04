package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.service.dto.query.RunReportQuery;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import jakarta.validation.constraints.NotNull;

public interface RunReportUseCase {

  ReportResult execute(@NotNull RunReportQuery query);
}
