package com.saurabh.expense_tracker.service;

import com.saurabh.expense_tracker.dto.ExpenseDto;

import java.util.List;

public interface ExpenseService {
    
    // Get all active expenses for current logged-in user
    List<ExpenseDto> getAllExpenses();

    // Add expense for current logged-in user
    boolean add(ExpenseDto expenseDto);

    // Update expense
    boolean update(Long expenseId, ExpenseDto expenseDto);

    // Delete expense (soft delete by setting activeFlag = 0)
//    boolean delete(Long expenseId);

    // Get expense by id for current user
    ExpenseDto getExpenseById(Long expenseId);
}
