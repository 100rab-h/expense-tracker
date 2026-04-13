# Expense Tracker - Thymeleaf UI Implementation

## Overview
A complete Thymeleaf-based web application for the Expense Tracker with user authentication and expense management.

## Pages Created

### 1. **Login Page** (`login.html`)
- URL: `/login`
- Features:
  - Username and password input fields
  - Link to register if user doesn't exist
  - Error message display for invalid credentials
  - Success message display for registration
  - Modern gradient design with responsive layout

### 2. **Registration Page** (`register.html`)
- URL: `/register`
- Features:
  - Username, email, fullname, and password input fields
  - Form validation
  - Checks if user already exists
  - Link back to login page
  - Error message display
  - Modern gradient design with responsive layout

### 3. **Dashboard Page** (`dashboard.html`)
- URL: `/dashboard` (Protected - requires login)
- Features:
  - Welcome message with user's full name
  - Two action cards:
    - **Add Expense**: Link to add new expenses
    - **View Expenses**: Link to view all expenses
  - Logout button
  - Responsive card-based layout with hover effects

### 4. **Add Expense Page** (`add-expense.html`)
- URL: `/expense/add` (Protected - requires login)
- Features:
  - Form to add new expense with fields:
    - Expense Name
    - Amount
    - Date
    - Description
  - Submit and Cancel buttons
  - Navigation back to dashboard
  - Error/Success message display

### 5. **View Expenses Page** (`view-expenses.html`)
- URL: `/expense/view` (Protected - requires login)
- Features:
  - Table displaying all expenses with:
    - Name
    - Amount (formatted with currency symbol)
    - Date
    - Description
  - Total expenses summary at the bottom
  - "Add New Expense" button
  - No data state with call-to-action
  - Navigation back to dashboard

## Controllers Updated

### LoginController
- `GET /` - Redirects to login page
- `GET /login` - Shows login form
- `POST /login` - Processes login (with session management)
- `GET /register` - Shows registration form
- `POST /register` - Creates new user
- `GET /dashboard` - Shows dashboard (protected with session check)
- `GET /logout` - Logs out user and invalidates session

### ExpenseController
- `GET /expense/add` - Shows add expense form (protected)
- `POST /expense/save` - Saves new expense (protected)
- `GET /expense/view` - Shows all expenses with total (protected)

## Session Management
- User session stored in `HttpSession` after successful login
- Session attribute name: `loggedInUser`
- Protected pages check for session before allowing access
- Logout invalidates the session

## Features
✅ User authentication without JWT
✅ User registration with validation
✅ Session-based security
✅ Expense management (Add/View)
✅ Total expense calculation
✅ Responsive design (Mobile & Desktop)
✅ Modern gradient UI with smooth transitions
✅ Error handling and user feedback
✅ Flash messages for success/error notifications

## Styling
- Modern gradient color scheme (Purple/Blue)
- Responsive grid layouts
- Smooth hover effects and transitions
- Mobile-friendly design
- Professional card-based UI

## Usage Flow
1. User visits `/` → Redirected to `/login`
2. If user doesn't exist:
   - Click "Register here" → `/register`
   - Fill registration form → Create account → Redirect to login
3. User logs in with username and password → Session created
4. Redirected to `/dashboard` → View action cards
5. Click "Add Expense" → Add new expense
6. Click "View Expenses" → See all expenses with total
7. Click "Logout" → Session invalidated → Redirect to login
