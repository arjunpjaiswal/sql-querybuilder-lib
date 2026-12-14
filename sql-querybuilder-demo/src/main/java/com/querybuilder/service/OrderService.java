package com.querybuilder.service;

import com.querybuilder.core.*;
import com.querybuilder.jdbc.*;
import java.sql.SQLException;

public class OrderService {
    private final Transactions transactions;

    public OrderService(Transactions transactions) {
        this.transactions = transactions;
    }

    public boolean placeOrder(int userId, int productId, int qty, double unitPrice)
            throws SQLException {
        if (qty <= 0) throw new IllegalArgumentException("qty must be positive");
        try {
            return transactions.inTransaction(conn -> {
                QueryExecutor executor = new QueryExecutor(conn);

                // Check and decrement in one statement. This also locks the row first.
                int updated = executor.executeUpdate(
                        "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?",
                        qty, productId, qty);
                if (updated == 0) {
                    throw new SQLException("Product not found or insufficient stock: " + productId);
                }

                var insert = new InsertQueryBuilder().into("orders")
                        .set("user_id", userId).set("product_id", productId)
                        .set("quantity", qty).set("total_price", unitPrice * qty);
                executor.executeInsertGetKey(insert.build(), insert.getValues());
                return true;
            });
        } catch (SQLException e) {
            System.err.println("[TXN] Rolled back: " + e.getMessage());
            return false;
        }

    }
}