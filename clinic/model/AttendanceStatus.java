package clinic.model;


public enum AttendanceStatus {
    PRESENT("Present"),
    LATE("Late"),
    ABSENT("Absent"),
    ON_LEAVE("On leave");
    private final String attendanceStatus;

    AttendanceStatus(String attendanceStatus) {
        this.attendanceStatus = attendanceStatus;
    }

    public String getAttendanceStatus() {
        return attendanceStatus;
    }
}

