package clinic.model;

import java.time.LocalTime;

/** دكتور: موظف ليه تخصص. */
public class Doctor extends Employee {
    /** التخصص. */
    private String specialty;

    public Doctor() { super(); }

    public Doctor(int id, String name, String specialty, LocalTime shiftStart, LocalTime shiftEnd) {
        super(id, name, "DOCTOR", shiftStart, shiftEnd);
        this.specialty = specialty;
    }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    @Override
    public String toString() { return "Doctor#" + getId() + " " + getName() + " (" + specialty + ")"; }
}
