package com.pylypenko.cost.costsplitter.db.repository;

import com.pylypenko.cost.costsplitter.db.model.User;
import org.springframework.data.repository.CrudRepository;

public interface UserRepository extends CrudRepository<User, Integer> {
}
