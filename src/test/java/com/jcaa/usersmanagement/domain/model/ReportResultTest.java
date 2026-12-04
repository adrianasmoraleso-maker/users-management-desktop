package com.jcaa.usersmanagement.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ReportResult")
class ReportResultTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 10, 30, 0);

  @Test
  @DisplayName("exposes the rows and counts them (null cells are allowed)")
  void shouldExposeRowsAndCountThem() {
    final ReportResult result =
        new ReportResult(
            "CEA 02",
            List.of("matricula", "fecha_baja"),
            List.of(Arrays.asList("N001", null), Arrays.asList("N002", "2026-06-30")),
            NOW);

    assertEquals(2, result.rowCount());
    assertFalse(result.isEmpty());
    assertEquals("N001", result.rows().get(0).get(0));
  }

  @Test
  @DisplayName("an empty result is reported as empty")
  void shouldReportEmptyResult() {
    final ReportResult result = new ReportResult("CEA 02", List.of("a"), List.of(), NOW);

    assertTrue(result.isEmpty());
    assertEquals(0, result.rowCount());
  }

  @Test
  @DisplayName("rows are copied defensively and cannot be modified afterwards")
  void shouldBeImmutable() {
    final List<List<Object>> rows = new ArrayList<>();
    rows.add(new ArrayList<>(List.of("x")));
    final ReportResult result = new ReportResult("CEA 02", List.of("a"), rows, NOW);

    rows.add(new ArrayList<>(List.of("y")));

    assertEquals(1, result.rowCount());
    assertThrows(UnsupportedOperationException.class, () -> result.rows().get(0).add("z"));
    assertThrows(UnsupportedOperationException.class, () -> result.rows().add(List.of("w")));
  }

  @Test
  @DisplayName("rejects a row whose size differs from the number of columns")
  void shouldRejectRowWithWrongSize() {
    final List<List<Object>> rows = List.of(List.of("only-one"));
    final List<String> columns = List.of("a", "b");

    assertThrows(IllegalArgumentException.class, () -> new ReportResult("Q", columns, rows, NOW));
  }

  @Test
  @DisplayName("rejects a blank name and a report without columns")
  void shouldRejectInvalidNameOrColumns() {
    assertThrows(
        IllegalArgumentException.class, () -> new ReportResult(" ", List.of("a"), List.of(), NOW));
    assertThrows(
        IllegalArgumentException.class, () -> new ReportResult("Q", List.of(), List.of(), NOW));
  }
}
