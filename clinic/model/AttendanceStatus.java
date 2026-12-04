package clinic.model;

public enum AttendanceStatus {
    OPEN("Open"), CLOSED("Closed");
    private final String attendancesStatus;

    AttendanceStatus(String attendancesStatus) {
        this.attendancesStatus = attendancesStatus;
    }

    public String getAttendancesStatus() {
        return attendancesStatus;
    }
}
