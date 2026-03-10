# Personal Finance & Expense Management System

A robust, scalable Personal Finance & Expense Management System built with **Spring Boot 3.x** featuring multi-tenant architecture, transaction-date based calculations, and zero-loss scheduler recovery.

## 🏗️ Architecture Overview

### Key Features

- **Multi-Tenant Architecture**: Separate profiles for "Self" and "Spouse" with isolated data
- **Transaction-Date Engine**: All calculations based on `transaction_date`, not `entry_date`
- **Retroactive Change Handling**: Automatic recalculation when historical data is modified
- **Zero-Loss Schedulers**: Missed job recovery using ShedLock and audit tables
- **Delta Detection**: Email reports sent only when data changes
- **Immutable Audit Trail**: Complete transaction ledger for compliance

## 🛠️ Technical Stack

| Component | Technology |
|-----------|-----------|
| Framework | Spring Boot 3.5.11 |
| Language | Java 21 |
| Database | MySQL 8.0+ |
| Security | Spring Security + JWT |
| Scheduling | Spring Scheduler + ShedLock |
| Email | JavaMailSender (Gmail SMTP) |
| Migration | Flyway |
| API Docs | SpringDoc OpenAPI 3.0 |
| Build Tool | Maven |

## 📊 Entity Relationship Diagram (ERD)

### Core Entities

```
┌─────────────────┐
│     Users       │
├─────────────────┤
│ id (PK)         │──┐
│ username        │  │
│ email           │  │
│ password_hash   │  │
│ enabled         │  │
└─────────────────┘  │
                     │
                     │ 1:N
                     ▼
┌─────────────────────────┐
│    UserProfiles         │
├─────────────────────────┤
│ id (PK)                 │──┐
│ user_id (FK)            │  │
│ profile_type (ENUM)     │  │ (SELF/SPOUSE)
│ full_name               │  │
│ pan_number              │  │
│ aadhar_number           │  │
└─────────────────────────┘  │
                             │ 1:N
        ┌────────────────────┼────────────────────┐
        │                    │                    │
        ▼                    ▼                    ▼
┌──────────────┐   ┌──────────────┐   ┌──────────────┐
│  Accounts    │   │IncomeRecords │   │  Expenses    │
├──────────────┤   ├──────────────┤   ├──────────────┤
│ id (PK)      │   │ id (PK)      │   │ id (PK)      │
│ profile_id   │   │ profile_id   │   │ profile_id   │
│ account_type │   │ account_id   │   │ account_id   │
│ balance      │   │ income_type  │   │ category     │
└──────────────┘   │ gross_amount │   │ amount       │
                   │ net_amount   │   │ is_recurring │
                   │ pf_employee  │   └──────────────┘
                   │ pf_employer  │
                   │ tax_deducted │
                   │ **transaction_date** │
                   │ entry_date   │
                   └──────────────┘

        ┌────────────────────┼────────────────────┐
        │                    │                    │
        ▼                    ▼                    ▼
┌──────────────┐   ┌──────────────┐   ┌──────────────┐
│ Investments  │   │  TaxRecords  │   │ Transactions │
├──────────────┤   ├──────────────┤   ├──────────────┤
│ id (PK)      │   │ id (PK)      │   │ id (PK)      │
│ profile_id   │   │ profile_id   │   │ profile_id   │
│ type (ENUM)  │   │ financial_yr │   │ account_id   │
│ principal    │   │ form_26as    │   │ trans_type   │
│ maturity_dt  │   │ itr_filed    │   │ reference_id │
│ status       │   │ refund_amt   │   │ debit_amt    │
└──────────────┘   └──────────────┘   │ credit_amt   │
                                      │ **transaction_date** │
                                      │ entry_date   │
                                      └──────────────┘
```

### Scheduler & Audit Tables

```
┌─────────────────────┐   ┌─────────────────────┐   ┌─────────────────────┐
│  SchedulerAudit     │   │     EmailLogs       │   │ RecalculationQueue  │
├─────────────────────┤   ├─────────────────────┤   ├─────────────────────┤
│ id (PK)             │   │ id (PK)             │   │ id (PK)             │
│ job_name            │   │ profile_id (FK)     │   │ profile_id (FK)     │
│ scheduled_time      │   │ recipient_email     │   │ entity_type         │
│ execution_time      │   │ email_type          │   │ entity_id           │
│ status (ENUM)       │   │ content_hash        │   │ original_date       │
│ duration_ms         │   │ sent_at             │   │ new_date            │
│ error_message       │   │ status (ENUM)       │   │ status (ENUM)       │
└─────────────────────┘   │ retry_count         │   └─────────────────────┘
                          └─────────────────────┘
```

## 🔑 Key Design Patterns

### 1. Transaction-Date vs Entry-Date Logic

```java
// All calculations use transaction_date
@Query("SELECT i FROM IncomeRecord i WHERE i.transactionDate BETWEEN :start AND :end")
List<IncomeRecord> findByDateRange(LocalDate start, LocalDate end);

// If retroactive entry detected
if (transactionDate.isBefore(LocalDate.now().minusDays(7))) {
    retroactiveChangeService.queueRecalculation(...);
}
```

### 2. Zero-Loss Scheduler Recovery

```java
@EventListener(ApplicationReadyEvent.class)
public void recoverMissedJobs() {
    LocalDateTime cutoffDate = LocalDateTime.now().minus(90, ChronoUnit.DAYS);
    List<SchedulerAudit> missedJobs = schedulerAuditRepository.findMissedJobs(cutoffDate);
    
    for (SchedulerAudit missed : missedJobs) {
        // Re-execute missed job
        executeJob(missed.getJobName());
    }
}
```

