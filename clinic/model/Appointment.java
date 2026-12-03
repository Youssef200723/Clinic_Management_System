package clinic.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** A patient's booking with a doctor on a day. Date only, no time (see T2). */
public class Appointment {

    public static final int UNASSIGNED = -1;

    private int appointmentId = UNASSIGNED;
    private final int patientId;
    private final int doctorId;
    private final LocalDate date;
    private final Channel channel;
    private Status status = Status.BOOKED;
    private Integer queueNumber;          // set at check-in only
    private LocalDateTime checkInTime;
    private LocalDateTime consultStart;
    private LocalDateTime consultEnd;

    public Appointment(int patientId, int doctorId, LocalDate date, Channel channel) {
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.channel = channel;
    }

    public void assignId(int generatedId) {
        if (appointmentId != UNASSIGNED) {
            throw new IllegalStateException("Id already assigned");
        }
        this.appointmentId = generatedId;
    }

    /** Called after check-in AND payment are both done (D24). */
    public void checkIn(int number, LocalDateTime now) {
        this.queueNumber = number;
        this.checkInTime = now;
        this.status = Status.CHECKED_IN;
    }

    public void startConsultation(LocalDateTime now) {
        this.consultStart = now;
        this.status = Status.IN_CONSULTATION;
    }

    public void finishConsultation(LocalDateTime now) {
        this.consultEnd = now;
        this.status = Status.COMPLETED;
    }

    public void markSkipped() {
        this.status = Status.SKIPPED;
    }

    /** Frees the slot in the doctor's daily capacity. */
    public void cancel() {
        this.status = Status.CANCELLED;
    }

    /** Still counts against the daily capacity. */
    public boolean isActive() {
        return status != Status.CANCELLED;
    }

    public int getAppointmentId() { return appointmentId; }
    public int getPatientId() { return patientId; }
    public int getDoctorId() { return doctorId; }
    public LocalDate getDate() { return date; }
    public Channel getChannel() { return channel; }
    public Status getStatus() { return status; }
    public Integer getQueueNumber() { return queueNumber; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public LocalDateTime getConsultStart() { return consultStart; }
    public LocalDateTime getConsultEnd() { return consultEnd; }

    @Override
    public String toString() {
        return "Appointment{id=" + appointmentId + ", patient=" + patientId + ", doctor=" + doctorId
                + ", date=" + date + ", " + status + "}";
    }
}
