package com.zdph.trial;

import com.zdph.trial.domain.trialpart.TrialPart;
import com.zdph.trial.domain.trialpart.repository.TrialPartRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureMockMvc
public class OperationsTest {
    @Autowired private MockMvc mvc;
    @Autowired private TrialPartRepository repository;

    @Test
    public void sixOperations() throws Exception {
        mvc.perform(post("/trialPart/create").contentType("application/json")
                .content("{\"label\":\"one\"}")).andExpect(status().isOk());
        TrialPart item = repository.findAll().get(0);
        Long id = item.getId();
        assertEquals("one", item.getLabel());
        assertFalse(item.getEnabled());
        mvc.perform(post("/trialPart/valid/{id}", id)).andExpect(status().isOk());
        assertTrue(repository.findById(id).get().getEnabled());
        mvc.perform(post("/trialPart/update").contentType("application/json")
                .content("{\"id\":" + id + ",\"label\":\"two\"}")).andExpect(status().isOk());
        assertTrue(repository.findById(id).get().getEnabled());
        mvc.perform(get("/trialPart/findById/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.result.label").value("two"));
        mvc.perform(post("/trialPart/findByPage").contentType("application/json")
                .content("{\"page\":1,\"bean\":{\"label\":\"one\"}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.result.totalElements").value(0));
        mvc.perform(post("/trialPart/findByPage").contentType("application/json")
                .content("{\"page\":1,\"bean\":{\"label\":\"two\"}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.result.totalElements").value(1));
        mvc.perform(post("/trialPart/invalid/{id}", id)).andExpect(status().isOk());
        assertFalse(repository.findById(id).get().getEnabled());
    }
}
