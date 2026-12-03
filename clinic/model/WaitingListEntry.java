package clinic.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** مريض في قائمة الانتظار لدكتور في يوم معين. */
public class WaitingListEntry {
    /** رقم السجل. */
    private int id;
    /** رقم المريض. */
    private int patientId;
    /** رقم الدكتور. */
    private int doctorId;
    /** اليوم المطلوب. */
    private LocalDate date;
    /** وقت الدخول للقائمة (بالدقيقة). */
    private LocalDateTime requestedAt;

    public WaitingListEntry() { }

    public WaitingListEntry(int id, int patientId, int doctorId, LocalDate date, LocalDateTime requestedAt) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        setRequestedAt(requestedAt);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getPatientId() { return patientId; }
    public void setPatientId(int p) { this.patientId = p; }
    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int d) { this.doctorId = d; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime t) { this.requestedAt = t == null ? null : t.truncatedTo(ChronoUnit.MINUTES); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((WaitingListEntry) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() { return "Waiting#" + id + " patient=" + patientId + " doctor=" + doctorId + " " + date; }
}
