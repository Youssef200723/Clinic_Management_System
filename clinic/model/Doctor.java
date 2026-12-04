package clinic.model;

import clinic.ds.ClinicSet;
import clinic.ds.DynamicArray;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class Doctor extends Person {
    private String specialty;
    private ClinicSet<DayOfWeek> workDays;   // الرسمة: Set<DayOfWeek>
    private LocalTime availableFrom;
    private LocalTime availableTo;
    private int dailyCapacity;
    private BigDecimal fee;

    /** الـ constructor زي ورقة v4: من غير id ومن غير ساعات الإتاحة. */
    public Doctor(String name, String phone, String specialty, ClinicSet<DayOfWeek> workDays,
                  int dailyCapacity, BigDecimal fee) {
        super(name, phone);
        this.specialty = specialty;
        this.workDays = workDays;
        this.dailyCapacity = dailyCapacity;
        this.fee = fee;
        // TBC: ساعات الإتاحة اقتراح تصميم في الورقة؛ الافتراضي 09:00 إلى 17:00 لحد ما الـ Owner يحددها
        this.availableFrom = LocalTime.of(9, 0);
        this.availableTo = LocalTime.of(17, 0);
    }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public ClinicSet<DayOfWeek> getWorkDays() { return workDays; }
    public void setWorkDays(ClinicSet<DayOfWeek> workDays) { this.workDays = workDays; }
    public LocalTime getAvailableFrom() { return availableFrom; }
    public void setAvailableFrom(LocalTime t) { this.availableFrom = t.truncatedTo(ChronoUnit.MINUTES); }
    public LocalTime getAvailableTo() { return availableTo; }
    public void setAvailableTo(LocalTime t) { this.availableTo = t.truncatedTo(ChronoUnit.MINUTES); }
    public int getDailyCapacity() { return dailyCapacity; }
    public void setDailyCapacity(int dailyCapacity) { this.dailyCapacity = dailyCapacity; }
    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }

    /** هل الدكتور شغال في اليوم ده (يوم الأسبوع ضمن workDays). */
    public boolean worksOn(LocalDate date) {
        return workDays != null && workDays.contains(date.getDayOfWeek());
    }

    /** السعة ناقص الحجوزات الفعالة (مش الملغية) لهذا الدكتور في هذا اليوم. بتتعد كل مرة، مفيش عداد مخزن. */
    public int remainingCapacity(LocalDate date, DynamicArray<Appointment> bookings) {
        int used = 0;
        for (int i = 0; i < bookings.size(); i++) {
            Appointment a = bookings.get(i);
            if (a.getDoctorId() == getId() && date.equals(a.getDate()) && a.isActive()) {
                used++;
            }
        }
        int left = dailyCapacity - used;
        return left < 0 ? 0 : left;
    }
    /** البداية داخلة، والنهاية لأ. */
    public boolean isAvailableAt(LocalTime time) {
        return !time.isBefore(availableFrom) && time.isBefore(availableTo);
    }
}
