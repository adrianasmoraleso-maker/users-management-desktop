package com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ReportRepositoryJdbc - value normalisation")
class ReportRepositoryJdbcValueTest {

  @Test
  @DisplayName("keeps null, numbers, booleans and text as they are")
  void shouldKeepSimpleValues() {
    assertNull(ReportRepositoryJdbc.normalize(null));
    assertEquals(5L, ReportRepositoryJdbc.normalize(5L));
    assertEquals(new BigDecimal("531300.00"), ReportRepositoryJdbc.normalize(new BigDecimal("531300.00")));
    assertEquals(true, ReportRepositoryJdbc.normalize(true));
    assertEquals("N001", ReportRepositoryJdbc.normalize("N001"));
  }

  @Test
  @DisplayName("turns SQL and java.time dates into ISO text")
  void shouldFormatDates() {
    assertEquals("2026-02-01", ReportRepositoryJdbc.normalize(Date.valueOf("2026-02-01")));
    assertEquals("07:00", ReportRepositoryJdbc.normalize(Time.valueOf("07:00:00")));
    assertEquals(
        "2026-11-02 08:15",
        ReportRepositoryJdbc.normalize(Timestamp.valueOf(LocalDateTime.of(2026, 11, 2, 8, 15))));
    assertEquals("2026-11-02", ReportRepositoryJdbc.normalize(LocalDate.of(2026, 11, 2)));
  }

  @Test
  @DisplayName("decodes byte arrays (GROUP_CONCAT on some servers) as UTF-8 text")
  void shouldDecodeBytes() {
    assertEquals(
        "Maní, Huevo", ReportRepositoryJdbc.normalize("Maní, Huevo".getBytes(StandardCharsets.UTF_8)));
  }
}
