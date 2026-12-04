package clinic.ds;

import clinic.model.Appointment;
import java.time.LocalDate;
import java.time.LocalTime;

/** Singly linked list of appointments. مفيش remove: الحجوزات ما بتتمسحش (D26). */
public class AppointmentLinkedList {

    static class Node {
        Appointment data;
        Node next;
        Node(Appointment data) { this.data = data; }
    }

    Node head;
    Node tail;
    private int size;

    /** يضيف في الآخر في O(1). */
    public void addLast(Appointment a) {
        if (a == null) throw new IllegalArgumentException("appointment is null");
        Node node = new Node(a);
        if (head == null) head = node;
        else tail.next = node;
        tail = node;
        size++;
    }

    public Appointment findById(int id) {
        for (Node c = head; c != null; c = c.next) {
            if (c.data.getAppointmentId() == id) return c.data;
        }
        return null;
    }

    public DynamicArray<Appointment> findByPatient(int patientId) {
        DynamicArray<Appointment> result = new DynamicArray<>();
        for (Node c = head; c != null; c = c.next) {
            if (c.data.getPatientId() == patientId) result.add(c.data);
        }
        return result;
    }

    public DynamicArray<Appointment> findByDoctorAndDate(int doctorId, LocalDate date) {
        DynamicArray<Appointment> result = new DynamicArray<>();
        for (Node c = head; c != null; c = c.next) {
            if (c.data.getDoctorId() == doctorId && c.data.getDate().equals(date)) result.add(c.data);
        }
        return result;
    }

    /** هل الدكتور عنده حجز فعال (مش ملغي) في نفس التاريخ والوقت. */
    public boolean hasDoctorConflict(int doctorId, LocalDate date, LocalTime time) {
        for (Node c = head; c != null; c = c.next) {
            Appointment a = c.data;
            if (a.isActive() && a.getDoctorId() == doctorId
                    && a.getDate().equals(date) && a.getTime().equals(Appointment.toMinute(time))) {
                return true;
            }
        }
        return false;
    }

    public int size() { return size; }

    public MyIterator<Appointment> iterate() {
        return new MyIterator<Appointment>() {
            private Node current = head;

            @Override
            public boolean hasNext() { return current != null; }

            @Override
            public Appointment next() {
                if (!hasNext()) throw new RuntimeException("no more elements");
                Appointment value = current.data;
                current = current.next;
                return value;
            }
        };
    }
}
