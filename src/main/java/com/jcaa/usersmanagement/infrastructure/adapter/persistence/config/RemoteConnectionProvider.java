package com.jcaa.usersmanagement.infrastructure.adapter.persistence.config;

import com.jcaa.usersmanagement.domain.exception.ReportQueryException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public final class RemoteConnectionProvider implements ConnectionProvider {

  private final RemoteDatabaseConfig config;

  @Override
  public Connection open() {
    try {
      return DriverManager.getConnection(
          config.buildJdbcUrl(), config.username(), config.password());
    } catch (final SQLException exception) {
      throw ReportQueryException.becauseDatabaseUnavailable(exception);
    }
  }
}
