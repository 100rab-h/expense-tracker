package com.saurabh.expense_tracker.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Date;

@Data
public class ExpenseDto {

    private Long id;

    @NotNull
    @Size(min = 1, max = 100)
    private String name;

    @NotNull
    @Size(min = 1, max = 200)
    private String description;

    @NotNull
    private BigDecimal amount;

    @NotNull
    private Date date;

    private Long userId;

    private String userName;
}
