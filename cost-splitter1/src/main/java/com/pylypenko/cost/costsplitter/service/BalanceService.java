package com.pylypenko.cost.costsplitter.service;

import com.pylypenko.cost.costsplitter.contoller.model.Balance;
import com.pylypenko.cost.costsplitter.db.model.Expense;
import com.pylypenko.cost.costsplitter.db.model.Group;
import com.pylypenko.cost.costsplitter.db.model.User;
import com.pylypenko.cost.costsplitter.db.repository.ExpenseRepository;
import com.pylypenko.cost.costsplitter.db.repository.GroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BalanceService {

    private final ExpenseRepository repository;
    private final GroupRepository groupRepository;

    @Autowired
    public BalanceService(ExpenseRepository repository, GroupRepository groupRepository) {
        this.repository = repository;
        this.groupRepository = groupRepository;
    }

    public Balance calculateBalanceForGroup(Integer groupId) {

        List<Expense> expenses = repository.findByGroupId(groupId);

        Group group = groupRepository.findById(groupId).get();

        Balance balance = calculateBalance(expenses, group);

        return balance;
    }

    private Balance calculateBalance(List<Expense> expenses, Group group) {
        Balance balance = new Balance();

        String currency = group.getCurrency();
        balance.setCurrency(currency);

        balance.setTotalAmount(expenses.stream().map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add));

        List<User> users = group.getUsers();

        int partsCount = users.size();

        Map<String, Map<String, BigDecimal>> balanceSheet = new HashMap<>();

        for (Expense expense : expenses) {

            BigDecimal totalAmount = expense.getAmount();
            BigDecimal divideAmount = totalAmount.divide(new BigDecimal(partsCount), RoundingMode.FLOOR);

            String payer = expense.getPayer().getUsername();

            Map<String, BigDecimal> payerBalances = balanceSheet.computeIfAbsent(payer, k -> new HashMap<>());

            Map<String, BigDecimal> splitParts = new HashMap<>();

            for (User user : users) {
                splitParts.put(user.getUsername(), divideAmount);
            }
            splitParts.entrySet().iterator().next().setValue(divideAmount.add(totalAmount.subtract(divideAmount.multiply(new BigDecimal(partsCount))))); //compensation for cases like 100 / 3


            for (Map.Entry<String, BigDecimal> splitPart : splitParts.entrySet()) {
                String paidTo = splitPart.getKey();


                if (!payerBalances.containsKey(paidTo)) {
                    payerBalances.put(paidTo, BigDecimal.ZERO);
                }

                payerBalances.put(paidTo, payerBalances.get(paidTo).add(splitPart.getValue()));

                Map<String, BigDecimal> paidToBalances = balanceSheet.computeIfAbsent(paidTo, k -> new HashMap<>());

                if (!paidToBalances.containsKey(payer)) {
                    paidToBalances.put(payer, BigDecimal.ZERO);
                }
                paidToBalances.put(payer, paidToBalances.get(payer).subtract(splitPart.getValue()));

            }
        }

        balanceSheet.forEach((key, value) -> value.values().removeIf(v -> v.compareTo(BigDecimal.ZERO) == 0));

        balance.setBalanceSheet(balanceSheet);

        return balance;
    }
}
