package com.jcaa.usersmanagement.infrastructure.adapter.export;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.jcaa.usersmanagement.domain.enums.ExportFormat;
import com.jcaa.usersmanagement.domain.model.ReportResult;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("Export strategies (JSON, Excel, PDF)")
class ExportStrategiesTest {

  private static final ReportResult RESULT =
      new ReportResult(
          "CEA 11 - Total monthly cost of a child",
          List.of("matricula", "nino", "dias_comidos", "costo_mensual_total", "fecha_baja"),
          List.of(
              Arrays.asList("N001", "Mateo Pérez", 2L, new BigDecimal("531300.00"), null),
              Arrays.asList("N002", "Valeria Rojas", 1L, new BigDecimal("517650.00"), null)),
          LocalDateTime.of(2026, 12, 1, 10, 15, 0));

  @Test
  @DisplayName("each strategy reports its own format")
  void shouldExposeFormats() {
    assertEquals(ExportFormat.JSON, new JsonReportExportStrategy().format());
    assertEquals(ExportFormat.EXCEL, new ExcelReportExportStrategy().format());
    assertEquals(ExportFormat.PDF, new PdfReportExportStrategy().format());
  }

  @Test
  @DisplayName("JSON keeps metadata, numbers, accents and nulls")
  void shouldExportJson(@TempDir final Path directory) throws IOException {
    final Path file = new JsonReportExportStrategy().export(RESULT, directory);

    assertTrue(file.getFileName().toString().endsWith("_20261201_101500.json"));
    final JsonObject json =
        JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
    assertEquals("CEA 11 - Total monthly cost of a child", json.get("query").getAsString());
    assertEquals(2, json.get("rowCount").getAsInt());
    final JsonArray rows = json.getAsJsonArray("rows");
    final JsonObject first = rows.get(0).getAsJsonObject();
    assertEquals("Mateo Pérez", first.get("nino").getAsString());
    assertEquals(531300.00, first.get("costo_mensual_total").getAsDouble(), 0.001);
    assertTrue(first.get("fecha_baja").isJsonNull());
  }

  @Test
  @DisplayName("Excel writes a header, typed numeric cells and an Info sheet")
  void shouldExportExcel(@TempDir final Path directory) throws IOException {
    final Path file = new ExcelReportExportStrategy().export(RESULT, directory);

    assertTrue(file.getFileName().toString().endsWith(".xlsx"));
    try (InputStream input = Files.newInputStream(file);
        Workbook workbook = new XSSFWorkbook(input)) {
      assertEquals(2, workbook.getNumberOfSheets());
      final Sheet sheet = workbook.getSheet("Report");
      assertEquals("matricula", sheet.getRow(0).getCell(0).getStringCellValue());
      assertEquals("Mateo Pérez", sheet.getRow(1).getCell(1).getStringCellValue());
      assertEquals(CellType.NUMERIC, sheet.getRow(1).getCell(2).getCellType());
      assertEquals(531300.00, sheet.getRow(1).getCell(3).getNumericCellValue(), 0.001);
      assertEquals(2, workbook.getSheet("Info").getRow(2).getCell(1).getNumericCellValue(), 0.001);
    }
  }

  @Test
  @DisplayName("PDF is a valid, non-empty PDF file")
  void shouldExportPdf(@TempDir final Path directory) throws IOException {
    final Path file = new PdfReportExportStrategy().export(RESULT, directory);

    final byte[] bytes = Files.readAllBytes(file);
    assertTrue(bytes.length > 800, "the PDF should contain the title and the table");
    assertEquals("%PDF", new String(bytes, 0, 4, StandardCharsets.US_ASCII));
  }

  @Test
  @DisplayName("an empty result still produces a PDF, an Excel and a JSON file")
  void shouldExportEmptyResult(@TempDir final Path directory) {
    final ReportResult empty =
        new ReportResult("CEA 02", List.of("a", "b"), List.of(), RESULT.generatedAt());

    assertNotNull(new JsonReportExportStrategy().export(empty, directory));
    assertNotNull(new ExcelReportExportStrategy().export(empty, directory));
    assertNotNull(new PdfReportExportStrategy().export(empty, directory));
  }

  @Test
  @DisplayName("file names are slugs without accents or spaces")
  void shouldBuildSafeFileNames() {
    assertEquals(
        "cea_39_ninos_con_alergia_lacteos",
        ExportFileSupport.slug("CEA 39 - Niños con alergia: Lácteos"));
  }
}
