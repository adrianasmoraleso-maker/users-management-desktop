package com.jcaa.usersmanagement.domain.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ExportFormat and ReportType")
class ExportFormatAndReportTypeTest {

  @Test
  @DisplayName("fromMenuNumber maps 1, 2 and 3 to JSON, EXCEL and PDF")
  void shouldMapMenuNumbersToFormats() {
    assertEquals(ExportFormat.JSON, ExportFormat.fromMenuNumber(1).orElseThrow());
    assertEquals(ExportFormat.EXCEL, ExportFormat.fromMenuNumber(2).orElseThrow());
    assertEquals(ExportFormat.PDF, ExportFormat.fromMenuNumber(3).orElseThrow());
  }

  @Test
  @DisplayName("fromMenuNumber returns empty for an unknown number")
  void shouldReturnEmptyForUnknownNumber() {
    assertTrue(ExportFormat.fromMenuNumber(0).isEmpty());
    assertTrue(ExportFormat.fromMenuNumber(4).isEmpty());
  }

  @Test
  @DisplayName("each format has the expected file extension")
  void shouldExposeFileExtensions() {
    assertEquals("json", ExportFormat.JSON.getExtension());
    assertEquals("xlsx", ExportFormat.EXCEL.getExtension());
    assertEquals("pdf", ExportFormat.PDF.getExtension());
  }

  @Test
  @DisplayName("ReportType.displayName includes the CEA query number")
  void shouldBuildDisplayNameWithCeaNumber() {
    assertEquals(
            "CEA 02 - Detalles de un niño por matrícula", ReportType.CHILD_DETAILS.displayName());
    assertEquals(
            "CEA 39 - Niños con alergia a una categoría de ingredientes",
            ReportType.CHILDREN_BY_ALLERGY_CATEGORY.displayName());
  }
}
