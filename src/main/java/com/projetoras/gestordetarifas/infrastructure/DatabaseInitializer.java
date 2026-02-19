package com.projetoras.gestordetarifas.infrastructure;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

public class DatabaseInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final String SPRING_DATASOURCE_URL = "spring.datasource.url";
    private static final String SPRING_DATASOURCE_USERNAME = "spring.datasource.username";
    private static final String SPRING_DATASOURCE_PASSWORD = "spring.datasource.password";

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        String targetDbUrl = getRequiredProperty(applicationContext, SPRING_DATASOURCE_URL);
        String username = getRequiredProperty(applicationContext, SPRING_DATASOURCE_USERNAME);
        String password = getRequiredProperty(applicationContext, SPRING_DATASOURCE_PASSWORD);

        String postgresUrl = replaceDatabaseName(targetDbUrl, "postgres");
        String targetDbName = extractDatabaseName(targetDbUrl);

        try {
            try (Connection connection = DriverManager.getConnection(targetDbUrl, username, password)) {
                System.out.println("Banco '" + targetDbName + "' já existe.");
                return;
            } catch (Exception e) {
            }

            try (Connection connection = DriverManager.getConnection(postgresUrl, username, password);
                 Statement statement = connection.createStatement()) {

                String sql = "CREATE DATABASE " + quoteIdentifier(targetDbName);
                statement.execute(sql);
                System.out.println("Banco '" + targetDbName + "' criado com sucesso!");

            } catch (Exception e) {
                System.err.println("Erro ao criar banco: " + e.getMessage());
                throw new RuntimeException("Não foi possível criar o banco de dados", e);
            }

        } catch (Exception e) {
            System.err.println("Erro na inicialização do banco: " + e.getMessage());
            throw new RuntimeException("Falha na inicialização do banco de dados", e);
        }
    }

    private static String getRequiredProperty(ConfigurableApplicationContext applicationContext, String key) {
        String value = applicationContext.getEnvironment().getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Propriedade obrigatória ausente: " + key);
        }
        return value;
    }

    private static String extractDatabaseName(String jdbcUrl) {
        String base = jdbcUrl;
        int q = base.indexOf('?');
        if (q >= 0) {
            base = base.substring(0, q);
        }
        int slash = base.lastIndexOf('/');
        if (slash < 0 || slash == base.length() - 1) {
            throw new IllegalArgumentException("URL JDBC inválida para extrair database name: " + jdbcUrl);
        }
        return base.substring(slash + 1);
    }

    private static String replaceDatabaseName(String jdbcUrl, String newDbName) {
        String params = "";
        String base = jdbcUrl;
        int q = jdbcUrl.indexOf('?');
        if (q >= 0) {
            base = jdbcUrl.substring(0, q);
            params = jdbcUrl.substring(q);
        }

        int slash = base.lastIndexOf('/');
        if (slash < 0) {
            throw new IllegalArgumentException("URL JDBC inválida para substituir database name: " + jdbcUrl);
        }
        return base.substring(0, slash + 1) + newDbName + params;
    }

    private static String quoteIdentifier(String identifier) {
        return "\"" + identifier.replace("\"", "\"\"") + "\"";
    }
}
