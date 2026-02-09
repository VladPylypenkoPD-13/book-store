package com.pylypenko.cost.costsplitter.service;

import com.pylypenko.cost.costsplitter.contoller.model.Balance;
import com.pylypenko.cost.costsplitter.db.model.Expense;
import com.pylypenko.cost.costsplitter.db.model.Group;
import com.pylypenko.cost.costsplitter.db.model.User;
import com.pylypenko.cost.costsplitter.db.repository.ExpenseRepository;
import com.pylypenko.cost.costsplitter.db.repository.GroupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BalanceServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private GroupRepository groupRepository;

    @InjectMocks
    private BalanceService balanceService;

    private Group group;
    private User user1;
    private User user2;
    private User user3;
    private Expense expense1;
    private Expense expense2;

    @BeforeEach
    public void setUp() {
        group = new Group();
        group.setId(1);
        group.setName("Test Group");
        group.setCurrency("USD");

        user1 = new User();
        user1.setId(1);
        user1.setUsername("User1");
        user1.setEmail("user1@example.com");

        user2 = new User();
        user2.setId(2);
        user2.setUsername("User2");
        user2.setEmail("user2@example.com");

        user3 = new User();
        user3.setId(3);
        user3.setUsername("User3");
        user3.setEmail("user3@example.com");

        group.setUsers(Arrays.asList(user1, user2, user3));

        expense1 = new Expense();
        expense1.setAmount(new BigDecimal("102.00"));
        expense1.setGroupId(group.getId());
        expense1.setPayer(user1);

        expense2 = new Expense();
        expense2.setAmount(new BigDecimal("201.00"));
        expense2.setGroupId(group.getId());
        expense2.setPayer(user2);
    }

    @Test
    public void testCalculateBalanceForGroup() {
        List<Expense> expenses = Arrays.asList(expense1, expense2);
        when(expenseRepository.findByGroupId(any())).thenReturn(expenses);
        when(groupRepository.findById(any())).thenReturn(Optional.of(group));

        Balance balance = balanceService.calculateBalanceForGroup(group.getId());

        verify(expenseRepository, times(1)).findByGroupId(group.getId());
        verify(groupRepository, times(1)).findById(group.getId());

        assertEquals("USD", balance.getCurrency());
        assertEquals(new BigDecimal("303.00"), balance.getTotalAmount());

        Map<String, Map<String, BigDecimal>> balanceSheet = balance.getBalanceSheet();
        assertEquals(3, balanceSheet.size());

        // Check the balances for user1
        assertEquals(2, balanceSheet.get("User1").size());
        assertEquals(new BigDecimal("-33.00"), balanceSheet.get("User1").get("User2").setScale(2));
        assertEquals(new BigDecimal("34.00"), balanceSheet.get("User1").get("User3").setScale(2));

        // Check the balances for user2
        assertEquals(2, balanceSheet.get("User2").size());
        assertEquals(new BigDecimal("33.00"), balanceSheet.get("User2").get("User1").setScale(2));
        assertEquals(new BigDecimal("67.00"), balanceSheet.get("User2").get("User3").setScale(2));

        // Check the balances for user3
        assertEquals(2, balanceSheet.get("User3").size());
        assertEquals(new BigDecimal("-34.00"), balanceSheet.get("User3").get("User1").setScale(2));
        assertEquals(new BigDecimal("-67.00"), balanceSheet.get("User3").get("User2").setScale(2));
    }
}
