# Auto Table Creation Configuration Guide

## Overview
The application is configured to automatically create and update database tables based on JPA entity annotations using Hibernate's DDL (Data Definition Language) feature.

## Configuration Properties

### Current Configuration in `application.properties`:

```properties
# Database Connection
spring.datasource.url=jdbc:mysql://localhost:3306/expense_tracker
spring.datasource.username=springstudent
spring.datasource.password=springstudent
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Hibernate DDL Auto Configuration
spring.jpa.hibernate.ddl-auto=update

# SQL Logging
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Dialect Configuration
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

## DDL-Auto Options

### 1. **update** (Current - Recommended for Development)
```properties
spring.jpa.hibernate.ddl-auto=update
```
- ✅ Creates missing tables
- ✅ Adds missing columns to existing tables
- ✅ Doesn't drop existing tables
- ✅ Preserves existing data
- ⚠️ Won't remove columns you no longer need
- **Best for**: Development and production

### 2. **create**
```properties
spring.jpa.hibernate.ddl-auto=create
```
- ✅ Creates new tables from scratch
- ❌ Drops existing tables every time app starts
- ❌ **LOSES ALL DATA** on restart
- **Never use in production**
- **Use when**: Testing with clean database

### 3. **create-drop**
```properties
spring.jpa.hibernate.ddl-auto=create-drop
```
- ✅ Creates tables at startup
- ❌ Drops tables when application closes
- ❌ **LOSES ALL DATA**
- **Best for**: Unit testing only

### 4. **validate**
```properties
spring.jpa.hibernate.ddl-auto=validate
```
- ✅ Validates that entity mappings match database schema
- ❌ Doesn't create or modify tables
- ❌ Throws error if entities don't match database
- **Best for**: Production (with pre-created schema)

### 5. **none**
```properties
spring.jpa.hibernate.ddl-auto=none
```
- Disables all DDL operations
- Assumes database schema already exists
- **Best for**: Production environments

## Tables Auto-Created

When the application starts with `ddl-auto=update`, Hibernate automatically creates these tables:

### 1. User Table
```sql
CREATE TABLE `user` (
  `user_id` BIGINT NOT NULL AUTO_INCREMENT,
  `user_name` VARCHAR(255) NOT NULL UNIQUE,
  `password` VARCHAR(255) NOT NULL,
  `email` VARCHAR(255) NOT NULL UNIQUE,
  `full_name` VARCHAR(255) NOT NULL,
  `crt_dt` TIMESTAMP NOT NULL,
  PRIMARY KEY (`user_id`)
)
```

### 2. Expense Table
```sql
CREATE TABLE `expense` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `amount` DECIMAL(19,2) NOT NULL,
  `date` DATE NOT NULL,
  `description` VARCHAR(200) NOT NULL,
  `crt_dt` TIMESTAMP NOT NULL,
  `active_flag` INT NOT NULL,
  `user_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  FOREIGN KEY (`user_id`) REFERENCES `user`(`user_id`)
)
```

## How It Works

### Entity Annotations Drive Table Creation

```java
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "user_name", unique = true, nullable = false)
    private String userName;
    
    @Column(nullable = false)
    private String password;
    
    @Column(unique = true, nullable = false)
    private String email;
    
    @Column(name = "full_name", nullable = false)
    private String fullName;
    
    @Column(name = "crt_dt", nullable = false)
    private Timestamp crtDt;
}
```

**Hibernate reads these annotations and:**
1. Creates table named "user" (from `@Table`)
2. Creates column "user_id" as BIGINT PRIMARY KEY with AUTO_INCREMENT
3. Creates column "user_name" as VARCHAR with UNIQUE constraint
4. Creates column "password" as VARCHAR NOT NULL
5. Creates column "email" as VARCHAR with UNIQUE constraint
6. Creates column "full_name" as VARCHAR NOT NULL
7. Creates column "crt_dt" as TIMESTAMP NOT NULL

## Logging Configuration

