# Oracle Daily Atomic Counter

Educational Java 11 / Spring Boot 2.7.18 demo of daily, atomic batch allocation of image filenames. All data and naming conventions are generic. This is not a production banking application.

## Compatibility
Spring Boot 3 requires Java 17+. This demo uses Spring Boot 2.7.18 for Java 11 compatibility. Spring Boot 2.7 is no longer under open-source support; use an organization-approved supported runtime and dependencies for production.

## How it works
A request asks for 2 or 3 filenames. The Oracle procedure atomically increments the row for the business date and returns the upper end of the reserved range. Java calculates the first number as last - count + 1. The allocation transaction commits before the names are returned. Concurrent requests and separate application instances using the same database therefore receive disjoint ranges. Gaps are permitted, and retries can reserve new ranges. A new date gets a new row; no reset scheduler is necessary.

Example: last counter 100, request A allocates 3 (101–103), request B allocates 2 (104–105). Order depends on lock acquisition, not HTTP arrival time.

## Run locally
1. Install Java 11, Maven and an Oracle database. Create a dedicated demo schema with permission to create tables and procedures.
2. Run database/create_table.sql and database/atomic_counter_procedure.sql in that schema using SQLcl or SQL*Plus (or SQL Developer Run Script).
3. Set DB_URL (for example jdbc:oracle:thin:@//localhost:1521/FREEPDB1), DB_USER and DB_PASSWORD in your environment.
4. Run mvn spring-boot:run.
5. POST to http://localhost:8080/api/mandates/image-names with JSON {"imageCount":3}. The Postman collection contains an example.
6. Run mvn test for unit tests. Run mvn -Dtest=CounterConcurrencyIT test against the initialized Oracle demo schema for real concurrent allocation verification.

Business date is derived in Asia/Kolkata by default, and filenames include a year, day of year, and nine-digit counter. All instances must use the same business time policy and shared database. The counter cannot exceed 999999999 per day.

## Load testing
Open load-testing/concurrency-test.jmx in JMeter or run jmeter -n -t load-testing/concurrency-test.jmx -l results.jtl. Use only your authorized local/test deployment. Start small. Observe lock waits, connection pool saturation, p95/p99 latency and throughput. The JMeter plan checks HTTP success; the Oracle integration test checks non-overlapping allocations. Do not run against production.

## Limits and production integration
This demo allocates filenames only, not real mandates or uploads. It deliberately accepts an image count rather than Base64 data. Validate actual files and business rules before allocation. Persist the mapping to the request with a database unique constraint on final filenames, implement idempotency and durable upload staging, and upload outside the counter transaction. A retry after a committed allocation can leave a gap. No global throughput guarantee: the daily row is a serialization point. No Redis or Kafka is required. No real bank schema, prefixes, data, credentials or SFTP paths are included.
