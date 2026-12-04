package clinic.model;

import java.time.LocalDate;

public class LeaveRequest {
    private int employeeId;
    private LocalDate fromDate;
    private LocalDate toDate;
    private int approvedBy;      // 0 = لسه ما اتوافقش
    private boolean approved;
    private int leaveId;
    public LeaveRequest(int employeeId, LocalDate fromDate, LocalDate toDate) {
        this.employeeId = employeeId;
        this.fromDate = fromDate;
        this.toDate = toDate;
        if (toDate.isBefore(fromDate)) throw new IllegalArgumentException("toDate before fromDate");
    }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }
    public LocalDate getFromDate() { return fromDate; }
    public void setFromDate(LocalDate fromDate) { this.fromDate = fromDate; }
    public LocalDate getToDate() { return toDate; }
    public void setToDate(LocalDate toDate) { this.toDate = toDate; }
    public int getApprovedBy() { return approvedBy; }
    public void setApprovedBy(int approvedBy) { this.approvedBy = approvedBy; }
    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
    public int getLeaveId() { return leaveId; }
    public void setLeaveId(int leaveId) { this.leaveId = leaveId; }
    /** يسجل موافقة المدير. */
    public void approve(int ownerId) {
        this.approvedBy = ownerId;
        this.approved = true;
    }

    /** اليوم ضمن إجازة موافق عليها (الحدين شاملين). */
    public boolean covers(LocalDate date) {
        return approved && !date.isBefore(fromDate) && !date.isAfter(toDate);
    }
}
