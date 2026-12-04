package com.jcaa.usersmanagement.infrastructure.config;

import com.jcaa.usersmanagement.application.port.in.CreateChildUseCase;
import com.jcaa.usersmanagement.application.port.in.CreateUserUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteChildUseCase;
import com.jcaa.usersmanagement.application.port.in.DeleteUserUseCase;
import com.jcaa.usersmanagement.application.port.in.ExportReportUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllChildrenUseCase;
import com.jcaa.usersmanagement.application.port.in.GetAllUsersUseCase;
import com.jcaa.usersmanagement.application.port.in.GetChildByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.GetUserByIdUseCase;
import com.jcaa.usersmanagement.application.port.in.LoginUseCase;
import com.jcaa.usersmanagement.application.port.in.NotifyReportUseCase;
import com.jcaa.usersmanagement.application.port.in.RunReportUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateChildUseCase;
import com.jcaa.usersmanagement.application.port.in.UpdateUserUseCase;
import com.jcaa.usersmanagement.application.port.out.ReportExportStrategy;
import com.jcaa.usersmanagement.application.service.CreateChildService;
import com.jcaa.usersmanagement.application.service.CreateUserService;
import com.jcaa.usersmanagement.application.service.DeleteChildService;
import com.jcaa.usersmanagement.application.service.DeleteUserService;
import com.jcaa.usersmanagement.application.service.EmailNotificationService;
import com.jcaa.usersmanagement.application.service.ExportReportService;
import com.jcaa.usersmanagement.application.service.GetAllChildrenService;
import com.jcaa.usersmanagement.application.service.GetAllUsersService;
import com.jcaa.usersmanagement.application.service.GetChildByIdService;
import com.jcaa.usersmanagement.application.service.GetUserByIdService;
import com.jcaa.usersmanagement.application.service.LoginService;
import com.jcaa.usersmanagement.application.service.ReportNotificationService;
import com.jcaa.usersmanagement.application.service.RunReportService;
import com.jcaa.usersmanagement.application.service.UpdateChildService;
import com.jcaa.usersmanagement.application.service.UpdateUserService;
import com.jcaa.usersmanagement.infrastructure.adapter.email.JavaMailEmailSenderAdapter;
import com.jcaa.usersmanagement.infrastructure.adapter.email.SmtpConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.export.ExcelReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.export.JsonReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.export.PdfReportExportStrategy;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.DatabaseConnectionFactory;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.RemoteConnectionProvider;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.config.RemoteDatabaseConfig;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ChildRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.ReportRepositoryJdbc;
import com.jcaa.usersmanagement.infrastructure.adapter.persistence.repository.UserRepositoryMySQL;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ChildController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.ReportController;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.controller.UserController;

import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;
import jakarta.validation.Validator;

public final class DependencyContainer {

  private static final String DB_HOST = "db.host";
  private static final String DB_PORT = "db.port";
  private static final String DB_NAME = "db.name";
  private static final String DB_USER = "db.username";
  private static final String DB_PASSWORD = "db.password";

  private static final String REPORT_DB_HOST = "report.db.host";
  private static final String REPORT_DB_PORT = "report.db.port";
  private static final String REPORT_DB_NAME = "report.db.name";
  private static final String REPORT_DB_USER = "report.db.username";
  private static final String REPORT_DB_PASSWORD = "report.db.password";
  private static final String REPORT_DB_SSL_MODE = "report.db.ssl.mode";
  private static final String REPORT_EXPORT_DIR = "report.export.dir";
  private static final String REPORT_NOTIFICATION_TO = "report.notification.to";
  private static final String REPORT_NOTIFICATION_TO_NAME = "report.notification.to.name";

  private static final String SMTP_HOST = "smtp.host";
  private static final String SMTP_PORT = "smtp.port";
  private static final String SMTP_USER = "smtp.username";
  private static final String SMTP_PASSWORD = "smtp.password";
  private static final String SMTP_FROM = "smtp.from.address";
  private static final String SMTP_FROM_NAME = "smtp.from.name";

  private final UserController userController;
  private final ChildController childController;
  private final ReportController reportController;