### Current Settings:
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### What This Does:
- **show-sql=true**: Prints all SQL queries to console
- **format_sql=true**: Formats SQL nicely (indented, readable)

### Console Output Example:
```sql
create table expense (
    id bigint not null auto_increment,
    name varchar(100) not null,
    amount decimal(19,2) not null,
    date date not null,
    description varchar(200) not null,
    crt_dt timestamp not null,
    active_flag integer not null,
    user_id bigint not null,
    primary key (id)
)
```

### Production Configuration (Disable Logging):
```properties
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=false
```

## Advanced Hibernate Properties

### Add to application.properties for better logging:

```properties
# Hibernate Statistics
spring.jpa.properties.hibernate.generate_statistics=true
logging.level.org.hibernate.stat=DEBUG

# SQL Dialect Hints
spring.jpa.properties.hibernate.jdbc.batch_size=20
spring.jpa.properties.hibernate.jdbc.fetch_size=50

# Optimistic Locking (Version column)
spring.jpa.properties.hibernate.jdbc.batch_versioned_data=true

# Connection Pooling
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
```

## Recommended Configurations by Environment

### Development (Current):
```properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

### Testing:
```properties
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=false
spring.datasource.url=jdbc:h2:mem:testdb
```

### Production:
```properties
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false
spring.datasource.url=jdbc:mysql://prod-server:3306/expense_tracker
```

## Common Issues & Solutions

### Issue 1: "Table already exists"
**Cause**: `ddl-auto=create` when table exists
**Solution**: Change to `update` or `validate`

### Issue 2: "Column not found"
**Cause**: Entity property added but column doesn't exist
**Solution**: `ddl-auto=update` will create it automatically

### Issue 3: Data Lost on Restart
**Cause**: Using `create` or `create-drop`
**Solution**: Use `update` for development, `validate` for production

### Issue 4: Foreign Key Constraint Errors
**Cause**: Tables created in wrong order
**Solution**: Hibernate handles order automatically; ensure `@ManyToOne` annotations are correct

## Database Prerequisites

### Before Running Application:

1. **MySQL Running**:
```bash
mysql -u root -p
```

2. **Create Database**:
```sql
CREATE DATABASE IF NOT EXISTS expense_tracker;
CREATE USER 'springstudent'@'localhost' IDENTIFIED BY 'springstudent';
GRANT ALL PRIVILEGES ON expense_tracker.* TO 'springstudent'@'localhost';
FLUSH PRIVILEGES;
```

3. **Verify Connection**:
```bash
mysql -u springstudent -p -e "USE expense_tracker; SHOW TABLES;"
```

## Monitoring Table Creation

### Check Console Output on Startup:
```
create table user (user_id bigint not null auto_increment, ...)
create table expense (id bigint not null auto_increment, ...)
```

### Query Database After Startup:
```sql
USE expense_tracker;
SHOW TABLES;
DESC user;
DESC expense;
```

### Verify Foreign Keys:
```sql
SELECT CONSTRAINT_NAME, TABLE_NAME, REFERENCED_TABLE_NAME 
FROM INFORMATION_SCHEMA.REFERENTIAL_CONSTRAINTS 
WHERE CONSTRAINT_SCHEMA = 'expense_tracker';
```

## Performance Tips

1. **Disable ddl-auto in production**: Set to `validate`
2. **Lazy load relationships**: Use `FetchType.LAZY`
3. **Index frequently queried columns**: Use `@Column(unique=true)` or `@Index`
4. **Enable batch processing**: Set `jdbc.batch_size=20`
5. **Connection pooling**: Configure HikariCP parameters

## Automatic Schema Updates

### Add New Column to Entity:
```java
@Column(nullable = false)
private String newField; // Will be auto-created with next restart
```

### Add Relationship:
```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id")
private User user; // Foreign key auto-created
```

### Add New Entity:
```java
@Entity
@Table(name = "new_table")
public class NewEntity { // New table auto-created
    // ...
}
```

With `ddl-auto=update`, all these changes are applied automatically on next startup! 🚀
