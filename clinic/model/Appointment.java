package clinic.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/** موعد كشف. */
public class Appointment {
    public static final String BOOKED = "BOOKED";
    public static final String PAID = "PAID";
    public static final String DONE = "DONE";
    public static final String CANCELLED = "CANCELLED";

    /** رقم الموعد. */
    private int id;
    /** رقم المريض. */
    private int patientId;
    /** رقم الدكتور. */
    private int doctorId;
    /** يوم الموعد (yyyy-MM-dd). */
    private LocalDate date;
    /** ميعاد الخانة (HH:mm). */
    private LocalTime time;
    /** لحظة الدفع بالدقيقة، null لو لسه مدفعش. */
    private LocalDateTime paymentTime;
    /** رقم الدور، 0 لو لسه متصدرش. */
    private int token;
    /** الحالة: واحدة من الثوابت فوق. */
    private String status = BOOKED;

    public Appointment() { }

    public Appointment(int id, int patientId, int doctorId, LocalDate date, LocalTime time) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        setTime(time);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time == null ? null : time.truncatedTo(ChronoUnit.MINUTES); }
    public LocalDateTime getPaymentTime() { return paymentTime; }
    public void setPaymentTime(LocalDateTime t) { this.paymentTime = t == null ? null : t.truncatedTo(ChronoUnit.MINUTES); }
    public int getToken() { return token; }
    public void setToken(int token) { this.token = token; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((Appointment) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() {
        return "Appointment#" + id + " patient=" + patientId + " doctor=" + doctorId + " " + date + " " + time
                + " token=" + token + " " + status;
    }
}
