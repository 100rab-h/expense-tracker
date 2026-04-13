package com.saurabh.expense_tracker.util;

import com.saurabh.expense_tracker.dto.ExpenseDto;

import java.math.BigDecimal;
import java.sql.Date;

public class ExpenseDtoBuilder {
    private String name;
    private String description;
    private BigDecimal amount;
    private Date date;

    public ExpenseDtoBuilder name(String name) {
        this.name = name;
        return this;
    }

    public ExpenseDtoBuilder description(String description) {
        this.description = description;
        return this;
    }

    public ExpenseDtoBuilder amount(BigDecimal amount) {
        this.amount = amount;
        return this;
    }

    public ExpenseDtoBuilder date(Date date) {
        this.date = date;
        return this;
    }

    public ExpenseDto build() {
        ExpenseDto expenseDto = new ExpenseDto();
        expenseDto.setName(name);
        expenseDto.setDescription(description);
        expenseDto.setAmount(amount);
        expenseDto.setDate(date);
        return expenseDto;
    }
}
