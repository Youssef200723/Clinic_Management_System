package clinic.ds;

import clinic.model.Appointment;

/** One doctor's queue for one day, with the running turn number. */
public class DailyDoctorQueue {
    private int nextNumber;
    private QueueDS<Appointment> queue;

    /** Creates an empty queue starting at number 1. */
    public DailyDoctorQueue() {
        nextNumber = 1;
        queue = new QueueDS<>();
    }

    /**
     * Adds an appointment and gives it the next turn number.
     * @param a appointment
     * @return the turn number assigned
     */
    public int issueNumber(Appointment a) {
        int n = nextNumber++;
        queue.enqueue(a);
        return n;
    }

    /** @return the next appointment to serve (removed). */
    public Appointment callNext() {
        return queue.dequeue();
    }

    /** @return the next appointment without removing. */
    public Appointment peek() {
        return queue.peek();
    }

    /** @return number waiting. */
    public int waiting() {
        return queue.size();
    }
}