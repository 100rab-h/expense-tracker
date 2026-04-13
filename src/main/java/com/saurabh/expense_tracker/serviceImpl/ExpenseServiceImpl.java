package com.saurabh.expense_tracker.serviceImpl;

import com.saurabh.expense_tracker.dao.ExpenseDao;
import com.saurabh.expense_tracker.dao.UserDao;
import com.saurabh.expense_tracker.dto.ExpenseDto;
import com.saurabh.expense_tracker.entity.Expense;
import com.saurabh.expense_tracker.entity.User;
import com.saurabh.expense_tracker.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseDao expenseDao;
    private final UserDao userDao;

    /**
     * Get currently authenticated user from SecurityContext
     */
    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String userName = authentication.getName();
            Optional<User> user = userDao.findByUsernameAndActiveFlag(userName, 1);
            return user.orElse(null);
        }
        return null;
    }

    @Override
    public List<ExpenseDto> getAllExpenses() {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return List.of(); // Return empty list if user not authenticated
        }

        // Fetch all active expenses for the current user
        return expenseDao.findByUserAndActiveFlag(currentUser, 1).stream()
                .map(expense -> {
                    ExpenseDto dto = new ExpenseDto();
                    dto.setId(expense.getId());
                    dto.setName(expense.getName());
                    dto.setAmount(expense.getAmount());
                    dto.setDescription(expense.getDescription());
                    dto.setDate(expense.getDate());
                    if (expense.getUser() != null) {
                        dto.setUserId(expense.getUser().getUserId());
                        dto.setUserName(expense.getUser().getUsername()); // Use getUsername() from UserDetails
                    }
                    return dto;
                }).toList();
    }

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
        expense.setUser(currentUser); // Set current user as the owner of the expense

        expenseDao.save(expense);
        return true;
    }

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

        // Verify that the expense belongs to the current user
        if (!expense.getUser().getUserId().equals(currentUser.getUserId())) {
            return false; // User is trying to update another user's expense
        }

        // Update expense details
        expense.setName(expenseDto.getName());
        expense.setAmount(expenseDto.getAmount());
        expense.setDescription(expenseDto.getDescription());
        expense.setDate(expenseDto.getDate());

        expenseDao.save(expense);
        return true;
    }

    /*@Override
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

        // Verify that the expense belongs to the current user
        if (!expense.getUser().getUserId().equals(currentUser.getUserId())) {
            return false; // User is trying to delete another user's expense
        }

        // Soft delete by setting activeFlag to 0
        expense.setActiveFlag(0);
        expenseDao.save(expense);
        return true;
    }*/

    @Override
    public ExpenseDto getExpenseById(Long expenseId) {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            return null;
        }

        Optional<Expense> expenseOpt = expenseDao.findById(expenseId);
        if (expenseOpt.isEmpty()) {
            return null;
        }

        Expense expense = expenseOpt.get();

        // Verify that the expense belongs to the current user
        if (!expense.getUser().getUserId().equals(currentUser.getUserId())) {
            return null; // User is trying to access another user's expense
        }

        ExpenseDto dto = new ExpenseDto();
        dto.setId(expense.getId());
        dto.setName(expense.getName());
        dto.setAmount(expense.getAmount());
        dto.setDescription(expense.getDescription());
        dto.setDate(expense.getDate());
        if (expense.getUser() != null) {
            dto.setUserId(expense.getUser().getUserId());
            dto.setUserName(expense.getUser().getUsername()); // Use getUsername() from UserDetails
        }
        return dto;
    }
}
