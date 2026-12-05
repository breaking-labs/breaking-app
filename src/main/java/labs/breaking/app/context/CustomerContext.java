package labs.breaking.app.context;

public record CustomerContext(String customerId, String name, String tier, int openOrders) {
}
