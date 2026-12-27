package {{packageName}};

import {{frameworkPackage}}.common.exception.BusinessException;
import {{packageName}}.domain.{{objectPackage}}.{{entity}};
import {{packageName}}.domain.{{objectPackage}}.application.I{{entity}}Service;
import {{packageName}}.domain.{{objectPackage}}.mapper.{{entity}}Mapper;
import {{packageName}}.domain.{{objectPackage}}.repository.{{entity}}Repository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.Assert.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RunWith(SpringRunner.class)
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@AutoConfigureMockMvc
public class LookupTest {
    @Autowired private MockMvc mvc;
    @Autowired private I{{entity}}Service service;
    @Autowired private {{entity}}Repository repository;

    @Test
    public void lookupReturnsPersistedLabel() throws Exception {
        {{entity}} item = new {{entity}}();
        item.setLabel("blue");
        {{entity}} saved = repository.saveAndFlush(item);
        assertEquals("blue", {{entity}}Mapper.INSTANCE.entityToVo(saved).getLabel());
        assertEquals(Long.valueOf(saved.getCreatedAt().toEpochMilli()),
                {{entity}}Mapper.INSTANCE.entityToVo(saved).getCreatedAt());
        mvc.perform(get("/{{route}}/findById/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.label").value("blue"));
    }

    @Test(expected = BusinessException.class)
    public void missingIdRaisesBusinessException() {
        service.findById(-1L);
    }

    @Test
    public void noCreateEndpoint() throws Exception {
        mvc.perform(post("/{{route}}/create")).andExpect(status().isNotFound());
    }
}
