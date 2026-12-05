package labs.breaking.app.chat;

import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * The model must answer with {"answer": "...", "confidence": 0.0-1.0}. Anything else is a contract
 * violation surfaced as a 502, which is what makes a bad prompt or model version visible in Dynatrace.
 */
@Component
public class AnswerParser {

    private final ObjectMapper mapper;

    public AnswerParser(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public AgentAnswer parse(String raw) {
        try {
            JsonNode node = mapper.readTree(stripCodeFence(raw));
            JsonNode answer = node.get("answer");
            if (answer == null || !answer.isString() || answer.asString().isBlank()) {
                throw new InvalidModelOutputException("Model output has no 'answer' field", null);
            }
            double confidence = node.path("confidence").asDouble(0.0);
            return new AgentAnswer(answer.asString(), confidence);
        } catch (JacksonException e) {
            throw new InvalidModelOutputException("Model output is not valid JSON", e);
        }
    }

    private static String stripCodeFence(String raw) {
        String trimmed = raw == null ? "" : raw.strip();
        if (trimmed.startsWith("```")) {
            int firstNewLine = trimmed.indexOf('\n');
            int lastFence = trimmed.lastIndexOf("```");
            if (firstNewLine > 0 && lastFence > firstNewLine) {
                return trimmed.substring(firstNewLine + 1, lastFence).strip();
            }
        }
        return trimmed;
    }
}
