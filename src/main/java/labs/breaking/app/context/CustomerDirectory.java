package labs.breaking.app.context;

import java.util.List;
import org.springframework.stereotype.Component;

/** In-memory stand-in for the CRM the support agent reads customer context from. */
@Component
public class CustomerDirectory {

    private static final List<String> TIERS = List.of("bronze", "silver", "gold");
    private static final List<String> NAMES = List.of("Ada", "Grace", "Linus", "Margaret", "Ken", "Barbara");

    public CustomerContext lookup(String customerId) {
        int hash = Math.abs(customerId.hashCode());
        return new CustomerContext(customerId, NAMES.get(hash % NAMES.size()), TIERS.get(hash % TIERS.size()),
                hash % 4);
    }

    /** Cheaper CRM call that only returns what changed since the last lookup. */
    public CustomerChanges lookupChanges(String customerId) {
        CustomerContext current = lookup(customerId);
        return new CustomerChanges(null, current.openOrders());
    }
}
