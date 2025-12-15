# PostgreSQL Setup Guide

## Configuration Applied

Your application is now configured to use PostgreSQL instead of H2 in-memory database.

### Changes Made:

1. **Database Driver**: Changed from H2 to PostgreSQL
2. **Connection URL**: `jdbc:postgresql://localhost:5432/postgres`
3. **Hibernate Dialect**: Changed to `PostgreSQLDialect`
4. **DDL Auto**: Changed from `create-drop` to `update`
   - `update`: Creates tables if they don't exist, updates schema if needed, but preserves data
   - Data will persist between application restarts

### Connection Details:
- **Host**: localhost
- **Port**: 5432
- **Database**: postgres
- **Username**: postgres
- **Password**: xxxxxxx (configured in application.properties)

## Important Notes:

### 1. DDL-Auto Setting: `update`
- Tables are created automatically on first run
- Schema updates automatically when entities change
- **Data persists** between application restarts (unlike H2's `create-drop`)
- For production, consider using `validate` or Flyway/Liquibase for migrations

### 2. Data Persistence
Unlike H2 in-memory database:
- ✅ Data survives application restarts
- ✅ Tables remain even after stopping the app
- ✅ You can view data using PostgreSQL tools (pgAdmin, DBeaver, etc.)

### 3. First Run
When you start the application, Hibernate will:
1. Connect to PostgreSQL
2. Create `accounts` and `transactions` tables if they don't exist
3. Your bank application will be ready to use

## Testing the Connection

### Step 1: Verify PostgreSQL is Running
```bash
# Check if PostgreSQL service is running (Windows)
sc query postgresql-x64-16

# Or try connecting with psql
psql -U postgres -d postgres
```

### Step 2: Restart Your Application
Stop the current application (Ctrl+C in the terminal where it's running) and restart:
```bash
mvn spring-boot:run
```

### Step 3: Check Logs
Look for these success messages:
```
HikariPool-1 - Starting...
HikariPool-1 - Start completed.
Hibernate: create table accounts ...
Hibernate: create table transactions ...
```

### Step 4: Test APIs
```bash
# Create an account
curl -X POST http://localhost:8080/api/bank/accounts -H "Content-Type: application/json" -d "{\"accountNumber\":\"ACC001\",\"accountHolderName\":\"John Doe\",\"balance\":5000.00}"

# Get all accounts
curl http://localhost:8080/api/bank/accounts
```

## Viewing Data in PostgreSQL

### Option 1: Using psql (Command Line)
```sql
-- Connect to database
psql -U postgres -d postgres

-- List tables
\dt

-- View accounts
SELECT * FROM accounts;

-- View transactions
SELECT * FROM transactions;

-- Exit
\q
```

### Option 2: Using pgAdmin or DBeaver
1. Install pgAdmin or DBeaver
2. Create connection with your credentials
3. Browse tables under: `postgres` → `public` → `Tables`

## Troubleshooting

### Connection Refused Error
```
Error: Connection refused: connect
```
**Solution**: Make sure PostgreSQL service is running
```bash
# Windows - Start PostgreSQL service
net start postgresql-x64-16
```

### Authentication Failed
```
Error: password authentication failed for user "postgres"
```
**Solution**: Update password in `application.properties`

### Database Does Not Exist
```
Error: database "postgres" does not exist
```
**Solution**: Create the database first:
```sql
psql -U postgres
CREATE DATABASE postgres;
```

### Port Already in Use
```
Error: Port 5432 is already in use
```
**Solution**: Another PostgreSQL instance is running. Either:
1. Stop the other instance
2. Change the port in `application.properties`

## Switching Between H2 and PostgreSQL

### To use H2 (for testing):
Create `application-dev.properties`:
```properties
spring.datasource.url=jdbc:h2:mem:bankdb
spring.datasource.driver-class-name=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
spring.h2.console.enabled=true
```

Run with: `mvn spring-boot:run -Dspring-boot.run.profiles=dev`

### To use PostgreSQL (production):
Keep the current `application.properties` as is.

## Next Steps

1. ✅ PostgreSQL is now configured
2. ✅ Restart your application
3. ✅ Test the APIs
4. ✅ Data will persist in PostgreSQL database
5. Consider adding database migration tools (Flyway/Liquibase) for production