### 3. Delta Detection for Emails

```java
String contentHash = generateHash(emailContent);
var lastReport = emailLogRepository.findLastSentReport(profileId, reportPeriod);

if (lastReport.isPresent() && lastReport.get().getContentHash().equals(contentHash)) {
    log.info("Content unchanged - skipping email");
    return;
}
```

## 🚀 Getting Started

### Prerequisites

- Java 21
- MySQL 8.0+
- Maven 3.8+

### Database Setup

```sql
CREATE DATABASE personal_finance_db;
CREATE USER 'finance_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON personal_finance_db.* TO 'finance_user'@'localhost';
FLUSH PRIVILEGES;
```

### Configuration

Update `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/personal_finance_db
    username: finance_user
    password: your_password
  
  mail:
    username: your-email@gmail.com
    password: your-app-password

jwt:
  secret: YourSuperSecretKey256BitsLong
```

### Build & Run

```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Or run JAR
java -jar target/Personal-Finance-Expense-0.0.1-SNAPSHOT.jar
```

### Access Swagger UI

```
http://localhost:8080/swagger-ui.html
```

## 📡 API Endpoints

### Authentication

- `POST /api/v1/auth/login` - Login and get JWT token

### Income Management

- `POST /api/v1/income` - Create income record
- `PUT /api/v1/income/{id}` - Update income record (triggers recalculation if date changed)
- `GET /api/v1/income/profile/{profileId}` - Get all income records
- `DELETE /api/v1/income/{id}` - Soft delete income record

### Financial Summary

- `GET /api/v1/summary/monthly?profileId={id}&startDate={date}&endDate={date}` - Monthly summary
- `GET /api/v1/summary/current-month?profileId={id}` - Current month summary
- `GET /api/v1/summary/previous-month?profileId={id}` - Previous month summary

### Statements

- `POST /api/v1/statements/export` - Generate and email detailed statement
- `POST /api/v1/statements/export/current-month` - Export current month
- `POST /api/v1/statements/export/previous-month` - Export previous month

### Transactions (Immutable Ledger)

- `GET /api/v1/transactions?profileId={id}&startDate={date}&endDate={date}` - Get transaction history
- `GET /api/v1/transactions/{id}` - Get specific transaction

## ⚙️ Scheduler Jobs

| Job Name | Schedule | Purpose |
|----------|----------|---------|
| `monthlyReportScheduler` | 1st of month @ 9 AM | Send monthly financial reports |
| `emailRetryScheduler` | Every hour | Retry failed emails |
| `recalculationQueueProcessor` | Every 15 minutes | Process retroactive changes |

## 🔐 Security

- **JWT Authentication**: Bearer token-based authentication
- **BCrypt Password Encoding**: Secure password storage
- **Role-Based Access Control**: `@PreAuthorize` annotations
- **Multi-Tenant Isolation**: Profile-based data segregation

## 📧 Email Features

- **Retry Mechanism**: Exponential backoff for failed emails
- **Delta Detection**: SHA-256 hash comparison to avoid duplicate emails
- **Revised Statements**: Automatic notification when historical data changes
- **HTML Templates**: Professional email formatting with tables

## 🧪 Testing

```bash
# Run tests
mvn test

# Run with coverage
mvn clean verify
```

## 📝 Database Migrations

Flyway migrations are located in `src/main/resources/db/migration/`:

- `V1__Initial_Schema.sql` - Creates all tables, indexes, and constraints

## 🎯 Business Logic Highlights

### Retroactive Transaction Handling

When a transaction's `transaction_date` is modified:

1. **Detection**: System detects date change in service layer
2. **Queueing**: Creates entry in `recalculation_queue`
3. **Processing**: Scheduler processes queue asynchronously
4. **Recalculation**: Updates all affected monthly summaries
5. **Notification**: Sends "Revised Statement" email if report was already sent

### Stateful Schedulers

ShedLock ensures:
- Only one instance runs in distributed environment
- `scheduler_audit` table tracks all executions
- Missed jobs detected on startup
- Automatic recovery within configurable lookback period (default: 90 days)

## 🏆 Best Practices Implemented

✅ **Soft Deletes**: All entities support soft delete with `deleted_at` timestamp  
✅ **Audit Timestamps**: `created_at`, `updated_at` on all tables  
✅ **Immutable Ledger**: Transaction table is append-only  
✅ **Database Constraints**: Enum checks, foreign keys, unique constraints  
✅ **Connection Pooling**: HikariCP with optimized settings  
✅ **Batch Processing**: Hibernate batch inserts/updates enabled  
✅ **API Versioning**: `/api/v1/` prefix for future compatibility  
✅ **OpenAPI Documentation**: Complete API documentation with examples  

## 📚 Future Enhancements

- [ ] PDF report generation with iText
- [ ] Dashboard with charts (Chart.js integration)
- [ ] Budget planning and alerts
- [ ] Mobile app (React Native)
- [ ] Export to Excel/CSV
- [ ] Tax calculation engine
- [ ] Multi-currency support
- [ ] Recurring transaction templates

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Open a Pull Request

## 📄 License

This project is licensed under the Apache License 2.0.

## 📞 Support

For issues and questions:
- Email: support@aakashnews.com
- GitHub Issues: [Create an issue](https://github.com/aakashnews/personal-finance/issues)

---

**Built with ❤️ using Spring Boot by Senior Java Backend Architects**

