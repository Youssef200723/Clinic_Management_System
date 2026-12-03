package clinic.model;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** دفع خاص بموعد. */
public class Payment {
    public static final String CASH = "CASH";
    public static final String CARD = "CARD";
    public static final String ONLINE = "ONLINE";
    public static final String PAID = "PAID";
    public static final String REFUNDED = "REFUNDED";

    /** رقم الدفع. */
    private int id;
    /** رقم الموعد. */
    private int appointmentId;
    /** المبلغ. */
    private double amount;
    /** وقت الدفع بالدقيقة. */
    private LocalDateTime paymentTime;
    /** الطريقة: CASH / CARD / ONLINE. */
    private String method;
    /** الحالة: PAID / REFUNDED. */
    private String status = PAID;

    public Payment() { }

    public Payment(int id, int appointmentId, double amount, LocalDateTime paymentTime, String method) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.amount = amount;
        setPaymentTime(paymentTime);
        this.method = method;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int a) { this.appointmentId = a; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public LocalDateTime getPaymentTime() { return paymentTime; }
    public void setPaymentTime(LocalDateTime t) { this.paymentTime = t == null ? null : t.truncatedTo(ChronoUnit.MINUTES); }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Payment) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() { return "Payment#" + id + " appt=" + appointmentId + " " + amount + " " + method + " " + status; }
}
