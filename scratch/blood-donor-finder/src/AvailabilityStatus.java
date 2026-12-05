/**
 * Enum representing the current availability status of a blood donor.
 */
public enum AvailabilityStatus {
    AVAILABLE("Available"),
    RECENTLY_DONATED("Recently Donated"),
    UNAVAILABLE("Unavailable");

    private final String label;

    AvailabilityStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
