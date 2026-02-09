package com.pylypenko.cost.costsplitter.contoller;

import com.pylypenko.cost.costsplitter.db.model.Expense;
import com.pylypenko.cost.costsplitter.db.repository.ExpenseRepository;
import com.pylypenko.cost.costsplitter.service.ExpenseService;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("expenses")
public class ExpenseRestController {

    private final ExpenseService expenseService;
    private final ExpenseRepository expenseRepository;


    @Autowired
    public ExpenseRestController(ExpenseService expenseService, ExpenseRepository expenseRepository) {
        this.expenseService = expenseService;
        this.expenseRepository = expenseRepository;
    }

    @PostMapping
    public void createExpense(@RequestBody Expense expense) throws MessagingException {
        expenseService.createExpense(expense);
    }

    @GetMapping
    public List<Expense> getExpenseByGroup(@RequestParam(name = "groupId") Integer groupId) {
        return expenseRepository.findByGroupId(groupId);
    }

    @GetMapping("/{id}")
    public Expense getExpenseById(@PathVariable Integer id) {
        return expenseRepository.findById(id).orElseThrow();
    }

    @DeleteMapping("/{id}")
    public void deleteExpense(@PathVariable Integer id) {
        expenseRepository.deleteById(id);
    }

    @PutMapping("/{id}")
    public void updateExpense(@PathVariable Integer id,
                                      @RequestBody Expense expense) {
        Expense found = expenseRepository.findById(id).get();
        found.setAmount(expense.getAmount());
        found.setNote(expense.getNote());
        expenseRepository.save(found);
    }
}
