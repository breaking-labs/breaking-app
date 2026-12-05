package labs.breaking.app.chat;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

class ChatControllerTest {

    private static final String BODY = "{\"customerId\": \"c-1001\", \"message\": \"Where is my order?\"}";

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    class WithJsonPrompt {

        @Autowired
        MockMvc mvc;

        @Test
        void answersWithSimulatedModel() throws Exception {
            mvc.perform(post("/api/chat").contentType(MediaType.APPLICATION_JSON).content(BODY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.promptVersion").value("v1"))
                    .andExpect(jsonPath("$.answer").isNotEmpty());
        }

        @Test
        void rejectsInvalidRequest() throws Exception {
            mvc.perform(post("/api/chat").contentType(MediaType.APPLICATION_JSON).content("{\"message\": \"\"}"))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void rejectsMalformedJson() throws Exception {
            mvc.perform(post("/api/chat").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @SpringBootTest(properties = "app.llm.prompt-version=v2")
    @AutoConfigureMockMvc
    class WithPromptThatDropsJsonContract {

        @Autowired
        MockMvc mvc;

        @Test
        void failsWithBadGateway() throws Exception {
            mvc.perform(post("/api/chat").contentType(MediaType.APPLICATION_JSON).content(BODY))
                    .andExpect(status().isBadGateway())
                    .andExpect(jsonPath("$.title").value("invalid-model-output"));
        }
    }
}
