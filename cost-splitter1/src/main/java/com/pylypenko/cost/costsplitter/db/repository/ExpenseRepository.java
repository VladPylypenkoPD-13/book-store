package com.pylypenko.cost.costsplitter.db.repository;

import com.pylypenko.cost.costsplitter.db.model.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpenseRepository extends CrudRepository<Expense, Integer> , JpaRepository<Expense, Integer> {

    public List<Expense> findByGroupId(Integer groupId);
}
