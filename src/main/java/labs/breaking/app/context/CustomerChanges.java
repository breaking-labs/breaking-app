package labs.breaking.app.context;

/** Fields that changed since the last lookup; {@code null} means unchanged. */
public record CustomerChanges(String tier, Integer openOrders) {
}
