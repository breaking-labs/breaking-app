package labs.breaking.app.context;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** Caches CRM lookups per customer for {@code app.context.ttl} (2 minutes by default, so the demo regression shows up quickly). */
@Component
public class CustomerContextCache {

    private final CustomerDirectory directory;
    private final ContextProperties properties;
    private final Clock clock;
    private final Map<String, Entry> entries = new ConcurrentHashMap<>();

    @Autowired
    public CustomerContextCache(CustomerDirectory directory, ContextProperties properties) {
        this(directory, properties, Clock.systemUTC());
    }

    CustomerContextCache(CustomerDirectory directory, ContextProperties properties, Clock clock) {
        this.directory = directory;
        this.properties = properties;
        this.clock = clock;
    }

    public CustomerContext get(String customerId) {
        Instant now = clock.instant();
        Entry entry = entries.get(customerId);
        if (entry == null) {
            entry = new Entry(directory.lookup(customerId), now);
            entries.put(customerId, entry);
        } else if (entry.loadedAt().plus(properties.ttl()).isBefore(now)) {
            entry = new Entry(refresh(customerId, entry.context()), now);
            entries.put(customerId, entry);
        }
        return entry.context();
    }

    /** Refresh with the cheaper change-feed lookup instead of a full CRM read. */
    private CustomerContext refresh(String customerId, CustomerContext previous) {
        CustomerChanges changes = directory.lookupChanges(customerId);
        return new CustomerContext(customerId, previous.name(), changes.tier(), changes.openOrders());
    }

    private record Entry(CustomerContext context, Instant loadedAt) {
    }
}
