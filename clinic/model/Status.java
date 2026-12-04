package clinic.model;

public enum Status {
    BOOKED("Booked"), CHECKED_IN("Checked"), IN_CONSULTATION("In consultation"), COMPLETED("Completed"), CANCELLED("Cancelled"), SKIPPED("Skipped");
    private final String status;

    Status(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
