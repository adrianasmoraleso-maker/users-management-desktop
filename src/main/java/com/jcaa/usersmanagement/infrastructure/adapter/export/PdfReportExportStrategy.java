package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.exception.ReportExportException;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/** Estrategia: informe -> PDF con un título, fecha de generación y una tabla (en orientación horizontal si es ancha). */
public final class PdfReportExportStrategy implements ReportExportStrategy {

  private static final int WIDE_REPORT_COLUMNS = 5;
  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

  @Override
  public ExportFormat format() {
    return ExportFormat.PDF;
  }

  @Override
  public Path export(final ReportResult result, final Path outputDirectory) {
    Path target = null;
    try {
      target = ExportFileSupport.targetFile(result, outputDirectory, format());
      final Rectangle page =
          result.columns().size() > WIDE_REPORT_COLUMNS ? PageSize.A4.rotate() : PageSize.A4;
      final Document document = new Document(page, 36, 36, 36, 36);
      try (OutputStream output = Files.newOutputStream(target)) {
        PdfWriter.getInstance(document, output);
        document.open();
        addHeader(document, result);
        document.add(buildTable(result));
        document.close();
      }
      return target;
    } catch (final IOException | RuntimeException exception) {
      if (Objects.nonNull(target)) {
        ExportFileSupport.deleteQuietly(target);
      }
      throw ReportExportException.becauseExportFailed(format(), exception);
    }
  }

  private static void addHeader(final Document document, final ReportResult result)
      throws DocumentException {
    final Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15f);
    final Font infoFont = FontFactory.getFont(FontFactory.HELVETICA, 9f);
    document.add(new Paragraph(result.queryName(), titleFont));
    document.add(
        new Paragraph(
            "Generated at: " + result.generatedAt().format(DATE_FORMAT)
                + "   |   Records: " + result.rowCount(),
            infoFont));
    document.add(new Paragraph(" ", infoFont));
  }

  private static PdfPTable buildTable(final ReportResult result) {
    final Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9f);
    final Font cellFont = FontFactory.getFont(FontFactory.HELVETICA, 8.5f);
    final PdfPTable table = new PdfPTable(result.columns().size());
    table.setWidthPercentage(100f);

    for (final String column : result.columns()) {
      final PdfPCell cell = new PdfPCell(new Phrase(column, headerFont));
      cell.setBackgroundColor(Color.LIGHT_GRAY);
      cell.setPadding(4f);
      cell.setHorizontalAlignment(Element.ALIGN_CENTER);
      table.addCell(cell);
    }
    table.setHeaderRows(1);

    for (final List<Object> row : result.rows()) {
      for (final Object value : row) {
        final PdfPCell cell = new PdfPCell(new Phrase(ExportFileSupport.text(value), cellFont));
        cell.setPadding(3f);
        if (value instanceof Number) {
          cell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        }
        table.addCell(cell);
      }
    }
    return table;
  }
}
