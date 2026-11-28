package io.github.shenshiweinixiong.officebench;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class CasesControllerTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void publishesExactlyTenMatchedCases() throws Exception {
        JsonNode cases = mapper.readTree(mvc.perform(get("/api/cases")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        JsonNode results = mapper.readTree(mvc.perform(get("/api/results")).andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        assertThat(cases.size()).isEqualTo(10);
        assertThat(results.size()).isEqualTo(10);
        for (int i = 0; i < 10; i++) {
            assertThat(cases.get(i).path("id").asText()).isEqualTo(results.get(i).path("id").asText());
            mvc.perform(get("/api/cases/{number}", i + 1)).andExpect(status().isOk())
                .andExpect(jsonPath("$.result.status").value("passed"));
        }
        mvc.perform(get("/api/cases/11")).andExpect(status().isNotFound());
    }

    @Test
    void inspectRejectsAlteredStructure() throws Exception {
        mvc.perform(post("/api/cases/1/inspect").contentType(MediaType.APPLICATION_JSON)
            .content("{\"graph\":{\"nodes\":[],\"edges\":[]}}"))
            .andExpect(status().isBadRequest());
    }
}
