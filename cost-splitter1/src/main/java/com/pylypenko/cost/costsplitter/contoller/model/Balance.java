package com.pylypenko.cost.costsplitter.contoller.model;

import java.math.BigDecimal;
import java.util.*;

public class Balance {
    private BigDecimal totalAmount;
    private String currency;
    private Map<String, Map<String, BigDecimal>> balanceSheet;

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setBalanceSheet(Map<String, Map<String, BigDecimal>> balanceSheet) {
        this.balanceSheet = balanceSheet;
    }

    public Map<String, Map<String, BigDecimal>> getBalanceSheet() {
        return balanceSheet;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Balance balance = (Balance) o;

        if (!Objects.equals(totalAmount, balance.totalAmount)) return false;
        if (!Objects.equals(currency, balance.currency)) return false;
        return Objects.equals(balanceSheet, balance.balanceSheet);
    }

    @Override
    public int hashCode() {
        int result = totalAmount != null ? totalAmount.hashCode() : 0;
        result = 31 * result + (currency != null ? currency.hashCode() : 0);
        result = 31 * result + (balanceSheet != null ? balanceSheet.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Balance{" +
                "totalAmount=" + totalAmount +
                ", currency='" + currency + '\'' +
                ", balanceSheet=" + balanceSheet +
                '}';
    }
}
