package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("RemoteDatabaseConfig")
class RemoteDatabaseConfigTest {

  private static final RemoteDatabaseConfig CONFIG =
      new RemoteDatabaseConfig(
          "gateway.example.com", 4000, "guarderia_reportes", "user", "s3cret", "VERIFY_IDENTITY");

  @Test
  @DisplayName("builds a TLS JDBC URL with host, port, database and timeouts")
  void shouldBuildJdbcUrl() {
    final String url = CONFIG.buildJdbcUrl();

    assertTrue(url.startsWith("jdbc:mysql://gateway.example.com:4000/guarderia_reportes?"));
    assertTrue(url.contains("sslMode=VERIFY_IDENTITY"));
    assertTrue(url.contains("connectTimeout=5000"));
    assertFalse(url.contains("useSSL=false"));
  }

  @Test
  @DisplayName("toString never exposes the password")
  void shouldHidePasswordInToString() {
    assertFalse(CONFIG.toString().contains("s3cret"));
    assertTrue(CONFIG.toString().contains("gateway.example.com"));
  }

  @Test
  @DisplayName("keeps the password available for the connection")
  void shouldKeepPassword() {
    assertEquals("s3cret", CONFIG.password());
  }
}
