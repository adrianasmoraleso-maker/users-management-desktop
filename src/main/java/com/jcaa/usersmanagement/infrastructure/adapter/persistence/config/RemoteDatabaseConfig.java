package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

/**
 * Configuración de conexión de la base de datos remota de reportes (TiDB Cloud, Aiven, Supabase...).
 * A diferencia del {@link DatabaseConfig} local, habilita TLS (los servicios administrados lo
 * exigen) y usa tiempos de espera cortos para que la consola no se bloquee cuando el servicio no
 * responde.
 */
public record RemoteDatabaseConfig(
        String host,
        int port,
        String databaseName,
        String username,
        String password,
        String sslMode) {

  private static final int CONNECT_TIMEOUT_MILLIS = 5_000;
  private static final int SOCKET_TIMEOUT_MILLIS = 30_000;
  private static final String URL_TEMPLATE =
          "jdbc:mysql://%s:%d/%s?sslMode=%s&serverTimezone=UTC"
                  + "&connectTimeout=%d&socketTimeout=%d&characterEncoding=UTF-8";

  public String buildJdbcUrl() {
    return String.format(
            URL_TEMPLATE,
            host,
            port,
            databaseName,
            sslMode,
            CONNECT_TIMEOUT_MILLIS,
            SOCKET_TIMEOUT_MILLIS);
  }

  /** La contraseña nunca se imprime (logs, trazas de pila, depuración). */
  @Override
  public String toString() {
    return "RemoteDatabaseConfig[host=%s, port=%d, databaseName=%s, username=%s, sslMode=%s]"
            .formatted(host, port, databaseName, username, sslMode);
  }
}