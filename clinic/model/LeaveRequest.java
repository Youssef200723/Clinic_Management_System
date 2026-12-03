package clinic.model;

import java.time.LocalDate;

/** طلب إجازة لموظف. */
public class LeaveRequest {
    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";

    /** رقم الطلب. */
    private int id;
    /** رقم الموظف. */
    private int employeeId;
    /** أول يوم إجازة. */
    private LocalDate fromDate;
    /** آخر يوم إجازة. */
    private LocalDate toDate;
    /** السبب. */
    private String reason;
    /** الحالة. */
    private String status = PENDING;

    public LeaveRequest() { }

    public LeaveRequest(int id, int employeeId, LocalDate fromDate, LocalDate toDate, String reason) {
        this.id = id;
        this.employeeId = employeeId;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.reason = reason;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int e) { this.employeeId = e; }
    public LocalDate getFromDate() { return fromDate; }
    public void setFromDate(LocalDate d) { this.fromDate = d; }
    public LocalDate getToDate() { return toDate; }
    public void setToDate(LocalDate d) { this.toDate = d; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((LeaveRequest) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() { return "Leave#" + id + " emp=" + employeeId + " " + fromDate + ".." + toDate + " " + status; }
}
