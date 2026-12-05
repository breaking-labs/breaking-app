package labs.breaking.app.llm;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulated model: no real LLM is called. It follows the system prompt the way a real model would: it only
 * answers in JSON when the prompt asks for it, so a prompt change can break the app without a code change.
 */
class SimulatedLlmClient implements LlmClient {

    /** The baseline model answers fast; any other model is slower, so a model change shows up as a latency change. */
    static final String BASELINE_MODEL = "gpt-4o-mini";

    private final long minLatencyMillis;
    private final long maxLatencyMillis;

    SimulatedLlmClient(String model) {
        boolean baseline = BASELINE_MODEL.equals(model);
        this.minLatencyMillis = baseline ? 40 : 900;
        this.maxLatencyMillis = baseline ? 160 : 1600;
    }

    long maxLatencyMillis() {
        return maxLatencyMillis;
    }

    @Override
    public String system() {
        return "simulated";
    }

    @Override
    public String complete(String systemPrompt, String userMessage) {
        simulateLatency();
        String reply = "Thanks for reaching out about \"" + abbreviate(userMessage) + "\". "
                + "I checked your account and your latest order is on its way.";
        if (systemPrompt.contains("Respond only with a JSON object")) {
            return "{\"answer\": \"" + escape(reply) + "\", \"confidence\": 0.82}";
        }
        return "Sure! " + reply + " Is there anything else I can help you with?";
    }

    private void simulateLatency() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(minLatencyMillis, maxLatencyMillis));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String abbreviate(String message) {
        return message.length() > 60 ? message.substring(0, 60) + "..." : message;
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ");
    }
}
