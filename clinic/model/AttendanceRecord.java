package clinic.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/** حضور وانصراف موظف في يوم. */
public class AttendanceRecord {
    /** رقم السجل. */
    private int id;
    /** رقم الموظف. */
    private int employeeId;
    /** اليوم. */
    private LocalDate date;
    /** وقت الحضور (HH:mm). */
    private LocalTime checkIn;
    /** وقت الانصراف (HH:mm)، null لو لسه. */
    private LocalTime checkOut;

    public AttendanceRecord() { }

    public AttendanceRecord(int id, int employeeId, LocalDate date, LocalTime checkIn) {
        this.id = id;
        this.employeeId = employeeId;
        this.date = date;
        setCheckIn(checkIn);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int e) { this.employeeId = e; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getCheckIn() { return checkIn; }
    public void setCheckIn(LocalTime t) { this.checkIn = t == null ? null : t.truncatedTo(ChronoUnit.MINUTES); }
    public LocalTime getCheckOut() { return checkOut; }
    public void setCheckOut(LocalTime t) { this.checkOut = t == null ? null : t.truncatedTo(ChronoUnit.MINUTES); }

    /** @return دقايق الشغل، أو 0 لو لسه مفيش انصراف */
    public int workedMinutes() {
        if (checkIn == null || checkOut == null) return 0;
        return (int) ChronoUnit.MINUTES.between(checkIn, checkOut);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((AttendanceRecord) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() { return "Attendance#" + id + " emp=" + employeeId + " " + date + " " + checkIn + "-" + checkOut; }
}
