package com.pylypenko.cost.costsplitter.controller;

import static org.hamcrest.Matchers.is;
import com.pylypenko.cost.costsplitter.db.model.Group;
import com.pylypenko.cost.costsplitter.db.model.User;
import com.pylypenko.cost.costsplitter.db.repository.GroupRepository;
import com.pylypenko.cost.costsplitter.db.repository.UserRepository;
import com.pylypenko.cost.costsplitter.service.BalanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class BalanceRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BalanceService balanceService;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    private Group group;

    @BeforeEach
    public void setup() {
        groupRepository.deleteAll();
        userRepository.deleteAll();

        User user = new User();
        user.setUsername("Test User");
        user.setEmail("test@example.com");

        group = new Group();
        group.setName("Test Group");
        group.setCurrency("USD");
        group.setUsers(Collections.singletonList(user));
        groupRepository.save(group);
    }

    @Test
    public void testGetBalanceByGroup() throws Exception {
        mockMvc.perform(get("/balances")
                        .param("groupId", String.valueOf(group.getId()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currency", is("USD")));
    }
}
