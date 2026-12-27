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
    public void onlyLookup() throws Exception {
        TrialPart item = new TrialPart();
        item.setLabel("blue");
        repository.saveAndFlush(item);
        mvc.perform(get("/trialPart/findById/{id}", item.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.result.label").value("blue"));
        for (String path : new String[]{"findByPage", "create", "update", "valid/1", "invalid/1"}) {
            mvc.perform(post("/trialPart/" + path)).andExpect(status().isNotFound());
        }
    }
}
