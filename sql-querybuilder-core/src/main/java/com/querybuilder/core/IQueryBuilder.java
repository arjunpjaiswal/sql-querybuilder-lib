package com.querybuilder.core;

/** Contract for SELECT builders. Clause methods return the builder for chaining. */
public interface IQueryBuilder {

    /** SELECT col1, col2, ... (pass nothing for all columns) */
    IQueryBuilder select(String... columns);

    /** FROM tableName (may include an alias, e.g. "users u") */
    IQueryBuilder from(String table);

    /** Adds a WHERE condition, ANDed with any earlier ones */
    IQueryBuilder where(String condition, Object... values);

    /** Same as where() */
    IQueryBuilder and(String condition, Object... values);

    /** Adds one group of OR conditions, ANDed with the others */
    IQueryBuilder whereAny(String... conditions);

    /** INNER JOIN table ON condition */
    IQueryBuilder innerJoin(String table, String on);

    /** LEFT JOIN table ON condition */
    IQueryBuilder leftJoin(String table, String on);

    /** RIGHT JOIN table ON condition */
    IQueryBuilder rightJoin(String table, String on);

    /** GROUP BY col1, col2, ... */
    IQueryBuilder groupBy(String... columns);

    /** Sets the HAVING condition (requires groupBy) */
    IQueryBuilder having(String condition, Object... values);

    /** ORDER BY column direction; call again to add secondary sorts */
    IQueryBuilder orderBy(String column, String direction);

    /** LIMIT n */
    IQueryBuilder limit(int n);

    /** OFFSET n (requires limit) */
    IQueryBuilder offset(int n);

    /** Adds DISTINCT after SELECT */
    IQueryBuilder distinct();

    /** Values for the ? placeholders, in SQL order */
    Object[] getValues();

    /** Assembles the final SQL string */
    String build();

    /** Clears all state so the builder can be reused */
    void reset();
}