package com.querybuilder.service;

import com.querybuilder.jdbc.*;
import com.zaxxer.hikari.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named = "db.password", matches = ".*")
class TransactionRollbackTest {

    @Test
    void runtimeExceptionRollsBackEarlierWrites() throws Exception {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/querybuilder_test");
        config.setUsername(System.getProperty("db.user", "root"));
        config.setPassword(System.getProperty("db.password"));

        try (HikariDataSource ds = new HikariDataSource(config)) {
            try (Connection c = ds.getConnection()) {
                QueryExecutor db = new QueryExecutor(c);
                db.executeUpdate("DELETE FROM orders");
                db.executeUpdate("DELETE FROM users");
            }

            Transactions transactions = new Transactions(ds);

            assertThrows(IllegalStateException.class, () ->
                    transactions.inTransaction(conn -> {
                        new QueryExecutor(conn).executeUpdate(
                                "INSERT INTO users (name, email) VALUES (?, ?)",
                                "Test", "rollback@x.com");
                        throw new IllegalStateException("fail after insert");
                    }));

            try (Connection c = ds.getConnection()) {
                var rows = new QueryExecutor(c)
                        .executeQuery("SELECT COUNT(*) AS total FROM users");
                assertEquals(0L, ((Number) rows.get(0).get("total")).longValue());
            }
        }
    }
}