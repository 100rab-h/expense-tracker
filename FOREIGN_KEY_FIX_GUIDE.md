# Foreign Key Not Showing - Solutions & Troubleshooting

## Problem
Foreign key constraint between `expense` and `user` tables is not being created or visible in the database.

## Root Causes

### 1. **Tables Already Exist (Most Common)**
If tables were created before the relationship was added:
- `ddl-auto=update` doesn't retroactively add foreign keys to existing tables
- The `user_id` column exists but without the constraint

### 2. **Missing Explicit Foreign Key Configuration**
Without `@ForeignKey` annotation, Hibernate may not create the constraint properly.

### 3. **Nullable Issues**
If `user_id` column allows NULL but shouldn't, the constraint won't be created.

## Solution 1: Update Entity (Already Done ✅)

### Updated Expense Entity:
```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", 
            nullable = false, 
            foreignKey = @ForeignKey(name = "fk_expense_user"))
private User user;
```

**What this does:**
- `nullable = false` - user_id cannot be NULL
- `@ForeignKey(name = "fk_expense_user")` - Explicitly names the foreign key constraint
- `fetch = FetchType.LAZY` - Loads user data only when needed (performance)

## Solution 2: Recreate Tables (Recommended for Development)

### Option A: Using `ddl-auto=create-drop`

**WARNING**: This deletes all data!

```properties
# application.properties
spring.jpa.hibernate.ddl-auto=create-drop
```

**Steps:**
1. Stop the application
2. Change property to `create-drop`
3. Start application (tables recreated)
4. Change back to `update`
5. Restart application

### Option B: Manual Database Reset

```sql
-- Stop application first!

-- Drop existing tables
USE expense_tracker;
DROP TABLE IF EXISTS expense;
DROP TABLE IF EXISTS user;

-- Restart application - tables recreated with foreign keys
```

### Option C: Delete and Recreate Database

```sql
DROP DATABASE expense_tracker;
CREATE DATABASE expense_tracker;
CREATE USER 'springstudent'@'localhost' IDENTIFIED BY 'springstudent';
GRANT ALL PRIVILEGES ON expense_tracker.* TO 'springstudent'@'localhost';
FLUSH PRIVILEGES;
```

Then restart the application.

## Solution 3: Manual SQL - Add Foreign Key

### If you want to keep existing data:

```sql
-- Check if column exists
ALTER TABLE expense 
ADD COLUMN user_id BIGINT;

-- Add the foreign key constraint
ALTER TABLE expense 
ADD CONSTRAINT fk_expense_user 
FOREIGN KEY (user_id) REFERENCES user(user_id);

-- Set existing expenses to a user (e.g., first user)
UPDATE expense SET user_id = 1 WHERE user_id IS NULL;

-- Make user_id NOT NULL
ALTER TABLE expense 
MODIFY user_id BIGINT NOT NULL;
```

## Solution 4: Complete Configuration for Fresh Start

### 1. Update `application.properties`:
```properties
spring.application.name=expense-tracker
server.port=8081

# JDBC properties
spring.datasource.url=jdbc:mysql://localhost:3306/expense_tracker
spring.datasource.username=springstudent
spring.datasource.password=springstudent

# JPA/Hibernate Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect

# Enable foreign key constraints
spring.jpa.properties.hibernate.dialect.storage_engine=innodb

# Driver Configuration
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# Hibernate DDL generation with explicit constraints
spring.jpa.properties.hibernate.generate_statistics=false
```

### 2. Ensure User Entity Has Proper Annotations:
```java
@Entity
@Data
@Table(name = "user")
public class User implements UserDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;
    
    // ... other fields ...
}
```

### 3. Ensure Expense Entity Has Proper Relationship:
```java
@Entity
@Data
@Table(name = "expense")
public class Expense {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // ... other fields ...
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, 
                foreignKey = @ForeignKey(name = "fk_expense_user"))
    private User user;
    
    @PrePersist
    public void prePersist() {
        if (this.crtDt == null) {
            this.crtDt = new Timestamp(System.currentTimeMillis());
        }
        this.activeFlag = 1;
    }
}
```

## Verify Foreign Key in MySQL

### Check if foreign key exists:
```sql
USE expense_tracker;

-- View all foreign keys
SELECT CONSTRAINT_NAME, TABLE_NAME, REFERENCED_TABLE_NAME 
FROM INFORMATION_SCHEMA.REFERENTIAL_CONSTRAINTS 
WHERE CONSTRAINT_SCHEMA = 'expense_tracker';

-- Alternative: Check table structure
DESC expense;

-- Look for: user_id | bigint | NO | MUL | NULL | (shows it's a foreign key)
```

### Create foreign key manually if needed:
```sql
-- First, ensure user_id column exists
ALTER TABLE expense ADD COLUMN user_id BIGINT;

-- Add the constraint
ALTER TABLE expense 
ADD CONSTRAINT fk_expense_user 
FOREIGN KEY (user_id) REFERENCES user(user_id);

-- Verify it was created
SHOW CREATE TABLE expense;
```

## Console Output to Look For

### When application starts with correct foreign key:

```
create table expense (
    id bigint not null auto_increment,
    name varchar(100) not null,
    amount decimal(19,2) not null,
    date date not null,
    description varchar(200) not null,
    crt_dt timestamp not null,
    active_flag integer not null,
    user_id bigint not null,
    primary key (id),
    constraint fk_expense_user 
    foreign key (user_id) 
    references user (user_id)
)
```

If you don't see the foreign key constraint, the tables weren't recreated.

## Quick Fix Steps (In Order)

### For Development Environment:

1. **Stop Application**
2. **Delete expense table**:
   ```sql
   DROP TABLE expense;
   ```
3. **Start Application** - Table recreated with FK
4. **Verify**:
   ```sql
   SHOW CREATE TABLE expense;
   ```

### For Production (Keep Data):

1. **Backup data**
2. **Run manual SQL**:
   ```sql
   ALTER TABLE expense ADD CONSTRAINT fk_expense_user 
   FOREIGN KEY (user_id) REFERENCES user(user_id);
   ```
3. **Verify constraint created**
4. **Test application**

## Common Issues & Fixes

| Issue | Cause | Solution |
|-------|-------|----------|
| Foreign key not created | Tables pre-exist | Drop and recreate or use manual SQL |
| Foreign key conflicts | Data integrity issue | Ensure all expenses have valid user_id |
| Cannot insert into expense | Foreign key violation | Set user_id before inserting |
| Cannot delete user | Foreign key dependency | Delete expenses first or use ON DELETE CASCADE |

## Add Cascade Delete (Optional)

If you want expenses deleted when user is deleted:

```java
@ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
@JoinColumn(name = "user_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_expense_user"))
private User user;
```

Or in MySQL:

```sql
ALTER TABLE expense DROP FOREIGN KEY fk_expense_user;
ALTER TABLE expense ADD CONSTRAINT fk_expense_user 
FOREIGN KEY (user_id) REFERENCES user(user_id) 
ON DELETE CASCADE;
```

## After Fix

1. **Restart Application**
2. **Check Console** - Should see FK creation
3. **Verify MySQL** - Run SHOW CREATE TABLE expense;
4. **Test** - Add expense, verify user_id is set
5. **Success** - Foreign key constraint active ✅
