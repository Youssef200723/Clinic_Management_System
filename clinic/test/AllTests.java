package clinic.test;

import clinic.ds.*;
import clinic.model.*;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** اختبارات الـ Data Structures والـ model. كل سطر: النتيجة المتوقعة والفعلية. */
public class AllTests {
    private static int passed, failed;
    private static final LocalDate DAY = LocalDate.of(2026, 12, 8);      // يوم تلات
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 8, 9, 0);

    public static void main(String[] args) {
        run("DynamicArray", AllTests::dynamicArray);
        run("QueueDS", AllTests::queueDs);
        run("AppointmentLinkedList", AllTests::linkedList);
        run("ClinicMap / ClinicSet / QueueKey", AllTests::mapSetKey);
        run("BST (AVL)", AllTests::bst);
        run("Sorter", AllTests::sorter);
        run("Appointment", AllTests::appointment);
        run("DailyDoctorQueue", AllTests::dailyQueue);
        run("Doctor / Employee", AllTests::people);
        run("Attendance / Leave / Payment / Waiting", AllTests::records);
        System.out.println("\npassed=" + passed + " failed=" + failed);
    }

    private static void run(String name, Runnable test) {
        System.out.println("\n== " + name);
        try {
            test.run();
        } catch (Throwable e) {
            failed++;
            System.out.println("FAIL  crashed: " + e);
        }
    }

    private static void eq(String name, Object expected, Object actual) {
        boolean ok = expected == null ? actual == null : expected.equals(actual);
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name + " | expected=" + expected + " actual=" + actual);
    }

    private static void throwsError(String name, Runnable action) {
        boolean thrown = false;
        try { action.run(); } catch (RuntimeException e) { thrown = true; }
        eq(name, true, thrown);
    }

    private static Appointment appt(int id) {
        Appointment a = new Appointment(id, 1, DAY, LocalTime.of(9, 0).plusMinutes(id), Channel.CLINIC);
        a.setAppointmentId(id);
        return a;
    }

    private static Patient patient(int id) {
        Patient p = new Patient("p" + id, "000", 20, "-");
        p.setId(id);
        return p;
    }

    private static String ids(DynamicArray<Appointment> list) {
        String s = "";
        for (int i = 0; i < list.size(); i++) s += list.get(i).getAppointmentId();
        return s;
    }

    private static void dynamicArray() {
        DynamicArray<Integer> a = new DynamicArray<>();
        for (int i = 0; i < 25; i++) a.add(i);
        eq("resize", 25, a.size());
        eq("removeAt first", 0, a.removeAt(0));
        eq("shifted", 1, a.get(0));
        a.set(0, 100);
        eq("set", 100, a.get(0));
        throwsError("bad index", () -> a.get(24));
    }

    private static void queueDs() {
        QueueDS<String> q = new QueueDS<>();
        throwsError("dequeue empty", q::dequeue);
        q.enqueue("A"); q.enqueue("B"); q.enqueue("C");
        eq("remove rear", true, q.remove("C"));
        q.enqueue("D");
        eq("FIFO 1", "A", q.dequeue());
        eq("FIFO 2", "B", q.dequeue());
        eq("FIFO 3", "D", q.dequeue());
        eq("empty", true, q.isEmpty());
    }

    private static void linkedList() {
        AppointmentLinkedList l = new AppointmentLinkedList();
        l.addLast(appt(1)); l.addLast(appt(2));
        eq("size", 2, l.size());
        eq("findById", 2, l.findById(2).getAppointmentId());
        eq("not found", null, l.findById(9));
        eq("findByPatient", 1, l.findByPatient(1).size());
        eq("findByDoctorAndDate", 2, l.findByDoctorAndDate(1, DAY).size());
        eq("time conflict", true, l.hasDoctorConflict(1, DAY, LocalTime.of(9, 1)));
        eq("free time", false, l.hasDoctorConflict(1, DAY, LocalTime.of(12, 0)));
    }

    private static void mapSetKey() {
        ClinicMap<QueueKey, String> m = new ClinicMap<>();
        for (int i = 1; i <= 100; i++) m.put(new QueueKey(i, DAY), "v" + i);
        eq("size after resize", 100, m.size());
        eq("get with equal key", "v57", m.get(new QueueKey(57, DAY)));
        m.put(new QueueKey(57, DAY), "new");
        eq("update keeps size", 100, m.size());
        eq("remove", "new", m.remove(new QueueKey(57, DAY)));
        eq("removed", null, m.get(new QueueKey(57, DAY)));
        ClinicSet<String> s = new ClinicSet<>();
        eq("add", true, s.add("x"));
        eq("duplicate", false, s.add("x"));
        eq("set remove", true, s.remove("x"));
    }

    private static void bst() {
        BST<Patient> t = new BST<>();
        for (int i = 1; i <= 1000; i++) t.insert(patient(i));
        eq("size", 1000, t.size());
        eq("balanced", true, t.height() <= 14);
        eq("duplicate", false, t.insert(patient(5)));
        eq("search", 777, t.search(777).getId());
        eq("missing", null, t.search(5000));
        for (int i = 1; i <= 500; i++) t.delete(i);
        eq("size after delete", 500, t.size());
        DynamicArray<Patient> all = t.inOrder();
        boolean sorted = true;
        for (int i = 1; i < all.size(); i++) sorted &= all.get(i - 1).getId() < all.get(i).getId();
        eq("inOrder sorted", true, sorted);
    }

    private static void sorter() {
        AppointmentLinkedList l = new AppointmentLinkedList();
        for (int id : new int[] {3, 1, 2}) l.addLast(appt(id));
        l.findById(1).setDoctorId(2);
        l.findById(3).cancel(NOW);
        eq("by date and time", "123", ids(Sorter.sortByDate(l)));
        eq("by doctor", "231", ids(Sorter.sortByDoctor(l)));
        eq("by status", "123", ids(Sorter.sortByStatus(l)));
        eq("original unchanged", 3, l.iterate().next().getAppointmentId());
    }

    private static void appointment() {
        Appointment a = appt(1);
        throwsError("start before check in", () -> a.startConsultation(NOW));
        a.checkIn(1, NOW);
        a.startConsultation(NOW);
        throwsError("cancel during consultation", () -> a.cancel(NOW));
        a.finishConsultation(NOW.plusMinutes(10));
        eq("completed", Status.COMPLETED, a.getStatus());
        Appointment b = appt(2);
        b.cancel(NOW);
        eq("cancel time kept", NOW, b.getCancelledAt());
        eq("not active", false, b.isActive());
    }

    private static void dailyQueue() {
        DailyDoctorQueue q = new DailyDoctorQueue();
        Appointment a = appt(1), b = appt(2), c = appt(3), d = appt(4);
        q.checkIn(a, NOW); q.checkIn(b, NOW); q.checkIn(c, NOW); q.checkIn(d, NOW);
        q.cancel(d, NOW);
        eq("cancelled leaves queue", 3, q.waiting());
        q.callNext();
        q.skipCurrent();
        eq("next after skip", b, q.callNext());
        q.startCurrent(NOW);
        q.returnSkipped(a, NOW);
        q.finishCurrent(NOW);
        eq("C before returned A", c, q.callNext());
        q.startCurrent(NOW);

        DynamicArray<Appointment> today = new DynamicArray<>();
        today.add(a); today.add(b); today.add(c); today.add(d);
        DailyDoctorQueue restored = new DailyDoctorQueue();
        restored.restore(today);
        eq("restored current", c, restored.getCurrent());
        eq("restored waiting", a, restored.peek());
        eq("numbering continues", 5, restored.checkIn(appt(5), NOW));
        eq("new day starts at 1", 1, new DailyDoctorQueue().checkIn(appt(6), NOW));
    }

    private static void people() {
        ClinicSet<DayOfWeek> days = new ClinicSet<>();
        days.add(DayOfWeek.TUESDAY);
        Doctor doc = new Doctor("Dr", "1", "x", days, 2, new BigDecimal("200"));
        doc.setId(1);
        eq("works on Tuesday", true, doc.worksOn(DAY));
        eq("off on Wednesday", false, doc.worksOn(DAY.plusDays(1)));
        eq("available 09:00", true, doc.isAvailableAt(LocalTime.of(9, 0)));
        eq("not available 17:00", false, doc.isAvailableAt(LocalTime.of(17, 0)));
        DynamicArray<Appointment> bookings = new DynamicArray<>();
        bookings.add(appt(1));
        eq("remaining capacity", 1, doc.remainingCapacity(DAY, bookings));

        Employee r = new Employee("R", "1", "r", Employee.hash("secret"), Role.RECEPTIONIST);
        eq("right password", true, r.verifyPassword("secret"));
        eq("wrong password", false, r.verifyPassword("x"));
        eq("can book", true, r.canDo(Action.BOOK_APPOINTMENT));
        eq("cannot manage employees", false, r.canDo(Action.MANAGE_EMPLOYEES));
        r.setActive(false);
        eq("disabled account", false, r.verifyPassword("secret"));
    }

    private static void records() {
        AttendanceRecord late = new AttendanceRecord(1, NOW.plusMinutes(11), 8);
        eq("9:11 is late", 1, late.computeLate(LocalTime.of(9, 0), 10, true));
        eq("second login not late", 0, late.computeLate(LocalTime.of(9, 0), 10, false));
        late.closeIfShiftComplete(NOW.plusDays(1));
        eq("auto close time", NOW.plusMinutes(11).plusHours(8), late.getLogoutTime());

        LeaveRequest leave = new LeaveRequest(1, DAY, DAY.plusDays(2));
        eq("not approved", false, leave.covers(DAY));
        leave.approve(1);
        eq("approved covers end day", true, leave.covers(DAY.plusDays(2)));
        throwsError("reversed leave dates", () -> new LeaveRequest(1, DAY, DAY.minusDays(1)));

        Payment due = new Payment(1, new BigDecimal("200"), PaymentType.REFUND_DUE, NOW, 1, "-");
        Payment refund = due.markRefunded(NOW.plusDays(1), 1);
        eq("new refund record", PaymentType.REFUND, refund.getType());
        eq("old record unchanged", PaymentType.REFUND_DUE, due.getType());

        WaitingListEntry w = new WaitingListEntry(1, 1, DAY, NOW);
        eq("waiting by default", WaitingStatus.WAITING, w.getStatus());
        Patient p = patient(1);
        eq("patient active", true, p.isActive());
    }
}
