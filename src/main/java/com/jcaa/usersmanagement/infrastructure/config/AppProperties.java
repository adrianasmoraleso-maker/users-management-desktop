package com.jcaa.usersmanagement.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;
import java.util.Properties;
import java.util.function.UnaryOperator;

/**
 * Configuración de la aplicación.
 *
 * <p>Orden de prioridad para cada clave (se utiliza la primera que la defina):
 *
 * <ol>
 *   <li>Variable de entorno: {@code report.db.password} -> {@code REPORT_DB_PASSWORD}.</li>
 *   <li>Archivo local opcional {@code application-local.properties} (ignorado por Git, contiene las
 *       credenciales reales).</li>
 *   <li>Archivo del classpath {@code application.properties} (versionado, contiene únicamente
 *       valores de referencia).</li>
 * </ol>
 */
public final class AppProperties {

  private static final String PROPERTIES_FILE = "application.properties";
  private static final String LOCAL_PROPERTIES_FILE = "application-local.properties";
  private static final String LOCAL_FILE_SYSTEM_PROPERTY = "app.config.local";

  private final Properties properties;
  private final UnaryOperator<String> environment;

  public AppProperties() {
    this(
        AppProperties.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE),
        resolveLocalFile(),
        System::getenv);
  }

  // Package-private: punto de entrada para pruebas.
// Permite inyectar null para simular que el archivo no existe,
// un flujo de datos con errores para simular una IOException,
// o un flujo válido para probar el funcionamiento normal.
  AppProperties(final InputStream stream) {
    this(stream, null, name -> null);
  }

  // Package-private: punto de entrada para pruebas que también
// permite inyectar el archivo local y las variables de entorno.
  AppProperties(
      final InputStream stream, final Path localFile, final UnaryOperator<String> environment) {
    this.environment = Objects.requireNonNull(environment, "environment must not be null");
    this.properties = doLoad(stream, localFile);
  }

  private static Path resolveLocalFile() {
    final String custom = System.getProperty(LOCAL_FILE_SYSTEM_PROPERTY);
    return Path.of(Objects.isNull(custom) || custom.isBlank() ? LOCAL_PROPERTIES_FILE : custom);
  }

  private static Properties doLoad(final InputStream stream, final Path localFile) {
    Objects.requireNonNull(stream, "File not found in classpath: " + PROPERTIES_FILE);
    final Properties props = new Properties();
    try (stream) {
      props.load(stream);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
    loadLocalOverrides(props, localFile);
    return props;
  }

  private static void loadLocalOverrides(final Properties target, final Path localFile) {
    if (Objects.isNull(localFile) || !Files.isRegularFile(localFile)) {
      return;
    }
    try (final Reader reader = Files.newBufferedReader(localFile, StandardCharsets.UTF_8)) {
      target.load(reader);
    } catch (final IOException exception) {
      throw ConfigurationException.becauseLoadFailed(exception);
    }
  }

  public String get(final String key) {
    final String value = lookup(key);
    Objects.requireNonNull(value, "Property not found in " + PROPERTIES_FILE + ": " + key);
    return value;
  }

  public String getOrDefault(final String key, final String defaultValue) {
    final String value = lookup(key);
    return Objects.isNull(value) ? defaultValue : value;
  }

  public int getInt(final String key) {
    return Integer.parseInt(get(key));
  }

  public int getIntOrDefault(final String key, final int defaultValue) {
    final String value = lookup(key);
    return Objects.isNull(value) ? defaultValue : Integer.parseInt(value.trim());
  }

  private String lookup(final String key) {
    final String fromEnvironment = environment.apply(toEnvironmentName(key));
    if (Objects.nonNull(fromEnvironment) && !fromEnvironment.isBlank()) {
      return fromEnvironment;
    }
    return properties.getProperty(key);
  }

  static String toEnvironmentName(final String key) {
    return key.toUpperCase(Locale.ROOT).replace('.', '_');
  }
}
