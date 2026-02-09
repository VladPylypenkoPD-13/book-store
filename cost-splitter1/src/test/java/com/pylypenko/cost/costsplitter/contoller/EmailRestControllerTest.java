package com.pylypenko.cost.costsplitter.controller;

import com.pylypenko.cost.costsplitter.db.model.Group;
import com.pylypenko.cost.costsplitter.db.model.User;
import com.pylypenko.cost.costsplitter.db.repository.GroupRepository;
import com.pylypenko.cost.costsplitter.db.repository.UserRepository;
import com.pylypenko.cost.costsplitter.service.EmailService;
import jakarta.mail.MessagingException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class EmailRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @SpyBean
    private EmailService emailService;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private UserRepository userRepository;

    private Group group;

    @BeforeEach
    public void setup() throws MessagingException {
        groupRepository.deleteAll();
        userRepository.deleteAll();

        User user = new User();
        user.setUsername("Test User");
        user.setEmail("zhuuuk.marina@gmail.com");

        group = new Group();
        group.setName("Test Group");
        group.setCurrency("USD");
        group.setUsers(Collections.singletonList(user));
        groupRepository.save(group);

        doNothing().when(emailService).send(any());
    }

    @Test
    public void testSendEmail() throws Exception {
        mockMvc.perform(post("/email")
                        .param("groupId", String.valueOf(group.getId()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
