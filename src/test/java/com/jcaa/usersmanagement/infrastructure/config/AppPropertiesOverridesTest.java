package com.jcaa.usersmanagement.infrastructure.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("AppProperties - local file and environment overrides")
class AppPropertiesOverridesTest {

  private static InputStream stream(final String content) {
    return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
  }

  @Test
  @DisplayName("a key defined in the local file overrides the classpath value")
  void shouldOverrideClasspathValueWithLocalFile(@TempDir final Path tempDir) throws IOException {
    final Path local = tempDir.resolve("application-local.properties");
    Files.writeString(local, "report.db.password=real-secret\n", StandardCharsets.UTF_8);

    final AppProperties properties =
        new AppProperties(
            stream("report.db.password=placeholder\nreport.db.host=h\n"), local, name -> null);

    assertEquals("real-secret", properties.get("report.db.password"));
    assertEquals("h", properties.get("report.db.host"));
  }

  @Test
  @DisplayName("a missing local file is ignored")
  void shouldIgnoreMissingLocalFile(@TempDir final Path tempDir) {
    final AppProperties properties =
        new AppProperties(
            stream("db.host=localhost\n"), tempDir.resolve("does-not-exist.properties"), n -> null);

    assertEquals("localhost", properties.get("db.host"));
  }

  @Test
  @DisplayName("an environment variable has priority over file values")
  void shouldPreferEnvironmentVariable() {
    final Map<String, String> env = Map.of("REPORT_DB_PASSWORD", "from-env");

    final AppProperties properties =
        new AppProperties(stream("report.db.password=placeholder\n"), null, env::get);

    assertEquals("from-env", properties.get("report.db.password"));
  }

  @Test
  @DisplayName("getOrDefault and getIntOrDefault return the default when the key is missing")
  void shouldReturnDefaultsForMissingKeys() {
    final AppProperties properties = new AppProperties(stream("a=1\n"), null, n -> null);

    assertEquals("fallback", properties.getOrDefault("missing", "fallback"));
    assertEquals(4000, properties.getIntOrDefault("missing.port", 4000));
    assertEquals(1, properties.getIntOrDefault("a", 9));
  }

  @Test
  @DisplayName("get still fails for a key that is not defined anywhere")
  void shouldFailForUndefinedKey() {
    final AppProperties properties = new AppProperties(stream("a=1\n"), null, n -> null);

    assertThrows(NullPointerException.class, () -> properties.get("missing"));
  }

  @Test
  @DisplayName("toEnvironmentName converts dots to underscores in upper case")
  void shouldBuildEnvironmentName() {
    assertEquals("REPORT_DB_SSL_MODE", AppProperties.toEnvironmentName("report.db.ssl.mode"));
  }
}
