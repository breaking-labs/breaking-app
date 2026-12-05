package labs.breaking.app.chat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @NotBlank @Size(max = 64) String customerId,
        @NotBlank @Size(max = 2000) String message) {
}
