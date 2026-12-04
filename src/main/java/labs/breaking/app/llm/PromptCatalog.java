package labs.breaking.app.llm;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import labs.breaking.app.context.CustomerContext;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** System prompts are versioned files so a prompt change is a reviewable, deployable change. */
@Component
public class PromptCatalog {

    private final Map<String, String> templates = new ConcurrentHashMap<>();

    public String render(String version, CustomerContext context) {
        return template(version)
                .replace("{{customerName}}", context.name())
                .replace("{{tier}}", context.tier().toUpperCase())
                .replace("{{openOrders}}", Integer.toString(context.openOrders()));
    }

    private String template(String version) {
        return templates.computeIfAbsent(version, v -> {
            ClassPathResource resource = new ClassPathResource("prompts/" + v + ".md");
            try {
                return resource.getContentAsString(StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException("Unknown prompt version " + v, e);
            }
        });
    }
}
