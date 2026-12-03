package clinic.model;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/** إعدادات العيادة. سجل واحد بس (id = 1). */
public class ClinicSettings {
    /** الرقم (دايماً 1). */
    private int id = 1;
    /** بداية ساعات العمل (HH:mm). */
    private LocalTime openTime = LocalTime.of(9, 0);
    /** نهاية ساعات العمل (HH:mm). */
    private LocalTime closeTime = LocalTime.of(17, 0);
    /** مدة الكشف بالدقايق. */
    private int slotMinutes = 30;
    /** سعر الكشف. */
    private double defaultFee = 0;

    public ClinicSettings() { }

    public ClinicSettings(LocalTime openTime, LocalTime closeTime, int slotMinutes, double defaultFee) {
        setOpenTime(openTime);
        setCloseTime(closeTime);
        this.slotMinutes = slotMinutes;
        this.defaultFee = defaultFee;
    }

    public int getId() { return id; }
    public LocalTime getOpenTime() { return openTime; }
    public void setOpenTime(LocalTime t) { this.openTime = t == null ? null : t.truncatedTo(ChronoUnit.MINUTES); }
    public LocalTime getCloseTime() { return closeTime; }
    public void setCloseTime(LocalTime t) { this.closeTime = t == null ? null : t.truncatedTo(ChronoUnit.MINUTES); }
    public int getSlotMinutes() { return slotMinutes; }
    public void setSlotMinutes(int m) { this.slotMinutes = m; }
    public double getDefaultFee() { return defaultFee; }
    public void setDefaultFee(double f) { this.defaultFee = f; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return id == ((ClinicSettings) o).id;
    }

    @Override
    public int hashCode() { return Integer.hashCode(id); }

    @Override
    public String toString() { return "Settings " + openTime + "-" + closeTime + " slot=" + slotMinutes + "m fee=" + defaultFee; }
}
