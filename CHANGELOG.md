# Changelog

## 2.0.1

In 2.0.0, `UPDATE` and `DELETE` did not bracket each `where()` condition. A condition containing `OR`, combined with another `where()`, could affect more rows than intended. This is fixed in 2.0.1.

## 2.0.0

Breaking changes when upgrading from 1.x:

| 1.x | 2.0.0 |
|---|---|
| `DatabaseConnection` singleton, configured by system properties | Pass your own `Connection` to `QueryExecutor` |
| `TransactionManager.placeOrder()` | `Transactions.inTransaction()` with any `DataSource` |
| `or()` | `whereAny()`, or `OR` inside one `where()` condition |
| A second `where()` replaced the first (SELECT) | Conditions are joined with `AND` |
| `limit(0)` was ignored | Returns no rows |
| Any table or column name accepted in writes and `orderBy()` | Unsafe names throw `IllegalArgumentException` |

Do not use 1.0.0: it shipped with a hardcoded default database password.
