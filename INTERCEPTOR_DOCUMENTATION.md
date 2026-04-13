# Session Management Interceptor Implementation

## Overview
A centralized session management solution using Spring's `HandlerInterceptor` to handle authentication checks across the entire application without repeating code in every controller method.

## Files Created

### 1. **AuthenticationInterceptor.java**
- **Location**: `com.saurabh.expense_tracker.interceptor`
- **Purpose**: Intercepts all HTTP requests and checks authentication status
- **Features**:
  - Automatically redirects unauthenticated users to login page
  - Defines protected and public paths
  - Checks Spring Security's `SecurityContextHolder` for authentication
  - Prevents code duplication across controllers

### 2. **WebConfig.java**
- **Location**: `com.saurabh.expense_tracker.config`
- **Purpose**: Registers the interceptor with Spring's request handling pipeline
- **Configuration**: Adds `AuthenticationInterceptor` to the interceptor registry

## How It Works

### Request Flow:
```
HTTP Request
    ↓
AuthenticationInterceptor.preHandle()
    ↓
Is path protected?
    ├─ NO → Allow request to proceed
    └─ YES → Check if user authenticated
            ├─ YES → Allow request to proceed
            └─ NO → Redirect to /login
```

### Protected vs Public Paths:

**Public Paths (No Authentication Required):**
- `/` - Home page
- `/login` - Login page
- `/register` - Registration page
- `/css/**` - CSS files
- `/js/**` - JavaScript files
- `/images/**` - Image files

**Protected Paths (Authentication Required):**
- All other paths (e.g., `/dashboard`, `/expense/**`)

## Benefits

✅ **Centralized Authentication** - No repeated checks in every controller
✅ **Clean Code** - Controllers focus on business logic only
✅ **Consistent Security** - Same rules applied to all protected routes
✅ **Easy Maintenance** - Change security rules in one place
✅ **Performance** - Single authentication check per request
✅ **Flexibility** - Easy to add/remove protected paths

## Code Comparison

### Before (With Repetition):
```java
@GetMapping("/add")
public String addExpensePage(Model model) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()) {
        return "redirect:/login";
    }
    model.addAttribute("expenseDto", new ExpenseDto());
    return "add-expense";
}

@GetMapping("/view")
public String viewExpenses(Model model) {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated()) {
        return "redirect:/login";
    }
    // ... rest of code
}
```

### After (With Interceptor):
```java
@GetMapping("/add")
public String addExpensePage(Model model) {
    // Authentication is handled by AuthenticationInterceptor
    model.addAttribute("expenseDto", new ExpenseDto());
    return "add-expense";
}

@GetMapping("/view")
public String viewExpenses(Model model) {
    // Authentication is handled by AuthenticationInterceptor
    // ... rest of code
}
```

## Updated Controllers

### ExpenseController
- Removed all authentication checks
- Clean, focused on business logic only
- Comments indicate interceptor handles security

### LoginController
- Simplified dashboard method
- Removed redundant authentication validation
- Trusts interceptor for protected path security

## Configuration Details

### AuthenticationInterceptor
```java
@Override
public boolean preHandle(HttpServletRequest request, 
                        HttpServletResponse response, 
                        Object handler) throws Exception
```
- Returns `true` to continue processing
- Returns `false` to stop processing (redirects to login)

### WebConfig
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authenticationInterceptor);
    }
}
```
- Registers interceptor to handle all requests
- Executes before each request reaches controller

## Authentication Check Flow

1. **User authenticated in SecurityContext** → `authentication.isAuthenticated() == true`
2. **Principal is not "anonymousUser"** → User is valid
3. **All checks pass** → Request proceeds to controller
4. **Any check fails** → Redirect to `/login` page

## Future Enhancements

- Add role-based access control (RBAC)
- Implement path-based permission checking
- Add custom exception handling
- Implement request logging
- Add request/response intercepting
- Create permission annotations for methods

## Usage Example

To add a new protected path, the interceptor automatically handles it:

```java
@GetMapping("/reports")
public String viewReports(Model model) {
    // No authentication check needed - interceptor handles it
    model.addAttribute("data", getData());
    return "reports";
}
```

The interceptor will automatically:
1. Check if user is authenticated
2. Redirect to login if not
3. Allow access if authenticated

## Security Features

✅ Session validation on every request
✅ Automatic logout redirect
✅ AnonymousUser detection
✅ Protection against unauthorized access
✅ Centralized security policy
✅ No hardcoded credentials in controllers
