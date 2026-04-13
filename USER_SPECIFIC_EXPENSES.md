# User-Specific Expense Management - Implementation Guide

## Overview
Implemented user-specific expense management to ensure each user can only view, add, update, and delete their own expenses. All operations are tied to the currently authenticated user.

## Changes Made

### 1. **Expense Entity** (Updated)
```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id")
private User user;
```
- **Relationship**: Many-to-One mapping between Expense and User
- **FetchType.LAZY**: Loads user data only when explicitly accessed (better performance)
- **Foreign Key**: `user_id` column links expense to user

### 2. **ExpenseDto** (Updated)
Added two new fields:
```java
private Long userId;      // User ID who created the expense
private String userName;  // Username for display purposes
```

### 3. **ExpenseDao** (Updated)
Added user-specific query methods:
```java
// Find expenses by user and active flag (most commonly used)
List<Expense> findByUserAndActiveFlag(User user, Integer activeFlag);

// Find all expenses by user
List<Expense> findByUser(User user);

// Find by active flag only (kept for backward compatibility)
List<Expense> findByActiveFlag(Integer activeFlag);
```

### 4. **ExpenseService Interface** (Updated)
Added new methods:
```java
List<ExpenseDto> getAllExpenses();           // Get all active expenses for current user
boolean add(ExpenseDto expenseDto);          // Add expense for current user
boolean update(Long expenseId, ExpenseDto);  // Update user's own expense
boolean delete(Long expenseId);              // Soft delete user's own expense
ExpenseDto getExpenseById(Long expenseId);   // Get specific expense for current user
```

### 5. **ExpenseServiceImpl** (Completely Rewritten)

#### Key Features:

**a) Get Current Authenticated User:**
```java
private User getCurrentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.isAuthenticated()) {
        String userName = authentication.getName();
        Optional<User> user = userDao.findByUserName(userName);
        return user.orElse(null);
    }
    return null;
}
```
- Extracts authenticated user from SecurityContext
- Returns null if user not authenticated

**b) Get All Expenses (User-Specific):**
```java
@Override
public List<ExpenseDto> getAllExpenses() {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return List.of(); // Return empty list if not authenticated
    }
    
    // Fetch only current user's active expenses
    return expenseDao.findByUserAndActiveFlag(currentUser, 1).stream()
            .map(expense -> {
                ExpenseDto dto = new ExpenseDto();
                dto.setId(expense.getId());
                dto.setName(expense.getName());
                dto.setAmount(expense.getAmount());
                dto.setDescription(expense.getDescription());
                dto.setDate(expense.getDate());
                dto.setUserId(expense.getUser().getUserId());
                dto.setUserName(expense.getUser().getUsername());
                return dto;
            }).toList();
}
```
- Only returns expenses belonging to current user
- Only includes active expenses (activeFlag = 1)

**c) Add Expense (Auto-Associate with User):**
```java
@Override
public boolean add(ExpenseDto expenseDto) {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return false;
    }
    
    Expense expense = new Expense();
    expense.setName(expenseDto.getName());
    expense.setAmount(expenseDto.getAmount());
    expense.setDescription(expenseDto.getDescription());
    expense.setDate(expenseDto.getDate());
    expense.setUser(currentUser); // Auto-set current user
    expense.setActiveFlag(1);     // Set active
    
    expenseDao.save(expense);
    return true;
}
```
- Automatically associates expense with current user
- User cannot create expense for another user

**d) Update Expense (Ownership Validation):**
```java
@Override
public boolean update(Long expenseId, ExpenseDto expenseDto) {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return false;
    }
    
    Optional<Expense> expenseOpt = expenseDao.findById(expenseId);
    if (expenseOpt.isEmpty()) {
        return false;
    }
    
    Expense expense = expenseOpt.get();
    
    // Verify ownership before allowing update
    if (!expense.getUser().getUserId().equals(currentUser.getUserId())) {
        return false; // User trying to update another user's expense
    }
    
    // Update details
    expense.setName(expenseDto.getName());
    expense.setAmount(expenseDto.getAmount());
    expense.setDescription(expenseDto.getDescription());
    expense.setDate(expenseDto.getDate());
    
    expenseDao.save(expense);
    return true;
}
```
- Checks if expense belongs to current user before updating
- Rejects update if user doesn't own the expense

