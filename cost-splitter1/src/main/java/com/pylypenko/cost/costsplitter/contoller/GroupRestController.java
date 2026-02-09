package com.pylypenko.cost.costsplitter.contoller;

import com.pylypenko.cost.costsplitter.db.model.Group;
import com.pylypenko.cost.costsplitter.db.model.User;
import com.pylypenko.cost.costsplitter.db.repository.GroupRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("groups")
public class GroupRestController {

    private final GroupRepository groupRepository;
    @Autowired
    public GroupRestController(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    @PostMapping
    public void createGroup(@RequestBody Group group) {
        group.setCreatedAt(LocalDateTime.now());
        groupRepository.save(group);
    }

    @GetMapping
    public List<Group> getAllGroups() {
        return (List<Group>) groupRepository.findAll();
    }

    @GetMapping("/{id}")
    public Group getGroupById(@PathVariable Integer id) {
        Group group = groupRepository.findById(id).get();

        return group;
    }


    @PutMapping("/{id}")
    public void updateGroup(@PathVariable Integer id, @RequestBody Group group) {

        Group foundGroup = groupRepository.findById(id).get();
        foundGroup.setName(group.getName());
        foundGroup.setCurrency(group.getCurrency());
        foundGroup.setCompleted(group.getCompleted());

        List<User> oldUsers = foundGroup.getUsers();
        List<User> newUsers = group.getUsers();
        List<Integer> savedUsersIds = newUsers.stream().map(User::getId).filter(Objects::nonNull).toList();
        List<User> deletedUsers = oldUsers.stream().filter(u -> !savedUsersIds.contains(u.getId())).toList();

        List<Integer> usersWithExpenses = group.getExpenses().stream().map(expense -> expense.getPayer().getId()).toList();

        List<User> deletedUsersWithExpenses = deletedUsers.stream().filter(u -> usersWithExpenses.contains(u.getId())).toList();

        List<User> mergedUsers = new ArrayList<>();
        mergedUsers.addAll(newUsers);
        mergedUsers.addAll(deletedUsersWithExpenses);

        foundGroup.setUsers(mergedUsers);

        /*
        Initial group:Group{id=10, name='tango', completed=false, currency='UAH', createdAt=2024-05-21T17:50:09.908934, users=[User{id=7, username='Marina', email='zhuk@gmail.com', groupId=10}, User{id=null, username='new user', email='marynka.zhuk@gmail.com', groupId=null}], expenses=[]}

         */

        System.out.println("Initial group:" + group);

        Group save = groupRepository.save(foundGroup);

        System.out.println("Saved group:" + save);
    }

    @DeleteMapping("/{id}")
    public void deleteGroup(@PathVariable Integer id) {
        groupRepository.deleteById(id);
    }
}
