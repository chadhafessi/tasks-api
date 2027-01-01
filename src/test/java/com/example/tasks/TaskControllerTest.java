package com.example.tasks;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {
    @Autowired MockMvc mvc;

    @Test
    void createsTask() throws Exception {
        mvc.perform(post("/tasks").contentType("application/json")
           .content("{\"title\":\"demo\"}")).andExpect(status().isCreated());
    }

    @Test
    void rejectsEmptyTitle() throws Exception {
        mvc.perform(post("/tasks").contentType("application/json")
           .content("{\"title\":\"\"}")).andExpect(status().isBadRequest());
    }

    @Test
    void returns404WhenDeletingUnknownTask() throws Exception {
        mvc.perform(delete("/tasks/999999")).andExpect(status().isNotFound());
    }
}