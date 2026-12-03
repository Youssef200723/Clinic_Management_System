package clinic.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/** موظف في العيادة، له دوام ثابت. */
public class Employee extends Person {
    /** الوظيفة. */
    private String role;
    /** بداية الدوام (HH:mm). */
    private LocalTime shiftStart;
    /** نهاية الدوام (HH:mm). */
    private LocalTime shiftEnd;
    /** أيام الشغل: الخانة 0 = الإثنين ... 6 = الأحد (array عادي، مش collection). */
    private boolean[] workingDays = new boolean[7];

    public Employee() { super(); }

    public Employee(int id, String name, String role, LocalTime shiftStart, LocalTime shiftEnd) {
        super(id, name);
        this.role = role;
        setShiftStart(shiftStart);
        setShiftEnd(shiftEnd);
    }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public LocalTime getShiftStart() { return shiftStart; }
    public void setShiftStart(LocalTime t) { this.shiftStart = t == null ? null : t.truncatedTo(ChronoUnit.MINUTES); }
    public LocalTime getShiftEnd() { return shiftEnd; }
    public void setShiftEnd(LocalTime t) { this.shiftEnd = t == null ? null : t.truncatedTo(ChronoUnit.MINUTES); }

    /** @return هل الموظف بيشتغل في اليوم ده */
    public boolean worksOn(DayOfWeek d) { return workingDays[d.getValue() - 1]; }
    public void setWorksOn(DayOfWeek d, boolean works) { workingDays[d.getValue() - 1] = works; }
}
