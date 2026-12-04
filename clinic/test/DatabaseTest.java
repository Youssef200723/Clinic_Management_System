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

        String patient = "INSERT INTO patients(name, phone, age) VALUES (?, ?, ?)";
        int p1 = db.insert(patient, "Test A", "000", 30);
        int p2 = db.insert(patient, "Test B", "000", 40);
        check(p1 == 1 && p2 == 2, "ids generated, same phone allowed");

        int doc = db.insert("INSERT INTO doctors(name, phone, specialty, available_from, available_to,"
                + " daily_capacity, fee_piasters) VALUES ('Dr','1','x','09:00','17:00',5,20000)");

        String book = "INSERT INTO appointments(patient_id, doctor_id, date, time, channel, status)"
                + " VALUES (?, ?, '2026-12-08', ?, 'PHONE', 'BOOKED')";
        int a1 = db.insert(book, p1, doc, "10:00");
        rejects("same patient, doctor and day", book, p1, doc, "11:00");
        rejects("doctor time conflict", book, p2, doc, "10:00");
        rejects("unknown patient", book, 999, doc, "12:00");

        db.execute("UPDATE appointments SET status = 'CANCELLED' WHERE appointment_id = ?", a1);
        check(db.insert(book, p1, doc, "10:00") > a1, "rebook after cancel");
        rejects("delete appointment", "DELETE FROM appointments");

        int count = db.query("SELECT COUNT(*) FROM appointments", r -> r.getInt(1)).get(0);
        check(count == 2, "history kept");

        db.close();
        System.out.println("passed=" + passed + " failed=" + failed);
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
