package com.pylypenko.cost.costsplitter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pylypenko.cost.costsplitter.db.model.Expense;
import com.pylypenko.cost.costsplitter.db.model.Group;
import com.pylypenko.cost.costsplitter.db.model.User;
import com.pylypenko.cost.costsplitter.db.repository.ExpenseRepository;
import com.pylypenko.cost.costsplitter.db.repository.GroupRepository;
import com.pylypenko.cost.costsplitter.db.repository.UserRepository;
import com.pylypenko.cost.costsplitter.service.EmailService;
import com.pylypenko.cost.costsplitter.service.ExpenseService;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ExpenseRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @SpyBean
    private EmailService emailService;

    private Group group;
    private User user;
    private Expense expense;

    @BeforeEach
    public void setup() throws MessagingException {
        expenseRepository.deleteAll();
        groupRepository.deleteAll();
        userRepository.deleteAll();

        user = new User();
        user.setUsername("Test User");
        user.setEmail("test@example.com");

        group = new Group();
        group.setName("Test Group");
        group.setCurrency("USD");
        group.setUsers(Collections.singletonList(user));
        groupRepository.save(group);

        expense = new Expense();
        expense.setAmount(new BigDecimal("100.00"));
        expense.setNote("Test Expense");
        expense.setPayer(user);
        expense.setGroupId(group.getId());
        expense.setCreatedAt(LocalDateTime.now());
        expenseRepository.save(expense);

        doNothing().when(emailService).send(any());
    }

    @Test
    public void testCreateExpense() throws Exception {
        Expense newExpense = new Expense();
        newExpense.setAmount(new BigDecimal("50.00"));
        newExpense.setNote("New Expense");
        newExpense.setPayer(user);
        newExpense.setGroupId(group.getId());

        mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newExpense)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/expenses?groupId=" + group.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[1].note", is("New Expense")));
    }

    @Test
    public void testGetExpenseByGroup() throws Exception {
        mockMvc.perform(get("/expenses?groupId=" + group.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].note", is("Test Expense")));
    }

    @Test
    public void testGetExpenseById() throws Exception {
        mockMvc.perform(get("/expenses/{id}", expense.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note", is("Test Expense")));
    }

    @Test
    public void testUpdateExpense() throws Exception {
        expense.setAmount(new BigDecimal("150.00"));
        expense.setNote("Updated Expense");

        mockMvc.perform(put("/expenses/{id}", expense.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(expense)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/expenses/{id}", expense.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note", is("Updated Expense")));
    }

    @Test
    public void testDeleteExpense() throws Exception {
        mockMvc.perform(delete("/expenses/{id}", expense.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/expenses?groupId=" + group.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
