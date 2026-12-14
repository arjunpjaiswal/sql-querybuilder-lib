# SQL QueryBuilder

[![](https://jitpack.io/v/arjunpjaiswal/sql-querybuilder-lib.svg)](https://jitpack.io/#arjunpjaiswal/sql-querybuilder-lib)

A lightweight library for writing SQL over plain JDBC in Java. Build queries with a fluent API instead of joining strings, even when filters are optional.

- Parameterized values through `?`
- Blocks `UPDATE` and `DELETE` without a `WHERE` clause
- Transaction helper that rolls back on any error
- No Spring or ORM needed, but works with `JdbcTemplate`

Built to understand JDBC, transactions and API design. For complex production needs, look at jOOQ or JDBI.

## Requirements

- Java 17 or later
- MySQL 8.4 or later (developed against 9.6)
- Maven or Gradle

## Install (JitPack)

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependency>
  <groupId>com.github.arjunpjaiswal.sql-querybuilder-lib</groupId>
  <artifactId>sql-querybuilder-core</artifactId>
  <version>2.0.0</version>
</dependency>
```

Gradle:

```groovy
repositories {
    maven { url 'https://jitpack.io' }
}
dependencies {
    implementation 'com.github.arjunpjaiswal.sql-querybuilder-lib:sql-querybuilder-core:2.0.0'
}
```

The MySQL driver is included transitively. Bring your own connection or connection pool.

## Usage

Query with optional filters:

```java
SelectQueryBuilder query = new SelectQueryBuilder()
        .select("id", "name")
        .from("users");

if (city != null)   query.where("city = ?", city);
if (minAge != null) query.where("age >= ?", minAge);

List<Map<String, Object>> rows =
        new QueryExecutor(connection).executeQuery(query.build(), query.getValues());
```

`where()` calls are joined with `AND`. Use `whereAny()` for a bracketed `OR` group of fixed conditions, or `where("city = ? OR role = ?", city, role)` when the group has values.

Joins, grouping and pagination:

```java
SelectQueryBuilder report = new SelectQueryBuilder()
        .select("u.name", "SUM(o.total_price) AS total")
        .from("users u")
        .innerJoin("orders o", "o.user_id = u.id")
        .groupBy("u.id", "u.name")
        .having("SUM(o.total_price) > ?", 5000)
        .orderBy("total", "DESC")
        .limit(10)
        .offset(0);
```

`offset()` requires `limit()`, and negative values are rejected.

Writes:

```java
UpdateQueryBuilder update = new UpdateQueryBuilder()
        .update("users")
        .set("city", "Delhi")
        .where("id = ?", 1);

executor.executeUpdate(update.build(), update.getValues());

InsertQueryBuilder insert = new InsertQueryBuilder()
        .into("users")
        .set("name", "Alice")
        .set("email", "alice@example.com");

long id = executor.executeInsertGetKey(insert.build(), insert.getValues());

DeleteQueryBuilder delete = new DeleteQueryBuilder()
        .from("users")
        .where("id = ?", id);

executor.executeUpdate(delete.build(), delete.getValues());
```

Transactions work with any `DataSource`. Any exception rolls everything back:

```java
new Transactions(dataSource).inTransaction(connection -> {
    QueryExecutor executor = new QueryExecutor(connection);
    // every statement here shares one transaction
    return null;
});
```

The same SQL and values also work with Spring's `JdbcTemplate`:

```java
jdbcTemplate.queryForList(query.build(), query.getValues());
```

## Safety

- Pass user input only through `?` values.
- **Never** put user input into `select()`, `from()`, joins, `groupBy()` or condition strings. They are inserted into the SQL as written.
- Table and column names in INSERT, UPDATE, DELETE and `orderBy()` are checked for a safe format. If users choose a column, check it against your own allow-list too.

## Limitations

- Built and tested for MySQL only.
- Deeply nested conditions are awkward to express.
- Results are returned as `Map<String, Object>`, with no row mapping.
- No `IN` list helper or batch inserts.
- Executed SQL is printed to standard output.

## Upgrading from 1.x

Version 2.0.0 has breaking changes:

| 1.x | 2.0.0 |
|---|---|
| `DatabaseConnection` singleton, configured by system properties | Pass your own `Connection` to `QueryExecutor` |
| `TransactionManager.placeOrder()` | `Transactions.inTransaction()` with any `DataSource` |
| `or()` | `whereAny()`, or `OR` inside one `where()` condition |
| A second `where()` replaced the first (SELECT) | Conditions are joined with `AND` |
| `limit(0)` was ignored | Returns no rows |
| Any table or column name accepted in writes and `orderBy()` | Unsafe names throw `IllegalArgumentException` |

Do not use 1.0.0: it shipped with a hardcoded default database password.

## Project layout

- `sql-querybuilder-core`: the library
- `sql-querybuilder-demo`: an example e-commerce app (users, products, orders) that shows how to use the library, including transactional order placement

## Run the demo

**Warning:** the demo deletes all rows in `users`, `orders` and `products` in the database it connects to.

1. Run `sql-querybuilder-demo/schema.sql` in MySQL.
2. Build and run:

```bash
mvn clean install
java "-Ddb.password=yourpassword" -jar sql-querybuilder-demo/target/sql-querybuilder-demo-2.0.0-jar-with-dependencies.jar
```

`db.url` and `db.user` can be overridden the same way.

## Tests

`mvn test` runs the builder tests without a database.

The transaction and concurrency tests need a separate database named `querybuilder_test` with the same tables (run `sql-querybuilder-demo/schema_test.sql` once to create it). They delete its data, and run only when a password is given:

```bash
mvn clean install "-Ddb.password=yourpassword"
```

## License

MIT. See [LICENSE](LICENSE).