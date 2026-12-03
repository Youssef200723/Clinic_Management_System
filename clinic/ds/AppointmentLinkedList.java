package clinic.ds;

import clinic.model.Appointment;

/**
 * Singly linked list of appointments. Replaces java.util.LinkedList.
 * Assumes Appointment has getId() and getPatientId().
 */
public class AppointmentLinkedList {

    /** Node of the list. */
    static class Node {
        Appointment data;
        Node next;
        Node(Appointment data) { this.data = data; }
    }

    Node head;
    private int size;

    /** Creates an empty list. */
    public AppointmentLinkedList() {
        head = null;
        size = 0;
    }

    /**
     * Adds at the end.
     * @param a appointment to add
     */
    public void add(Appointment a) {
        Node node = new Node(a);
        if (head == null) {
            head = node;
        } else {
            Node cur = head;
            while (cur.next != null) {
                cur = cur.next;
            }
            cur.next = node;
        }
        size++;
    }

    /**
     * Removes the appointment with the given id.
     * @param id appointment id
     * @return true if found and removed
     */
    public boolean remove(int id) {
        if (head == null) return false;

        // حالة الحذف من الرأس
        if (head.data.getId() == id) {
            head = head.next;
            size--;
            return true;
        }

        Node prev = head;
        Node cur = head.next;

        while (cur != null) {
            if (cur.data.getId() == id) {
                prev.next = cur.next;
                size--;
                return true;
            }
            prev = cur;
            cur = cur.next;
        }
        return false;
    }

    /**
     * @param id appointment id
     * @return the appointment, or null if absent
     */
    public Appointment findById(int id) {
        Node cur = head;
        while (cur != null) {
            if (cur.data.getId() == id) {
                return cur.data;
            }
            cur = cur.next;
        }
        return null;
    }

    /**
     * @param patientId patient id
     * @return all appointments of that patient
     */
    public DynamicArray<Appointment> findByPatient(int patientId) {
        DynamicArray<Appointment> result = new DynamicArray<>();
        Node cur = head;
        while (cur != null) {
            if (cur.data.getPatientId() == patientId) {
                result.add(cur.data);
            }
            cur = cur.next;
        }
        return result;
    }

    /** @return number of appointments. */
    public int size() {
        return size;
    }

    /**
     * @return iterator from head to tail.
     */
    public MyIterator<Appointment> iterator() {
        return new MyIterator<Appointment>() {
            private Node current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public Appointment next() {
                if (!hasNext()) {
                    throw new RuntimeException("no more elements");
                }
                Appointment value = current.data;
                current = current.next;
                return value;
            }
        };
    }
}