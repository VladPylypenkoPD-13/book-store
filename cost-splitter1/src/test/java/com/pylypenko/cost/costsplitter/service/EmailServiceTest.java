package com.pylypenko.cost.costsplitter.service;

import com.pylypenko.cost.costsplitter.contoller.model.Balance;
import com.pylypenko.cost.costsplitter.db.model.Expense;
import com.pylypenko.cost.costsplitter.db.model.Group;
import com.pylypenko.cost.costsplitter.db.model.User;
import com.pylypenko.cost.costsplitter.db.repository.GroupRepository;
import com.pylypenko.cost.costsplitter.db.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmailServiceTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private BalanceService balanceService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EmailService emailService;

    private Group group;
    private User user;
    private Expense expense;
    private Balance balance;

    @BeforeEach
    public void setUp() {
        group = new Group();
        group.setId(1);
        group.setName("Test Group");
        group.setCurrency("USD");
        group.setUsers(new ArrayList<>());

        user = new User();
        user.setId(1);
        user.setUsername("Test User");
        user.setEmail("testuser@example.com");

        expense = new Expense();
        expense.setPayer(user);
        expense.setGroupId(group.getId());
        expense.setNote("Test Expense");
        expense.setAmount(new BigDecimal("100.00"));

        balance = new Balance();
        balance.setTotalAmount(new BigDecimal("100.00"));
        balance.setCurrency("USD");
        balance.setBalanceSheet(new HashMap<>());
    }

    @Test
    public void testCreateBody() {
        when(balanceService.calculateBalanceForGroup(group.getId())).thenReturn(balance);

        String body = emailService.createBody(group);
        String expectedBody = "Баланс у групі " + group.getName() + ".<br/>" + emailService.toStringUkr(balance);

        assertEquals(expectedBody, body);
    }

    @Test
    public void testToStringUkr() {
        balance.getBalanceSheet().put("User1", Map.of("User2", new BigDecimal("50.00")));
        String balanceString = emailService.toStringUkr(balance);
        String expectedString = "Загальна сума витрат: " + balance.getTotalAmount() + " " + balance.getCurrency() +
                ".<br/>Борги: <br/>" + emailService.printBalancesSheet(balance.getBalanceSheet());

        assertEquals(expectedString, balanceString);
    }

    @Test
    public void testShowBalances() {
        balance.getBalanceSheet().put("User1", Map.of("User2", new BigDecimal("50.00")));
        String balanceSheetString = emailService.printBalancesSheet(balance.getBalanceSheet());
        String expectedString = "User2 заборгував користувачу User1: 50.00<br/>";

        assertEquals(expectedString, balanceSheetString);
    }
}
