package clinic.ds;
import java.time.LocalDate;
/**
 * Key identifying one doctor's queue on one day (date + doctorId).
 * Used as a key in ClinicMap, so equals and hashCode must agree.
 */
public class QueueKey {
    private final LocalDate date;   // e.g. "2026-12-08"
    private final int doctorId;

    /**
     * @param date date string
     * @param doctorId doctor id
     */
    public QueueKey(LocalDate date, int doctorId) {
        this.date = date;
        this.doctorId = doctorId;
    }

    /** @return the date. */
    public LocalDate getDate() { return date; }

    /** @return the doctor id. */
    public int getDoctorId() { return doctorId; }

    /**
     * Two keys are equal if they are the same class, have equal dates,
     * and the same doctor id.
     */
    @Override
    public boolean equals(Object o) {
        // 1) نفس المرجع
        if (this == o) return true;

        // 2) null أو كلاس مختلف
        if (o == null || getClass() != o.getClass()) return false;

        // 3) تحويل ومقارنة الحقول
        QueueKey other = (QueueKey) o;
        return doctorId == other.doctorId
                && (date == null ? other.date == null : date.equals(other.date));
    }

    /**
     * Hash consistent with equals: same fields produce same hash.
     * Combines fields manually: 31 * dateHash + doctorId.
     */
    @Override
    public int hashCode() {
        int result = (date == null) ? 0 : date.hashCode();
        result = 31 * result + doctorId;
        return result;
    }
}