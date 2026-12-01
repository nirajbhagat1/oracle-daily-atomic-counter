# Spring Data JPA repository alternative

This is a second option alongside the existing Oracle stored procedure.
The original `/api/mandates/image-names` endpoint remains untouched.

## Example

`POST /api/repository-counter/image-names`

```json
{"imageCount":3}
```

The demo reserves a block of 2–3 sequence numbers per mandate.

## Logic

1. Run an atomic `UPDATE LAST_COUNTER = LAST_COUNTER + :count`.
2. If one row was updated, `SELECT LAST_COUNTER` while still holding the Oracle row lock in the same short transaction.
3. Otherwise, check whether today's date exists. If yes, fail rather than resetting an exhausted daily counter. If no, `INSERT` today's row.
4. If two requests raced to create the row, Oracle's date primary key rejects the losing `INSERT`; rollback and retry the whole transaction.
5. Commit before any subsequent file processing or SFTP operations.

**Round trips:** existing-day allocation runs UPDATE + SELECT (two statements), new day runs UPDATE + SELECT + INSERT (three statements). First-day conflict adds a retry. The stored procedure can do fewer client/database round trips and is preferable if throughput is critical.

**Do not use `@Async` for counter allocation**: filenames require the returned range, and asynchronous Java execution would not remove Oracle's row-lock serialization.

**Important:** Keep the counter date normalized to midnight and consistent with the chosen business timezone. Use a date primary key; permit gaps after failed uploads. Multiple instances share the same Oracle table. For production, add idempotency and durable image-to-request mapping; do not commit actual banking data or credentials to a public GitHub repository.

## Caveat

The JPA implementation intentionally uses additional SELECT statements because standard Spring Data JPA modifying queries only return the affected-row count. Oracle `UPDATE ... RETURNING INTO` via JDBC (or the existing stored procedure) is a more efficient one-round-trip option.

This code has not been run against a live Oracle database in this environment. Verify concurrent new-day requests and daily counter exhaustion in an integration test before production use.
