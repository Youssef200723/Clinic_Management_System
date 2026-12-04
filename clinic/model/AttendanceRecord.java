package clinic.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class AttendanceRecord {
    private int recordId;               // 0 = لسه ما اتحفظش
    private int employeeId;
    private LocalDateTime loginTime;
    private LocalDateTime logoutTime;   // null لو السجل مفتوح
    private int shiftHours;
    private int lateMinutes;
    private AttendanceStatus status;

    public AttendanceRecord(int employeeId, LocalDateTime loginTime, int shiftHours) {
        this.employeeId = employeeId;
        this.loginTime = loginTime.truncatedTo(ChronoUnit.MINUTES);
        this.shiftHours = shiftHours;
        this.status = AttendanceStatus.OPEN;
    }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public LocalDateTime getLoginTime() { return loginTime; }
    public void setLoginTime(LocalDateTime t) { this.loginTime = t.truncatedTo(ChronoUnit.MINUTES); }
    public LocalDateTime getLogoutTime() { return logoutTime; }
    public void setLogoutTime(LocalDateTime t) { this.logoutTime = t == null ? null : t.truncatedTo(ChronoUnit.MINUTES); }
    public int getShiftHours() { return shiftHours; }
    public void setShiftHours(int shiftHours) { this.shiftHours = shiftHours; }
    public int getLateMinutes() { return lateMinutes; }
    public void setLateMinutes(int lateMinutes) { this.lateMinutes = lateMinutes; }
    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }

    /** خروج يدوي بالوقت الفعلي (R04). */
    public void logout(LocalDateTime now) {
        if (status != AttendanceStatus.OPEN) throw new IllegalStateException("record already closed");
        if (now.isBefore(loginTime)) throw new IllegalArgumentException("logout before login");
        setLogoutTime(now);
        this.status = AttendanceStatus.CLOSED;
    }

    /** قفل تلقائي لما الساعات تكمل: وقت الخروج = الدخول + ساعات الشيفت (اقتراح T1). */
    public void closeIfShiftComplete(LocalDateTime now) {
        if (status != AttendanceStatus.OPEN) return;
        LocalDateTime end = loginTime.plusHours(shiftHours);
        if (!now.isBefore(end)) {
            this.logoutTime = end;
            this.status = AttendanceStatus.CLOSED;
        }
    }

    /** firstLoginToday = false لو الموظف سجل دخول قبل كده النهارده، فمفيش تأخير. */
    public int computeLate(LocalTime shiftStart, int grace, boolean firstLoginToday) {
        long diff = Duration.between(shiftStart, loginTime.toLocalTime()).toMinutes() - grace;
        this.lateMinutes = (!firstLoginToday || diff < 0) ? 0 : (int) diff;
        return this.lateMinutes;
    }
}
