package labs.breaking.app.context;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.context")
public record ContextProperties(Duration ttl) {

    public ContextProperties {
        ttl = ttl == null ? Duration.ofMinutes(20) : ttl;
    }
}
