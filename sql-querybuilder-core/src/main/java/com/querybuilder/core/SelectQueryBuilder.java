package com.querybuilder.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Fluent builder for SELECT statements. */
public class SelectQueryBuilder implements IQueryBuilder {

    private final List<String> columns        = new ArrayList<>();
    private       String       table          = "";
    private final List<String> conditions     = new ArrayList<>();
    private final List<Object> whereValues    = new ArrayList<>();
    private final List<String> joinClauses    = new ArrayList<>();
    private final List<String> groupByCols    = new ArrayList<>();
    private       String       havingClause   = "";
    private final List<Object> havingValues   = new ArrayList<>();
    private final List<String> orderByClauses = new ArrayList<>();
    private       int          limitVal       = -1;  // -1 means not set
    private       int          offsetVal      = -1;
    private       boolean      isDistinct     = false;

    @Override
    public SelectQueryBuilder select(String... cols) {
        if (cols.length == 0) columns.add("*");
        else columns.addAll(Arrays.asList(cols));
        return this;
    }

    @Override
    public SelectQueryBuilder distinct() {
        isDistinct = true;
        return this;
    }

    @Override
    public SelectQueryBuilder from(String table) {
        this.table = table;
        return this;
    }

    @Override
    public SelectQueryBuilder where(String condition, Object... values) {
        conditions.add("(" + condition + ")");
        whereValues.addAll(Arrays.asList(values));
        return this;
    }

    @Override
    public SelectQueryBuilder and(String condition, Object... values) {
        return where(condition, values);
    }

    @Override
    public SelectQueryBuilder whereAny(String... options) {
        if (options.length == 0) {
            throw new IllegalArgumentException("whereAny needs at least one condition");
        }
        return where(String.join(" OR ", options));
    }

    @Override
    public SelectQueryBuilder innerJoin(String tbl, String on) {
        joinClauses.add("INNER JOIN " + tbl + " ON " + on);
        return this;
    }

    @Override
    public SelectQueryBuilder leftJoin(String tbl, String on) {
        joinClauses.add("LEFT JOIN " + tbl + " ON " + on);
        return this;
    }

    @Override
    public SelectQueryBuilder rightJoin(String tbl, String on) {
        joinClauses.add("RIGHT JOIN " + tbl + " ON " + on);
        return this;
    }

    @Override
    public SelectQueryBuilder groupBy(String... cols) {
        groupByCols.addAll(Arrays.asList(cols));
        return this;
    }

    @Override
    public SelectQueryBuilder having(String condition, Object... values) {
        havingClause = condition;
        havingValues.clear();
        havingValues.addAll(Arrays.asList(values));
        return this;
    }

    @Override
    public SelectQueryBuilder orderBy(String column, String direction) {
        String dir = "DESC".equalsIgnoreCase(direction) ? "DESC" : "ASC";
        orderByClauses.add(Identifiers.require(column) + " " + dir);
        return this;
    }

    @Override
    public SelectQueryBuilder limit(int n) {
        if (n < 0) throw new IllegalArgumentException("limit cannot be negative");
        limitVal = n;
        return this;
    }

    @Override
    public SelectQueryBuilder offset(int n) {
        if (n < 0) throw new IllegalArgumentException("offset cannot be negative");
        offsetVal = n;
        return this;
    }

    @Override
    public Object[] getValues() {
        List<Object> all = new ArrayList<>(whereValues);
        all.addAll(havingValues);  // same order as the placeholders
        return all.toArray();
    }

    @Override
    public String build() {
        validate();
        StringBuilder sql = new StringBuilder("SELECT ");
        if (isDistinct) sql.append("DISTINCT ");
        sql.append(columns.isEmpty() ? "*" : String.join(", ", columns));
        sql.append(" FROM ").append(table);
        if (!joinClauses.isEmpty())
            sql.append(" ").append(String.join(" ", joinClauses));
        if (!conditions.isEmpty())
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        if (!groupByCols.isEmpty())
            sql.append(" GROUP BY ").append(String.join(", ", groupByCols));
        if (!havingClause.isEmpty())
            sql.append(" HAVING ").append(havingClause);
        if (!orderByClauses.isEmpty())
            sql.append(" ORDER BY ").append(String.join(", ", orderByClauses));
        if (limitVal >= 0) sql.append(" LIMIT ").append(limitVal);
        if (offsetVal >= 0) sql.append(" OFFSET ").append(offsetVal);
        return sql.toString();
    }

    private void validate() {
        if (table == null || table.isBlank())
            throw new IllegalStateException("FROM clause is required — call .from(tableName)");
        if (!havingClause.isEmpty() && groupByCols.isEmpty())
            throw new IllegalStateException("HAVING requires GROUP BY — call .groupBy(columns) first");
        if (offsetVal >= 0 && limitVal < 0)
            throw new IllegalStateException("OFFSET requires LIMIT");
    }

    @Override
    public void reset() {
        columns.clear();
        table = "";
        conditions.clear();
        whereValues.clear();
        joinClauses.clear();
        groupByCols.clear();
        havingClause = "";
        havingValues.clear();
        orderByClauses.clear();
        limitVal = -1;
        offsetVal = -1;
        isDistinct = false;
    }
}