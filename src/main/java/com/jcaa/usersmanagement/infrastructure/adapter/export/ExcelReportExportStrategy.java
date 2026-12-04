package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/** Estrategia: reporte -> Excel (.xlsx) con una hoja "Report" (celdas tipadas) y una hoja "Info". */
public final class ExcelReportExportStrategy implements ReportExportStrategy {

  private static final int MAX_COLUMN_CHARS = 60;

  @Override
  public ExportFormat format() {
    return ExportFormat.EXCEL;
  }

  @Override
  public Path export(final ReportResult result, final Path outputDirectory) {
    Path target = null;
    try {
      target = ExportFileSupport.targetFile(result, outputDirectory, format());
      try (Workbook workbook = new XSSFWorkbook();
          OutputStream output = Files.newOutputStream(target)) {
        writeReportSheet(workbook, result);
        writeInfoSheet(workbook, result);
        workbook.write(output);
      }
      return target;
    } catch (final IOException | RuntimeException exception) {
      if (Objects.nonNull(target)) {
        ExportFileSupport.deleteQuietly(target);
      }
      throw ReportExportException.becauseExportFailed(format(), exception);
    }
  }

  private static void writeReportSheet(final Workbook workbook, final ReportResult result) {
    final Sheet sheet = workbook.createSheet("Report");
    final CellStyle headerStyle = headerStyle(workbook);
    final int columnCount = result.columns().size();
    final int[] widths = new int[columnCount];

    final Row header = sheet.createRow(0);
    for (int column = 0; column < columnCount; column++) {
      final Cell cell = header.createCell(column);
      cell.setCellValue(result.columns().get(column));
      cell.setCellStyle(headerStyle);
      widths[column] = result.columns().get(column).length();
    }

    for (int rowIndex = 0; rowIndex < result.rows().size(); rowIndex++) {
      final List<Object> values = result.rows().get(rowIndex);
      final Row row = sheet.createRow(rowIndex + 1);
      for (int column = 0; column < columnCount; column++) {
        final Object value = values.get(column);
        writeCell(row.createCell(column), value);
        widths[column] = Math.max(widths[column], ExportFileSupport.text(value).length());
      }
    }
    for (int column = 0; column < columnCount; column++) {
      sheet.setColumnWidth(column, (Math.min(widths[column], MAX_COLUMN_CHARS) + 2) * 256);
    }
  }

  private static void writeCell(final Cell cell, final Object value) {
    if (value instanceof Number number) {
      cell.setCellValue(number.doubleValue());
    } else if (value instanceof Boolean flag) {
      cell.setCellValue(flag);
    } else if (Objects.nonNull(value)) {
      cell.setCellValue(value.toString());
    }
  }

  private static void writeInfoSheet(final Workbook workbook, final ReportResult result) {
    final Sheet sheet = workbook.createSheet("Info");
    sheet.createRow(0).createCell(0).setCellValue("Query");
    sheet.getRow(0).createCell(1).setCellValue(result.queryName());
    sheet.createRow(1).createCell(0).setCellValue("Generated at");
    sheet.getRow(1).createCell(1).setCellValue(result.generatedAt().toString());
    sheet.createRow(2).createCell(0).setCellValue("Records");
    sheet.getRow(2).createCell(1).setCellValue(result.rowCount());
    sheet.setColumnWidth(0, 18 * 256);
    sheet.setColumnWidth(1, 60 * 256);
  }

  private static CellStyle headerStyle(final Workbook workbook) {
    final Font font = workbook.createFont();
    font.setBold(true);
    final CellStyle style = workbook.createCellStyle();
    style.setFont(font);
    style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
    style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
    return style;
  }
}
