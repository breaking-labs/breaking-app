package labs.breaking.app.llm;

import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Calls the Azure OpenAI v1 chat completions API ({endpoint}/openai/v1/chat/completions). */
class AzureOpenAiClient implements LlmClient {

    private final RestClient restClient;
    private final LlmProperties properties;

    AzureOpenAiClient(RestClient restClient, LlmProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    public String system() {
        return "az.ai.openai";
    }

    @Override
    public String complete(String systemPrompt, String userMessage) {
        Map<String, Object> body = Map.of(
                "model", properties.model(),
                "temperature", 0.2,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userMessage)));
        try {
            CompletionResponse response = restClient.post()
                    .uri(stripTrailingSlash(properties.endpoint()) + "/openai/v1/chat/completions")
                    .header("api-key", properties.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(CompletionResponse.class);
            if (response == null || response.choices() == null || response.choices().isEmpty()) {
                throw new LlmUnavailableException("Azure OpenAI returned no choices", null);
            }
            return response.choices().get(0).message().content();
        } catch (RestClientException e) {
            throw new LlmUnavailableException("Azure OpenAI call failed", e);
        }
    }

    private static String stripTrailingSlash(String value) {
        return value != null && value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    record CompletionResponse(List<Choice> choices) {
    }

    record Choice(Message message) {
    }

    record Message(String role, String content) {
    }
}
