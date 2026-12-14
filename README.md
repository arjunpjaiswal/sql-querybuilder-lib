# SQL QueryBuilder

[![](https://jitpack.io/v/arjunpjaiswal/sql-querybuilder-lib.svg)](https://jitpack.io/#arjunpjaiswal/sql-querybuilder-lib)

A small fluent SQL builder for Java 17 and MySQL. It generates parameterized SELECT, INSERT, UPDATE and DELETE statements, runs them over plain JDBC, and refuses UPDATE or DELETE without a WHERE clause. No Spring or ORM required.

Built to understand JDBC, transactions and API design. For complex production needs, look at jOOQ or JDBI.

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

Writes:

```java
UpdateQueryBuilder update = new UpdateQueryBuilder()
        .update("users")
        .set("city", "Delhi")
        .where("id = ?", 1);

executor.executeUpdate(update.build(), update.getValues());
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

## A concurrency bug this project fixed

The demo's order service used to read the stock, subtract in Java and write it back. With 10 concurrent buyers, all 10 orders could succeed while the stock fell by only 6.

The fix is a single conditional update, run before inserting the order:

```sql
UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?
```

`OrderServiceConcurrencyTest` covers it.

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

## Project layout

- `sql-querybuilder-core`: the library
- `sql-querybuilder-demo`: an e-commerce example using HikariCP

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