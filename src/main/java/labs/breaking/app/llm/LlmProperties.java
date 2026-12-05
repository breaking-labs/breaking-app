package labs.breaking.app.llm;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param model         simulated model name; reported as gen_ai.request.model so model changes are visible
 * @param promptVersion which file under {@code classpath:prompts/} is the system prompt
 */
@ConfigurationProperties(prefix = "app.llm")
public record LlmProperties(String model, String promptVersion) {

    public LlmProperties {
        model = model == null || model.isBlank() ? "gpt-4o-mini" : model;
        promptVersion = promptVersion == null || promptVersion.isBlank() ? "v1" : promptVersion;
    }
}
