package clinic.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** منتظر واحد. مفيش toAppointment(): التحويل لحجز عن طريق WaitingService.confirm(). */
public class WaitingListEntry {
    private int patientId;
    private int doctorId;
    private LocalDate date;
    private LocalDateTime registeredAt;   // أساس ترتيب FIFO
    private int entryId;
    private WaitingStatus status = WaitingStatus.WAITING;
    private int waitingNumber;                 // الترتيب FIFO، يبدأ من 1 كل يوم

    public WaitingListEntry(int patientId, int doctorId, LocalDate date, LocalDateTime registeredAt) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.registeredAt = registeredAt.truncatedTo(ChronoUnit.MINUTES);
    }

    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime t) { this.registeredAt = t.truncatedTo(ChronoUnit.MINUTES); }
    public int getEntryId() { return entryId; }
    public void setEntryId(int entryId) { this.entryId = entryId; }
    public WaitingStatus getStatus() { return status; }
    public void setStatus(WaitingStatus status) { this.status = status; }
}
