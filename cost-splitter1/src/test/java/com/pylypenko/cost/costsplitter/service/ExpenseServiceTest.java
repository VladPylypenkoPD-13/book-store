package com.pylypenko.cost.costsplitter.service;

import com.pylypenko.cost.costsplitter.db.model.Expense;
import com.pylypenko.cost.costsplitter.db.model.User;
import com.pylypenko.cost.costsplitter.db.repository.ExpenseRepository;
import com.pylypenko.cost.costsplitter.db.repository.UserRepository;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExpenseServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private ExpenseService expenseService;

    private Expense expense;
    private User user;

    @BeforeEach
    public void setUp() {
        user = new User();
        user.setId(1);
        user.setUsername("User1");
        user.setEmail("user1@example.com");

        expense = new Expense();
        expense.setId(1);
        expense.setAmount(new java.math.BigDecimal("100.00"));
        expense.setNote("Test Expense");
        expense.setPayer(user);
    }

    @Test
    public void testCreateExpense() throws MessagingException {
        when(userRepository.findById(anyInt())).thenReturn(Optional.of(user));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> {
            Expense exp = invocation.getArgument(0);
            exp.setId(1); // Simulate the ID assignment after saving
            return exp;
        });

        expenseService.createExpense(expense);

        verify(userRepository, times(1)).findById(user.getId());
        verify(expenseRepository, times(1)).save(expense);
        verify(emailService, times(1)).sendExpenseEmails(expense);

        assertEquals(user, expense.getPayer());
        assertEquals(1, expense.getId());
        assertEquals("Test Expense", expense.getNote());
        assertEquals(new java.math.BigDecimal("100.00"), expense.getAmount());
        assertEquals(LocalDateTime.now().getDayOfMonth(), expense.getCreatedAt().getDayOfMonth());
    }

    @Test
    public void testCreateExpense_UserNotFound() throws MessagingException {
        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        try {
            expenseService.createExpense(expense);
        } catch (Exception e) {
            assertEquals(java.util.NoSuchElementException.class, e.getClass());
        }

        verify(userRepository, times(1)).findById(user.getId());
        verify(expenseRepository, times(0)).save(any(Expense.class));
        verify(emailService, times(0)).sendExpenseEmails(any(Expense.class));
    }

    @Test
    public void testCreateExpense_EmailException() throws MessagingException {
        when(userRepository.findById(anyInt())).thenReturn(Optional.of(user));
        when(expenseRepository.save(any(Expense.class))).thenAnswer(invocation -> {
            Expense exp = invocation.getArgument(0);
            exp.setId(1); // Simulate the ID assignment after saving
            return exp;
        });

        doThrow(new MessagingException("Email sending failed")).when(emailService).sendExpenseEmails(any(Expense.class));

        try {
            expenseService.createExpense(expense);
        } catch (MessagingException e) {
            assertEquals("Email sending failed", e.getMessage());
        }

        verify(userRepository, times(1)).findById(user.getId());
        verify(expenseRepository, times(1)).save(expense);
        verify(emailService, times(1)).sendExpenseEmails(expense);
    }
}
