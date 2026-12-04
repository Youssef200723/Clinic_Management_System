package clinic.ds;

import clinic.model.Appointment;
import clinic.model.Status;
import java.time.LocalDateTime;

/**
 * طابور دكتور واحد في يوم واحد. كل يوم جديد = كائن جديد = الأرقام من 1.
 * بعد أي عملية، الـ Service لازم تحفظ الحجز اللي اتغير في الداتابيز.
 */
public class DailyDoctorQueue {
    private final QueueDS<Appointment> queue = new QueueDS<>();
    private Appointment current;        // اللي اتنادى أو جوه الكشف
    private int nextNumber = 1;         // رقم الدور اللي على التذكرة
    private int nextPosition = 1;       // ترتيب الوقوف الفعلي (للاسترجاع بعد القفل)

    /** حضر ودفع: ياخد رقم ويقف في الآخر. الـ Service تتأكد من الدفع الأول. */
    public int checkIn(Appointment a, LocalDateTime now) {
        if (a.getStatus() != Status.BOOKED) {
            throw new IllegalStateException("only BOOKED can check in: " + a.getStatus());
        }
        int number = nextNumber++;
        a.checkIn(number, now);
        addToEnd(a);
        return number;
    }

    /** الغايب رجع: بنفس رقمه، وفي آخر الطابور (بعد كل المستنيين). */
    public void returnSkipped(Appointment a, LocalDateTime now) {
        if (a.getStatus() != Status.SKIPPED) {
            throw new IllegalStateException("only SKIPPED can return: " + a.getStatus());
        }
        a.checkIn(a.getQueueNumber(), now);
        addToEnd(a);
    }

    private void addToEnd(Appointment a) {
        a.setQueuePosition(nextPosition++);
        queue.enqueue(a);
    }

    /** ينادي التالي. null لو الطابور فاضي. */
    public Appointment callNext() {
        if (current != null) {
            throw new IllegalStateException("finish or skip the current patient first");
        }
        if (!queue.isEmpty()) current = queue.dequeue();
        return current;
    }

    public void startCurrent(LocalDateTime now) {
        requireCurrent();
        current.startConsultation(now);
    }

    public void finishCurrent(LocalDateTime now) {
        requireCurrent();
        current.finishConsultation(now);
        current = null;
    }

    /** اتنادى وما ردش. */
    public void skipCurrent() {
        requireCurrent();
        current.skip();
        current = null;
    }

    /** إلغاء: يطلع من الطابور خالص. */
    public void cancel(Appointment a, LocalDateTime now) {
        a.cancel(now);                  // بترمي exception لو الكشف بدأ
        queue.remove(a);
        if (current == a) current = null;
    }

    /** بعد إعادة تشغيل البرنامج: ابعت كل حجوزات الدكتور ده في اليوم ده. */
    public void restore(DynamicArray<Appointment> today) {
        if (current != null || !queue.isEmpty() || nextNumber != 1) {
            throw new IllegalStateException("restore works on a new queue only");
        }
        DynamicArray<Appointment> waiting = new DynamicArray<>();
        for (int i = 0; i < today.size(); i++) {
            Appointment a = today.get(i);
            nextNumber = Math.max(nextNumber, a.getQueueNumber() + 1);
            nextPosition = Math.max(nextPosition, a.getQueuePosition() + 1);
            if (a.getStatus() == Status.IN_CONSULTATION) current = a;
            if (a.getStatus() == Status.CHECKED_IN) {
                waiting.add(a);
                // insertion sort بالـ queuePosition
                int j = waiting.size() - 1;
                while (j > 0 && waiting.get(j - 1).getQueuePosition() > a.getQueuePosition()) {
                    waiting.set(j, waiting.get(j - 1));
                    j--;
                }
                waiting.set(j, a);
            }
        }
        for (int i = 0; i < waiting.size(); i++) queue.enqueue(waiting.get(i));
    }

    private void requireCurrent() {
        if (current == null) throw new IllegalStateException("no current patient");
    }

    public Appointment getCurrent() { return current; }

    /** التالي من غير ما يتشال. null لو فاضي. */
    public Appointment peek() { return queue.isEmpty() ? null : queue.peek(); }

    public int waiting() { return queue.size(); }
}