  public DependencyContainer() {
    final AppProperties properties = new AppProperties();

    final Connection connection = buildDatabaseConnection(properties);
    final UserRepositoryMySQL userRepository = new UserRepositoryMySQL(connection);

    final JavaMailEmailSenderAdapter emailSender =
        new JavaMailEmailSenderAdapter(buildSmtpConfig(properties));
    final EmailNotificationService emailNotification = new EmailNotificationService(emailSender);

    // Construir Validator para las validaciones en la capa de aplicación
    final Validator validator = ValidatorProvider.buildValidator();

    final CreateUserUseCase createUserUseCase =
        new CreateUserService(userRepository, userRepository, emailNotification, validator);
    final UpdateUserUseCase updateUserUseCase =
        new UpdateUserService(userRepository, userRepository, userRepository, emailNotification, validator);
    final DeleteUserUseCase deleteUserUseCase =
        new DeleteUserService(userRepository, userRepository, validator);
    final GetUserByIdUseCase getUserByIdUseCase = new GetUserByIdService(userRepository, validator);
    final GetAllUsersUseCase getAllUsersUseCase = new GetAllUsersService(userRepository);
    final LoginUseCase loginUseCase = new LoginService(userRepository, validator);

    this.userController =
        new UserController(
            createUserUseCase,
            updateUserUseCase,
            deleteUserUseCase,
            getUserByIdUseCase,
            getAllUsersUseCase,
            loginUseCase);

    final ChildRepositoryMySQL childRepository = new ChildRepositoryMySQL(connection);

    final CreateChildUseCase createChildUseCase =
        new CreateChildService(childRepository, childRepository, validator);
    final UpdateChildUseCase updateChildUseCase =
        new UpdateChildService(childRepository, childRepository, validator);
    final DeleteChildUseCase deleteChildUseCase =
        new DeleteChildService(childRepository, childRepository, validator);
    final GetChildByIdUseCase getChildByIdUseCase =
        new GetChildByIdService(childRepository, validator);
    final GetAllChildrenUseCase getAllChildrenUseCase =
        new GetAllChildrenService(childRepository);

    this.childController =
        new ChildController(
            createChildUseCase,
            updateChildUseCase,
            deleteChildUseCase,
            getChildByIdUseCase,
            getAllChildrenUseCase);

    this.reportController = buildReportController(properties, emailSender);
  }

  public UserController userController() {
    return userController;
  }

  public ChildController childController() {
    return childController;
  }

  public ReportController reportController() {
    return reportController;
  }

  /**
   * Funcionalidad de informes. La conexión a la base de datos se abre para cada consulta (véase {@link
   * RemoteConnectionProvider}), de modo que, si una base de datos remota no está disponible, la aplicación no se detiene.
   */
  private static ReportController buildReportController(
      final AppProperties properties, final JavaMailEmailSenderAdapter emailSender) {
    final RemoteDatabaseConfig remoteConfig =
        new RemoteDatabaseConfig(
            properties.getOrDefault(REPORT_DB_HOST, "localhost"),
            properties.getIntOrDefault(REPORT_DB_PORT, 4000),
            properties.getOrDefault(REPORT_DB_NAME, "guarderia_reportes"),
            properties.getOrDefault(REPORT_DB_USER, "root"),
            properties.getOrDefault(REPORT_DB_PASSWORD, ""),
            properties.getOrDefault(REPORT_DB_SSL_MODE, "VERIFY_IDENTITY"));
    final ReportRepositoryJdbc reportRepository =
        new ReportRepositoryJdbc(new RemoteConnectionProvider(remoteConfig));

    final List<ReportExportStrategy> exportStrategies =
        List.of(
            new JsonReportExportStrategy(),
            new ExcelReportExportStrategy(),
            new PdfReportExportStrategy());
    final Path exportDirectory = Path.of(properties.getOrDefault(REPORT_EXPORT_DIR, "reports"));

    final RunReportUseCase runReportUseCase = new RunReportService(reportRepository);
    final ExportReportUseCase exportReportUseCase =
        new ExportReportService(exportStrategies, exportDirectory);
    final NotifyReportUseCase notifyReportUseCase =
        new ReportNotificationService(
            emailSender,
            properties.getOrDefault(REPORT_NOTIFICATION_TO, ""),
            properties.getOrDefault(REPORT_NOTIFICATION_TO_NAME, "Report Recipient"));

    return new ReportController(runReportUseCase, exportReportUseCase, notifyReportUseCase);
  }

  private static Connection buildDatabaseConnection(final AppProperties properties) {
    final DatabaseConfig config =
        new DatabaseConfig(
            properties.get(DB_HOST),
            properties.getInt(DB_PORT),
            properties.get(DB_NAME),
            properties.get(DB_USER),
            properties.get(DB_PASSWORD));
    return DatabaseConnectionFactory.createConnection(config);
  }

  private static SmtpConfig buildSmtpConfig(final AppProperties properties) {
    return new SmtpConfig(
        properties.get(SMTP_HOST),
        properties.getInt(SMTP_PORT),
        properties.get(SMTP_USER),
        properties.get(SMTP_PASSWORD),
        properties.get(SMTP_FROM),
        properties.get(SMTP_FROM_NAME));
  }
}
