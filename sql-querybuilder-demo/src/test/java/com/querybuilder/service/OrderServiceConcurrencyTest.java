package com.querybuilder.service;

import com.querybuilder.jdbc.*;
import com.zaxxer.hikari.*;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.sql.Connection;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named = "db.password", matches = ".*")
class OrderServiceConcurrencyTest {

    @RepeatedTest(10)
    void onlyOneBuyerGetsTheLastItem() throws Exception {
        runBuyers(1);
    }

    @RepeatedTest(10)
    void everyBuyerSucceedsWhenStockIsEnough() throws Exception {
        runBuyers(10);
    }

    /** 10 buyers each try to buy one item; stock must be 1 to 10. */
    private void runBuyers(int stock) throws Exception {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/querybuilder_test");
        config.setUsername(System.getProperty("db.user", "root"));
        config.setPassword(System.getProperty("db.password"));
        config.setMaximumPoolSize(10);

        try (HikariDataSource ds = new HikariDataSource(config)) {
            int userId;
            int productId;
            try (Connection c = ds.getConnection()) {
                QueryExecutor db = new QueryExecutor(c);
                db.executeUpdate("DELETE FROM orders");
                db.executeUpdate("DELETE FROM users");
                db.executeUpdate("DELETE FROM products");
                userId = (int) db.executeInsertGetKey(
                        "INSERT INTO users (name, email) VALUES (?, ?)", "Test", "t@x.com");
                productId = (int) db.executeInsertGetKey(
                        "INSERT INTO products (name, price, stock) VALUES (?, ?, ?)", "Item", 100, stock);
            }

            OrderService service = new OrderService(new Transactions(ds));
            ExecutorService pool = Executors.newFixedThreadPool(10);
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Boolean>> results = new ArrayList<>();

            for (int i = 0; i < 10; i++) {
                results.add(pool.submit(() -> {
                    start.await();
                    return service.placeOrder(userId, productId, 1, 100.0);
                }));
            }
            start.countDown();

            int successes = 0;
            for (Future<Boolean> result : results) {
                if (result.get(30, TimeUnit.SECONDS)) successes++;
            }
            pool.shutdown();

            assertEquals(stock, successes, "successful orders");

            try (Connection c = ds.getConnection()) {
                var rows = new QueryExecutor(c)
                        .executeQuery("SELECT stock FROM products WHERE id = ?", productId);
                assertEquals(0, ((Number) rows.get(0).get("stock")).intValue(), "stock left");
            }
        }
    }
}