**e) Delete Expense (Soft Delete with Ownership Check):**
```java
@Override
public boolean delete(Long expenseId) {
    User currentUser = getCurrentUser();
    if (currentUser == null) {
        return false;
    }
    
    Optional<Expense> expenseOpt = expenseDao.findById(expenseId);
    if (expenseOpt.isEmpty()) {
        return false;
    }
    
    Expense expense = expenseOpt.get();
    
    // Verify ownership
    if (!expense.getUser().getUserId().equals(currentUser.getUserId())) {
        return false;
    }
    
    // Soft delete
    expense.setActiveFlag(0);
    expenseDao.save(expense);
    return true;
}
```
- Soft delete (sets activeFlag = 0)
- Verifies ownership before deletion
- Data not permanently lost

### 6. **View Template** (Updated)
Added username column to expense table:
```html
<thead>
    <tr>
        <th>Name</th>
        <th>Amount</th>
        <th>Date</th>
        <th>Description</th>
        <th>User</th>  <!-- New column -->
    </tr>
</thead>
<tbody>
    <tr th:each="expense : ${expenses}">
        <td th:text="${expense.name}"></td>
        <td class="amount">₹<span th:text="${#numbers.formatDecimal(expense.amount, 1, 2)}"></span></td>
        <td th:text="${expense.date}"></td>
        <td th:text="${expense.description}"></td>
        <td th:text="${expense.userName}"></td>  <!-- Display username -->
    </tr>
</tbody>
```

## Security Features

✅ **Automatic User Association** - Expenses automatically linked to logged-in user
✅ **Ownership Verification** - All operations verify user owns the expense
✅ **Isolation** - Users can only see/modify their own expenses
✅ **Data Protection** - Cannot access other users' data
✅ **Soft Delete** - Historical data preserved
✅ **Authentication Requirement** - All operations require authenticated user

## Usage Flow

### Adding Expense:
```
User logs in
    ↓
Navigate to /expense/add
    ↓
Submit form (name, amount, date, description)
    ↓
ExpenseService.add() gets current user from SecurityContext
    ↓
Expense.setUser(currentUser) - Auto-associate
    ↓
Save to database
    ↓
User sees their expense in view ✅
```

### Viewing Expenses:
```
User logs in
    ↓
Navigate to /expense/view
    ↓
ExpenseService.getAllExpenses() called
    ↓
Get current user from SecurityContext
    ↓
Query: SELECT * FROM expense WHERE user_id = ? AND active_flag = 1
    ↓
Convert to DTOs with user info
    ↓
Display with username column ✅
```

### Trying to Access Another User's Expense:
```
User1 tries to update Expense belonging to User2
    ↓
ExpenseService.update(user2ExpenseId) called
    ↓
Get current user = User1
    ↓
Load expense from DB
    ↓
Check: expense.user.userId == currentUser.userId?
    ↓
NO → Return false ✅ (Access Denied)
```

## Database Schema

```sql
ALTER TABLE expense ADD COLUMN user_id BIGINT NOT NULL;
ALTER TABLE expense ADD CONSTRAINT fk_expense_user FOREIGN KEY (user_id) REFERENCES user(user_id);
```

## Benefits

1. **Data Isolation** - Each user's data is completely isolated
2. **Security** - Cannot access other users' expenses
3. **Performance** - Queries filtered by user_id (indexed)
4. **Audit Trail** - Know who created each expense
5. **Multi-tenancy** - Can support multiple users
6. **Data Integrity** - No orphaned expenses
7. **Soft Delete** - Historical data retained

## Testing Scenarios

### Scenario 1: User Can Only See Their Own Expenses
- User1 creates 3 expenses
- User2 creates 2 expenses
- User1 views expenses → Sees only 3 ✅
- User2 views expenses → Sees only 2 ✅

### Scenario 2: User Cannot Modify Another User's Expense
- User1 tries to update User2's expense
- Ownership check fails
- Update rejected ✅
- Expense remains unchanged ✅

### Scenario 3: Soft Delete Doesn't Lose Data
- User1 deletes an expense
- Expense activeFlag = 0
- Data still in database ✅
- Won't show in "Active" views ✅
- Can be restored if needed ✅

## Future Enhancements

- Add edit expense functionality
- Add delete confirmation dialog
- Add expense category/tags
- Add filtering by date range
- Add expense statistics/reports
- Add bulk operations
- Add export to CSV/PDF
- Add recurring expenses
- Add expense sharing between users
