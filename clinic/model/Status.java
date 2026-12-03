package clinic.model;

public enum Status {
    BOOKED("Booked"), CHECKED_IN("checked"), IN_CONSULTATION("In consultation"), COMPLETED("Completed"), CANCELLED("Cancelled"), SKIPPED("Skipped");

    private final String status;

    Status(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
