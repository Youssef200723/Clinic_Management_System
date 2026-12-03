package Objects;

public enum Status {
    BOOKED("Booked"),CHECKED_IN("Checked"),IN_CONSULTATION("In consultation"),COMPLETED("Completed"),SKIPPED("Skipped");

    private final String status;

    Status(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
