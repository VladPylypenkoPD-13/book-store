package com.pylypenko.cost.costsplitter.contoller;

import com.pylypenko.cost.costsplitter.contoller.model.Balance;
import com.pylypenko.cost.costsplitter.service.BalanceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("balances")
public class BalanceRestController {

    private final BalanceService balanceService;

    public BalanceRestController(BalanceService balanceService) {
        this.balanceService = balanceService;
    }

    @GetMapping
    public Balance getBalanceByGroup(@RequestParam Integer groupId) {

        Balance balance = balanceService.calculateBalanceForGroup(groupId);

        return balance;
    }
}
