package com.pylypenko.cost.costsplitter.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pylypenko.cost.costsplitter.db.model.Group;
import com.pylypenko.cost.costsplitter.db.repository.GroupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class GroupRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GroupRepository groupRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Group group;

    @BeforeEach
    public void setup() {
        groupRepository.deleteAll();
        group = new Group();
        group.setName("Test Group");
        group.setCurrency("USD");
        group.setUsers(Collections.emptyList());
        group.setExpenses(Collections.emptyList());
        groupRepository.save(group);
    }

    @Test
    public void testCreateGroup() throws Exception {
        Group newGroup = new Group();
        newGroup.setName("New Group");
        newGroup.setCurrency("EUR");

        mockMvc.perform(post("/groups")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newGroup)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[1].name", is("New Group")));
    }

    @Test
    public void testGetAllGroups() throws Exception {
        mockMvc.perform(get("/groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("Test Group")));
    }

    @Test
    public void testGetGroupById() throws Exception {
        mockMvc.perform(get("/groups/{id}", group.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Test Group")));
    }

    @Test
    public void testUpdateGroup() throws Exception {
        group.setName("Updated Group");

        mockMvc.perform(put("/groups/{id}", group.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(group)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/groups/{id}", group.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Group")));
    }

    @Test
    public void testDeleteGroup() throws Exception {
        mockMvc.perform(delete("/groups/{id}", group.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
