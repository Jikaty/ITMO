package ru.itmo.lab3.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import org.flywaydb.core.Flyway;
import ru.itmo.lab3.auth.PasswordHasher;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

@Singleton
@Startup
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class DatabaseMigration {

    private static final Logger LOG = Logger.getLogger(DatabaseMigration.class.getName());

    @Resource(lookup = "java:jboss/datasources/Lab3DS")
    private DataSource dataSource;

    @PostConstruct
    public void migrate() {
        try {
            Flyway flyway = Flyway.configure()
                    .dataSource(dataSource)
                    .locations("classpath:db/migration")
                    .load();
            int applied = flyway.migrate().migrationsExecuted;
            LOG.info("Flyway: применено миграций  " + applied);
            setAdminPassword();
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "Не удалось выполнить миграции БД", e);
            throw e;
        }
    }

    private void setAdminPassword() {
        String password = System.getenv("LAB3_ADMIN_PASSWORD");
        if (password == null || password.isBlank()) {
            return;
        }
        if (password.length() < 12) {
            throw new IllegalStateException("LAB3_ADMIN_PASSWORD должен содержать не менее 12 символов");
        }
        String sql = """
                update app_user
                set password_hash = ?
                where username = 'admin' and role = 'ADMIN' and password_hash = 'disabled'
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, PasswordHasher.hash(password));
            if (statement.executeUpdate() == 1) {
                LOG.info("Пароль администратора установлен");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Не удалось установить пароль администратора", e);
        }
    }
}
