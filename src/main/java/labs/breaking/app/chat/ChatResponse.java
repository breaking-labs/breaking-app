package labs.breaking.app.chat;

public record ChatResponse(
        String answer,
        double confidence,
        String promptVersion,
        String model,
        String release) {
}
