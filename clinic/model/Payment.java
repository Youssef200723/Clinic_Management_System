package clinic.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Payment {
    private int paymentId;
    private int appointmentId;
    private BigDecimal amount;
    private PaymentType type;
    private LocalDateTime at;
    private int byEmployee;
    private String note;

    public Payment(int appointmentId, BigDecimal amount, PaymentType type,
                   LocalDateTime at, int byEmployee, String note) {
        this.appointmentId = appointmentId;
        this.amount = amount;
        this.type = type;
        this.at = at == null ? null : at.truncatedTo(ChronoUnit.MINUTES);
        this.byEmployee = byEmployee;
        this.note = note;
    }

    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public PaymentType getType() { return type; }
    public void setType(PaymentType type) { this.type = type; }
    public LocalDateTime getAt() { return at; }
    public void setAt(LocalDateTime at) { this.at = at == null ? null : at.truncatedTo(ChronoUnit.MINUTES); }
    public int getByEmployee() { return byEmployee; }
    public void setByEmployee(int byEmployee) { this.byEmployee = byEmployee; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    /** بترجع حركة REFUND جديدة، وحركة REFUND_DUE بتفضل زي ما هي. */
    public Payment markRefunded(LocalDateTime now, int employeeId) {
        if (type != PaymentType.REFUND_DUE) {
            throw new IllegalStateException("markRefunded needs REFUND_DUE (type=" + type + ")");
        }
        return new Payment(appointmentId, amount, PaymentType.REFUND, now, employeeId, note);
    }
}