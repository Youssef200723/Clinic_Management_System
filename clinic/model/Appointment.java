package clinic.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class Appointment {
    private int appointmentId;     // 0 = لسه ما اتحفظش
    private int doctorId;
    private int patientId;
    private LocalDate date;
    private LocalTime time;        // ميعاد الحجز
    private Channel channel;
    private Status status;
    private int queueNumber;       // 0 = لسه مفيش رقم
    private int queuePosition;     // 0 = لسه مدخلش الطابور
    private LocalDateTime checkInTime;
    private LocalDateTime consultStart;
    private LocalDateTime consultEnd;
    private LocalDateTime cancelledAt;

    public Appointment(int patientId, int doctorId, LocalDate date, LocalTime time, Channel channel) {
        if (date == null || time == null || channel == null) {
            throw new IllegalArgumentException("date, time and channel are required");
        }
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.date = date;
        this.time = toMinute(time);
        this.channel = channel;
        this.status = Status.BOOKED;
    }

    public static LocalTime toMinute(LocalTime t) { return t.truncatedTo(ChronoUnit.MINUTES); }

    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int id) { this.appointmentId = id; }
    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }
    public int getPatientId() { return patientId; }
    public void setPatientId(int patientId) { this.patientId = patientId; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = toMinute(time); }
    public Channel getChannel() { return channel; }
    public void setChannel(Channel channel) { this.channel = channel; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }   // للتحميل من الداتابيز بس
    public int getQueueNumber() { return queueNumber; }
    public void setQueueNumber(int queueNumber) { this.queueNumber = queueNumber; }
    public int getQueuePosition() { return queuePosition; }
    public void setQueuePosition(int queuePosition) { this.queuePosition = queuePosition; }
    public LocalDateTime getCheckInTime() { return checkInTime; }
    public void setCheckInTime(LocalDateTime t) { this.checkInTime = trunc(t); }
    public LocalDateTime getConsultStart() { return consultStart; }
    public void setConsultStart(LocalDateTime t) { this.consultStart = trunc(t); }
    public LocalDateTime getConsultEnd() { return consultEnd; }
    public void setConsultEnd(LocalDateTime t) { this.consultEnd = trunc(t); }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(LocalDateTime t) { this.cancelledAt = trunc(t); }

    private static LocalDateTime trunc(LocalDateTime t) {
        return t == null ? null : t.truncatedTo(ChronoUnit.MINUTES);
    }

    private void require(boolean ok, String what) {
        if (!ok) throw new IllegalStateException(what + " (status=" + status + ")");
    }

    /** BOOKED أو SKIPPED -> CHECKED_IN. وقت أول حضور بيفضل محفوظ. */
    public void checkIn(int number, LocalDateTime now) {
        require(status == Status.BOOKED || status == Status.SKIPPED, "checkIn not allowed");
        this.status = Status.CHECKED_IN;
        this.queueNumber = number;
        if (this.checkInTime == null) this.checkInTime = trunc(now);
    }

    public void startConsultation(LocalDateTime now) {
        require(status == Status.CHECKED_IN, "startConsultation not allowed");
        this.status = Status.IN_CONSULTATION;
        this.consultStart = trunc(now);
    }

    public void finishConsultation(LocalDateTime now) {
        require(status == Status.IN_CONSULTATION, "finishConsultation not allowed");
        this.status = Status.COMPLETED;
        this.consultEnd = trunc(now);
    }

    public void skip() {
        require(status == Status.CHECKED_IN, "skip not allowed");
        this.status = Status.SKIPPED;
    }

    /** قبل بداية الكشف -> CANCELLED مع تسجيل وقت الإلغاء. */
    public void cancel(LocalDateTime now) {
        require(status == Status.BOOKED || status == Status.CHECKED_IN || status == Status.SKIPPED,
                "cancel not allowed");
        this.status = Status.CANCELLED;
        this.cancelledAt = trunc(now);
    }

    public boolean isActive() { return status != Status.CANCELLED; }
}
