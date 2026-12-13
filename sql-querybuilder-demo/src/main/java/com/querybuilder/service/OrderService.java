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
        try {
            return transactions.inTransaction(conn -> {
                QueryExecutor executor = new QueryExecutor(conn);

                var rows = executor.executeQuery(new SelectQueryBuilder()
                        .select("stock").from("products").where("id = ?")
                        .build(), productId);
                if (rows.isEmpty()) throw new SQLException("Product not found: " + productId);

                int stock = ((Number) rows.get(0).get("stock")).intValue();
                if (stock < qty) throw new SQLException("Insufficient stock");

                var insert = new InsertQueryBuilder().into("orders")
                        .set("user_id", userId).set("product_id", productId)
                        .set("quantity", qty).set("total_price", unitPrice * qty);
                executor.executeInsertGetKey(insert.build(), insert.getValues());

                var update = new UpdateQueryBuilder().update("products")
                        .set("stock", stock - qty).where("id = ?", productId);
                executor.executeUpdate(update.build(), update.getValues());
                return true;
            });
        } catch (SQLException e) {
            System.err.println("[TXN] Rolled back: " + e.getMessage());
            return false;
        }
    }
}