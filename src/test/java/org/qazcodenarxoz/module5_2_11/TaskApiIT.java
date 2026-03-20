package org.qazcodenarxoz.module5_2_11;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Duration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.security.oauth2.resourceserver.jwt.public-key-location=classpath:keys/test-public.pem",
        "spring.datasource.url=jdbc:h2:mem:todo;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
class TaskApiIT {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void create_withoutToken_returns401() throws Exception {
        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"t1","description":"d1"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void get_withoutToken_returns401() throws Exception {
        mvc.perform(get("/api/tasks/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void patchStatus_userRole_returns403() throws Exception {
        String userToken = TestJwtFactory.token("Nurtas", 1L, "USER", Duration.ofHours(1));

        // create a task first
        String createJson = mvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"t1","description":"d1"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdBy").value("Nurtas"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        // naive id extraction to keep the test lightweight
        JsonNode created = objectMapper.readTree(createJson);
        long id = created.get("id").asLong();

        mvc.perform(patch("/api/tasks/" + id + "/status")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"DONE"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void patchStatus_manager_updatesUpdatedByAndUpdatedAt() throws Exception {
        String userToken = TestJwtFactory.token("Nazerke", 2L, "USER", Duration.ofHours(1));
        String managerToken = TestJwtFactory.token("Aidos", 3L, "MANAGER", Duration.ofHours(1));

        String createJson = mvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"t2","description":"d2"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.createdBy").value("Nazerke"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode created = objectMapper.readTree(createJson);
        long id = created.get("id").asLong();

        mvc.perform(patch("/api/tasks/" + id + "/status")
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status":"IN_PROGRESS"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.updatedBy").value("Aidos"))
                .andExpect(jsonPath("$.updatedAt").isNotEmpty());
    }

    @Test
    void get_missingTask_returns404() throws Exception {
        String token = TestJwtFactory.token("Nurtas", 1L, "USER", Duration.ofHours(1));

        mvc.perform(get("/api/tasks/999999")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}
