package clinic.test;

import clinic.db.AppConfig;
import clinic.db.DatabaseInitializer;
import clinic.db.DatabaseManager;
import java.sql.SQLException;

/** اختبار الداتابيز على ملف في الذاكرة، فمش بيلمس clinic.db. */
public class DatabaseTest {
    private static int passed, failed;
    private static DatabaseManager db;

    public static void main(String[] args) throws SQLException {
        db = new DatabaseManager(new AppConfig(":memory:"));
        DatabaseInitializer init = new DatabaseInitializer(db);
        init.initialize();
        init.initialize();   // تاني مرة لازم تعدي من غير مشاكل

        // ---------- id فريد لكل شخص ----------
        int p1 = newPatient("Test A", "000", 30);
        int p2 = newPatient("Test B", "000", 40);   // نفس التليفون مسموح
        int doc = newDoctor("Dr", "111");
        int emp = newEmployee("Emp", "222", "owner1");
        check(p1 != p2 && p1 != doc && p1 != emp && p2 != doc && p2 != emp && doc != emp,
                "every person gets a unique id (patient/doctor/employee) -> " + p1 + "," + p2 + "," + doc + "," + emp);
        int p3 = newPatient("Test C", "333", 25);
        db.execute("DELETE FROM patients WHERE id = ?", p3);
        db.execute("DELETE FROM persons WHERE id = ?", p3);
        check(newPatient("Test D", "444", 20) > p3, "deleted id is never reused");
        rejects("patient without a person row", "INSERT INTO patients(id, age) VALUES (999, 20)");
        rejects("duplicate username (any case)", "INSERT INTO employees(id, username, password_hash, role)"
                + " VALUES (" + newPlainPerson("X", "1") + ", 'OWNER1', 'h', 'OWNER')");

        // ---------- الحجز ----------
        String book = "INSERT INTO appointments(patient_id, doctor_id, date, time, channel, status)"
                + " VALUES (?, ?, ?, ?, 'PHONE', 'BOOKED')";
        int a1 = db.insert(book, p1, doc, "2026-12-08", "10:00");
        rejects("same patient, doctor and day", book, p1, doc, "2026-12-08", "11:00");
        rejects("unknown patient", book, 999, doc, "2026-12-08", "12:00");
        db.execute("UPDATE appointments SET status = 'CANCELLED', cancelled_at = '2026-12-08T08:00' WHERE appointment_id = ?", a1);
        check(db.insert(book, p1, doc, "2026-12-08", "10:00") > a1, "rebook after cancel");
        rejects("delete appointment", "DELETE FROM appointments");

        // ---------- رقم الدور: بيبدأ من 1 كل يوم ----------
        String setNo = "UPDATE appointments SET queue_number = ?, status = 'CHECKED_IN', check_in_time = '2026-12-08T09:30'"
                + " WHERE appointment_id = ?";
        int b2 = db.insert(book, p2, doc, "2026-12-08", "10:30");
        int active1 = db.query("SELECT appointment_id FROM appointments WHERE patient_id = ? AND status = 'BOOKED'",
                r -> r.getInt(1), p1).get(0);

        check(db.nextQueueNumber(doc, "2026-12-08") == 1, "day 1: first number is 1");
        db.execute(setNo, 1, active1);
        check(db.nextQueueNumber(doc, "2026-12-08") == 2, "day 1: second number is 2");
        rejects("same queue number twice on the same day", setNo, 1, b2);
        db.execute(setNo, 2, b2);

        int d2 = db.insert(book, p1, doc, "2026-12-09", "10:00");
        check(db.nextQueueNumber(doc, "2026-12-09") == 1, "new day: numbering restarts at 1");
        db.execute(setNo, 1, d2);
        check(db.nextQueueNumber(doc, "2026-12-08") == 3, "old day keeps its own count");
        int doc2 = newDoctor("Dr2", "555");
        check(db.nextQueueNumber(doc2, "2026-12-08") == 1, "each doctor has his own queue");

        // ---------- قايمة الانتظار: FIFO بالرقم مش بالوقت ----------
        int w1 = newPatient("W1", "1", 20), w2 = newPatient("W2", "2", 20), w3 = newPatient("W3", "3", 20);
        String addWait = "INSERT INTO waiting_list(patient_id, doctor_id, date, waiting_number, registered_at)"
                + " VALUES (?, ?, ?, ?, ?)";
        String firstWaiting = "SELECT patient_id FROM waiting_list WHERE doctor_id = ? AND date = ?"
                + " AND status = 'WAITING' ORDER BY waiting_number LIMIT 1";
        check(db.nextWaitingNumber(doc, "2026-12-08") == 1, "waiting: first number is 1");
        db.execute(addWait, w1, doc, "2026-12-08", 1, "2026-12-08T10:15");
        db.execute(addWait, w2, doc, "2026-12-08", db.nextWaitingNumber(doc, "2026-12-08"), "2026-12-08T10:15");
        db.execute(addWait, w3, doc, "2026-12-08", db.nextWaitingNumber(doc, "2026-12-08"), "2026-12-08T09:00");
        check(db.nextWaitingNumber(doc, "2026-12-08") == 4, "waiting: numbers 1,2,3 then next is 4");
        check(db.query(firstWaiting, r -> r.getInt(1), doc, "2026-12-08").get(0) == w1,
                "waiting: first in is first out, even with the same or an earlier time");
        rejects("same waiting number twice", addWait, newPatient("W4", "4", 20), doc, "2026-12-08", 2, "x");
        rejects("same patient waiting twice", addWait, w1, doc, "2026-12-08", 9, "x");
        db.execute("UPDATE waiting_list SET status = 'DECLINED' WHERE patient_id = ?", w1);
        check(db.query(firstWaiting, r -> r.getInt(1), doc, "2026-12-08").get(0) == w2, "waiting: next one after a decline");
        check(db.nextWaitingNumber(doc, "2026-12-08") == 4, "waiting: removed numbers are not reused");
        check(db.nextWaitingNumber(doc, "2026-12-09") == 1, "waiting: new day restarts at 1");
        check(db.nextWaitingNumber(doc2, "2026-12-08") == 1, "waiting: each doctor has his own list");

        int count = db.query("SELECT COUNT(*) FROM appointments", r -> r.getInt(1)).get(0);
        check(count == 4, "history kept");

        // ---------- سلامة البيانات ----------
        String bookOn = "INSERT INTO appointments(patient_id, doctor_id, date, time, channel, status)"
                + " VALUES (?, ?, ?, ?, 'CLINIC', 'BOOKED')";
        rejects("bad date format", bookOn, p2, doc2, "8/12/2026", "10:00");
        rejects("bad time format", bookOn, p2, doc2, "2026-12-08", "10am");
        rejects("BOOKED with a queue number", "INSERT INTO appointments(patient_id, doctor_id, date, time,"
                + " channel, status, queue_number) VALUES (?, ?, '2026-12-10', '10:00', 'CLINIC', 'BOOKED', 5)", p2, doc2);
        rejects("CHECKED_IN without a queue number", "INSERT INTO appointments(patient_id, doctor_id, date, time,"
                + " channel, status) VALUES (?, ?, '2026-12-11', '10:00', 'CLINIC', 'CHECKED_IN')", p2, doc2);

        int cap1 = newDoctorCap("Dr Cap", "6", 1);
        int c1 = db.insert(bookOn, w1, cap1, "2026-12-08", "10:00");
        rejects("booking beyond daily capacity", bookOn, w2, cap1, "2026-12-08", "11:00");
        db.execute("UPDATE appointments SET status = 'CANCELLED', cancelled_at = '2026-12-08T09:00'"
                + " WHERE appointment_id = ?", c1);
        int c2 = db.insert(bookOn, w2, cap1, "2026-12-08", "11:00");
        check(c2 > c1, "cancelled booking frees the capacity");
        rejects("cancel without cancelled_at", "UPDATE appointments SET status = 'CANCELLED' WHERE appointment_id = ?", c2);

        String pay = "INSERT INTO payments(appointment_id, amount_piasters, type, at, by_employee)"
                + " VALUES (?, ?, ?, '2026-12-08T09:00', ?)";
        db.insert(pay, c1, 20000, "PAYMENT", emp);
        db.insert(pay, c1, 20000, "REFUND_DUE", emp);
        rejects("refund more than paid", pay, c1, 20001, "REFUND", emp);
        db.insert(pay, c1, 20000, "REFUND", emp);
        rejects("a second refund over the paid total", pay, c1, 1, "REFUND", emp);
        rejects("zero payment", pay, c1, 0, "PAYMENT", emp);
        rejects("change a payment amount", "UPDATE payments SET amount_piasters = 1");
        rejects("delete a payment", "DELETE FROM payments");

        rejects("a patient who is also a doctor", "INSERT INTO patients(id, age) VALUES (?, 30)", doc);

        String att = "INSERT INTO attendance_records(employee_id, login_time, logout_time, shift_hours, status)"
                + " VALUES (?, ?, ?, 8, ?)";
        rejects("logout before login", att, emp, "2026-12-08T09:00", "2026-12-08T08:00", "CLOSED");
        rejects("OPEN record with a logout time", att, emp, "2026-12-08T09:00", "2026-12-08T17:00", "OPEN");
        rejects("CLOSED record without a logout time", att, emp, "2026-12-08T09:00", null, "CLOSED");
        db.execute(att, emp, "2026-12-08T09:00", null, "OPEN");
        rejects("second open record for one employee", att, emp, "2026-12-09T09:00", null, "OPEN");

        rejects("approved leave without an approver", "INSERT INTO leave_requests(employee_id, from_date,"
                + " to_date, approved) VALUES (?, '2026-12-10', '2026-12-12', 1)", emp);
        check(db.query("SELECT grace_minutes FROM clinic_settings", r -> r.getInt(1)).get(0) == 10, "default settings row exists");
        rejects("delete the settings row", "DELETE FROM clinic_settings");
        rejects("second settings row", "INSERT INTO clinic_settings VALUES (2, 5, 8, '09:00')");

        // ---------- الوقت للتقارير بس: الدور بترتيب الحضور ----------
        int wk = newDoctor("Walk", "9");
        int x1 = db.insert(bookOn, w1, wk, "2026-12-14", "10:15");
        int x2 = db.insert(bookOn, w2, wk, "2026-12-14", "10:15");
        check(x2 > x1, "two patients at the same date and minute are both accepted");
        String arrive = "UPDATE appointments SET queue_number = ?, status = 'CHECKED_IN',"
                + " check_in_time = '2026-12-14T10:15' WHERE appointment_id = ?";
        db.execute(arrive, db.nextQueueNumber(wk, "2026-12-14"), x1);
        db.execute(arrive, db.nextQueueNumber(wk, "2026-12-14"), x2);
        String numberOf = "SELECT queue_number FROM appointments WHERE appointment_id = ?";
        check(db.query(numberOf, r -> r.getInt(1), x1).get(0) == 1, "first to arrive gets number 1");
        check(db.query(numberOf, r -> r.getInt(1), x2).get(0) == 2, "second to arrive gets number 2");

        db.close();
        System.out.println("passed=" + passed + " failed=" + failed);
    }

