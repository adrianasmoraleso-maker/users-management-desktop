package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.nio.file.Path;

/**
 * Contrato de estrategia (y puerto de salida) para exportar un reporte. Hay una implementación
 * por cada {@link ExportFormat}; la aplicación selecciona la adecuada en tiempo de ejecución.
 */
public interface ReportExportStrategy {

  /** El formato que produce esta estrategia. */
  ExportFormat format();

  /**
   * Escribe el reporte en {@code outputDirectory} (se crea si es necesario) y devuelve la ruta del
   * archivo.
   *
   * @throws com.jcaa.usersmanagement.domain.exception.ReportExportException si no se puede
   *     escribir el archivo
   */
  Path export(ReportResult result, Path outputDirectory);
}