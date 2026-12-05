package labs.breaking.app.llm;

public interface LlmClient {

    /** Value for the OpenTelemetry gen_ai.system attribute. */
    String system();

    String complete(String systemPrompt, String userMessage);
}
