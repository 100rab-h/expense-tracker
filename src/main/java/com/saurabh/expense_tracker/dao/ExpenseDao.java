package com.saurabh.expense_tracker.dao;

import com.saurabh.expense_tracker.entity.Expense;
import com.saurabh.expense_tracker.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseDao extends JpaRepository<Expense, Long> {

//    List<Expense> findByActiveFlag(Integer activeFlag);

    List<Expense> findByUserAndActiveFlag(User user, Integer activeFlag);

//    List<Expense> findByUser(User user);

}
