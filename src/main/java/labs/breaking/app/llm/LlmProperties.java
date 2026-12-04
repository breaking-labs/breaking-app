package labs.breaking.app.llm;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param provider      {@code stub} (offline, deterministic) or {@code azure-openai}
 * @param model         model deployment name; also reported as gen_ai.request.model
 * @param promptVersion which file under {@code classpath:prompts/} is the system prompt
 */
@ConfigurationProperties(prefix = "app.llm")
public record LlmProperties(
        String provider,
        String endpoint,
        String apiKey,
        String model,
        String promptVersion,
        Duration timeout) {

    public LlmProperties {
        provider = provider == null || provider.isBlank() ? "stub" : provider;
        model = model == null || model.isBlank() ? "gpt-4o-mini" : model;
        promptVersion = promptVersion == null || promptVersion.isBlank() ? "v1" : promptVersion;
        timeout = timeout == null ? Duration.ofSeconds(20) : timeout;
    }
}