    private static int newPlainPerson(String name, String phone) throws SQLException {
        return db.insertPerson(name, phone);
    }

    /** شخص + صف المريض مع بعض: يا الاتنين يتحفظوا يا ولا واحد. */
    private static int newPatient(String name, String phone, int age) throws SQLException {
        db.begin();
        try {
            int id = db.insertPerson(name, phone);
            db.execute("INSERT INTO patients(id, age) VALUES (?, ?)", id, age);
            db.commit();
            return id;
        } catch (SQLException e) {
            db.rollback();
            throw e;
        }
    }

    private static int newDoctor(String name, String phone) throws SQLException {
        db.begin();
        try {
            int id = db.insertPerson(name, phone);
            db.execute("INSERT INTO doctors(id, specialty, available_from, available_to, daily_capacity,"
                    + " fee_piasters) VALUES (?, 'x', '09:00', '17:00', 5, 20000)", id);
            db.commit();
            return id;
        } catch (SQLException e) {
            db.rollback();
            throw e;
        }
    }

    private static int newDoctorCap(String name, String phone, int capacity) throws SQLException {
        int id = newDoctor(name, phone);
        db.execute("UPDATE doctors SET daily_capacity = ? WHERE id = ?", capacity, id);
        return id;
    }

    private static int newEmployee(String name, String phone, String username) throws SQLException {
        db.begin();
        try {
            int id = db.insertPerson(name, phone);
            db.execute("INSERT INTO employees(id, username, password_hash, role) VALUES (?, ?, 'h', 'OWNER')",
                    id, username);
            db.commit();
            return id;
        } catch (SQLException e) {
            db.rollback();
            throw e;
        }
    }

    private static void check(boolean ok, String name) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
    }

    private static void rejects(String name, String sql, Object... params) {
        try {
            db.execute(sql, params);
            check(false, "rejects " + name);
        } catch (SQLException e) {
            check(true, "rejects " + name);
        }
    }
}
