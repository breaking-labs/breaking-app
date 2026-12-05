package labs.breaking.app.llm;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulated model: no real LLM is called. It follows the system prompt the way a real model would: it only
 * answers in JSON when the prompt asks for it, so a prompt change can break the app without a code change.
 */
class SimulatedLlmClient implements LlmClient {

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

    private static void simulateLatency() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(40, 160));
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
