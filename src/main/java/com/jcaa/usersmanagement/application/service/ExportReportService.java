package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.application.service.dto.command.ExportReportCommand;
import com.jcaa.usersmanagement.application.service.dto.result.ExportOutcome;
import com.jcaa.usersmanagement.application.service.support.FailureDescription;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.extern.java.Log;

/**
 * Contexto del patrón Strategy: selecciona la {@link ReportExportStrategy} que corresponde al
 * {@link ExportFormat} elegido y le delega la generación del archivo.
 */
@Log
public final class ExportReportService implements ExportReportUseCase {

  private final Map<ExportFormat, ReportExportStrategy> strategies =
          new EnumMap<>(ExportFormat.class);
  private final Path outputDirectory;

  public ExportReportService(
          final List<ReportExportStrategy> exportStrategies, final Path outputDirectory) {
    this.outputDirectory = Objects.requireNonNull(outputDirectory, "outputDirectory is required");
    for (final ReportExportStrategy strategy : exportStrategies) {
      strategies.put(strategy.format(), strategy);
    }
  }

  @Override
  public ExportOutcome execute(final ExportReportCommand command) {
    final ExportFormat format = command.format();
    final ReportExportStrategy strategy = strategies.get(format);
    if (Objects.isNull(strategy)) {
      return ExportOutcome.failed(format, "There is no exporter registered for " + format.getLabel());
    }
    try {
      final Path file = strategy.export(command.result(), outputDirectory);
      return ExportOutcome.succeeded(format, file);
    } catch (final ReportExportException exception) {
      log.warning("[ExportReportService] " + FailureDescription.of(exception));
      return ExportOutcome.failed(format, FailureDescription.of(exception));
    } catch (final RuntimeException | LinkageError exception) {
      // LinkageError: una biblioteca de exportación faltante o incompatible (p. ej.
      // NoClassDefFoundError) solo debe hacer fallar esta exportación, no cerrar la consola.
      log.warning("[ExportReportService] Unexpected error: " + exception);
      return ExportOutcome.failed(
              format, "Unexpected error while exporting: " + FailureDescription.of(exception));
    }
  }
}