package clinic.model;

import clinic.ds.AppointmentLinkedList;
import java.time.LocalDate;

/** مريض. */
public class Patient extends Person {
    /** تاريخ الميلاد (yyyy-MM-dd). */
    private int age;
    /** تاريخ المريض: مواعيده السابقة والجاية، في LinkedList بتاعتك. */
    private AppointmentLinkedList history = new AppointmentLinkedList();

    public Patient() { super(); }

    public Patient(int id, String name, int birthDate) {
        super(id, name);
        this.age = birthDate;
    }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public AppointmentLinkedList getHistory() { return history; }

    @Override
    public String toString() { return "Patient#" + getId() + " " + getName() + " (" + age + ")"; }
}
