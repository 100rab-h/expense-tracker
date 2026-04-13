package com.saurabh.expense_tracker.controller;

import com.saurabh.expense_tracker.dto.ExpenseDto;
import com.saurabh.expense_tracker.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/expense")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @GetMapping("/add")
    public String addExpensePage(Model model) {
        model.addAttribute("expenseDto", new ExpenseDto());
        return "add-expense";
    }

    @PostMapping("/save")
    public String saveExpense(@Valid @ModelAttribute ExpenseDto expenseDto, RedirectAttributes redirectAttributes) {
        try {
            expenseService.add(expenseDto);
            redirectAttributes.addFlashAttribute("success", "Expense added successfully!");
            return "redirect:/expense/view";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add expense: " + e.getMessage());
            return "redirect:/expense/add";
        }
    }

    @PatchMapping("/update/{id}")
    public String updateExpense(@PathVariable Long id, @Valid @ModelAttribute ExpenseDto expenseDto, RedirectAttributes redirectAttributes) {
        try {
            expenseService.update(id, expenseDto);
            redirectAttributes.addFlashAttribute("success", "Expense updated successfully!");
            return "redirect:/expense/view";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update expense: " + e.getMessage());
            return "redirect:/expense/view";
        }
    }

    @GetMapping("/view")
    public String viewExpenses(Model model) {
        try {
            List<ExpenseDto> expenses = expenseService.getAllExpenses();
            BigDecimal totalAmount = expenses.stream()
                    .map(ExpenseDto::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            model.addAttribute("expenses", expenses);
            model.addAttribute("totalAmount", totalAmount);
        } catch (Exception e) {
            model.addAttribute("error", "Failed to load expenses: " + e.getMessage());
        }

        return "view-expenses";
    }

}
