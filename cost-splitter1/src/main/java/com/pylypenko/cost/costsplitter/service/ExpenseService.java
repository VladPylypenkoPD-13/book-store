package com.pylypenko.cost.costsplitter.service;

import com.pylypenko.cost.costsplitter.db.model.Expense;
import com.pylypenko.cost.costsplitter.db.model.User;
import com.pylypenko.cost.costsplitter.db.repository.ExpenseRepository;
import com.pylypenko.cost.costsplitter.db.repository.UserRepository;
import jakarta.mail.MessagingException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ExpenseService {
    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    private final EmailService emailService;

    public ExpenseService(ExpenseRepository expenseRepository, UserRepository userRepository, EmailService emailService) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    public void createExpense(Expense expense) throws MessagingException {
        Integer userId = expense.getPayer().getId();
        User user = userRepository.findById(userId).get();
        expense.setPayer(user);
        expense.setCreatedAt(LocalDateTime.now());
        expenseRepository.save(expense);

        emailService.sendExpenseEmails(expense);
    }
}
