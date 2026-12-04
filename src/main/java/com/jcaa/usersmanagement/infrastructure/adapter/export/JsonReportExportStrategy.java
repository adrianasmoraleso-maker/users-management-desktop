package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Estrategia: informe -> archivo JSON (metadatos más un objeto por fila). */
public final class JsonReportExportStrategy implements ReportExportStrategy {

  private static final Gson GSON =
      new GsonBuilder().setPrettyPrinting().serializeNulls().disableHtmlEscaping().create();

  @Override
  public ExportFormat format() {
    return ExportFormat.JSON;
  }

  @Override
  public Path export(final ReportResult result, final Path outputDirectory) {
    try {
      final Path target = ExportFileSupport.targetFile(result, outputDirectory, format());
      Files.writeString(target, GSON.toJson(toDocument(result)), StandardCharsets.UTF_8);
      return target;
    } catch (final IOException exception) {
      throw ReportExportException.becauseExportFailed(format(), exception);
    }
  }

  private static Map<String, Object> toDocument(final ReportResult result) {
    final List<Map<String, Object>> rows = new ArrayList<>();
    for (final List<Object> row : result.rows()) {
      final Map<String, Object> object = new LinkedHashMap<>();
      for (int index = 0; index < result.columns().size(); index++) {
        object.put(result.columns().get(index), row.get(index));
      }
      rows.add(object);
    }
    final Map<String, Object> document = new LinkedHashMap<>();
    document.put("query", result.queryName());
    document.put("generatedAt", result.generatedAt().toString());
    document.put("rowCount", result.rowCount());
    document.put("columns", result.columns());
    document.put("rows", rows);
    return document;
  }
}
