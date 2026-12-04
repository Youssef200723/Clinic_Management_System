package clinic.model;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class ClinicSettings {
    private int graceMinutes;
    private int shiftHours;
    private LocalTime shiftStart;

    public ClinicSettings(int graceMinutes, int shiftHours, LocalTime shiftStart) {
        this.graceMinutes = graceMinutes;
        this.shiftHours = shiftHours;
        this.shiftStart = shiftStart.truncatedTo(ChronoUnit.MINUTES);
    }

    /** TBC: القيم الافتراضية (مهلة 10 دقايق، شيفت 8 ساعات، بداية 09:00) لحد ما الـ Owner يحددها. */
    public ClinicSettings() {
        this(10, 8, LocalTime.of(9, 0));
    }

    public int getGraceMinutes() { return graceMinutes; }
    public void setGraceMinutes(int graceMinutes) { this.graceMinutes = graceMinutes; }
    public int getShiftHours() { return shiftHours; }
    public void setShiftHours(int shiftHours) { this.shiftHours = shiftHours; }
    public LocalTime getShiftStart() { return shiftStart; }
    public void setShiftStart(LocalTime t) { this.shiftStart = t.truncatedTo(ChronoUnit.MINUTES); }
}
