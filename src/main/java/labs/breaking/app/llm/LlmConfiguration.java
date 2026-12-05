package labs.breaking.app.llm;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LlmConfiguration {

    @Bean
    LlmClient llmClient(LlmProperties properties) {
        return new SimulatedLlmClient(properties.model());
    }
}
