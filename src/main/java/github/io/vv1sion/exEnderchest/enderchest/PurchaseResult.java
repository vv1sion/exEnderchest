package github.io.vv1sion.exEnderchest.enderchest;

public enum PurchaseResult {
    SUCCESS("bought"),
    MAXED("maxed"),
    INSUFFICIENT_FUNDS("insufficient-funds"),
    NO_ECONOMY("no-economy");

    private final String messageKey;

    PurchaseResult(String messageKey) {
        this.messageKey = messageKey;
    }

    public String messageKey() {
        return "messages." + messageKey;
    }
}
