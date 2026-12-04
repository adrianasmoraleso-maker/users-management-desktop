package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import java.sql.Connection;

/**
 * Abre una nueva conexión JDBC cada vez que se invoca. El repositorio de reportes solicita una por
 * consulta, de modo que si la base de datos no está disponible solo falla ese reporte y la consola
 * sigue funcionando.
 */
@FunctionalInterface
public interface ConnectionProvider {

  /**
   * @throws com.jcaa.usersmanagement.domain.exception.ReportQueryException si no se puede
   *     establecer la conexión con la base de datos
   */
  Connection open();
}