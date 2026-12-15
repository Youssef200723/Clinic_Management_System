package clinic.test;

import clinic.db.DatabaseManager;
import clinic.model.Status;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** اختبار تحويل القيم للداتابيز. مش محتاج مكتبة SQLite. */
public class SqlValueTest {
    private static int passed, failed;

    public static void main(String[] args) {
        eq("date", "2026-12-08", DatabaseManager.toSqlValue(LocalDate.of(2026, 12, 8)));
        eq("time", "09:00", DatabaseManager.toSqlValue(LocalTime.of(9, 0)));
        eq("time with seconds", "09:05", DatabaseManager.toSqlValue(LocalTime.of(9, 5, 33)));
        eq("date time", "2026-12-08T09:05", DatabaseManager.toSqlValue(LocalDateTime.of(2026, 12, 8, 9, 5, 33)));
        eq("date time on the minute", "2026-12-08T09:00", DatabaseManager.toSqlValue(LocalDateTime.of(2026, 12, 8, 9, 0)));
        eq("enum", "BOOKED", DatabaseManager.toSqlValue(Status.BOOKED));
        eq("true", 1, DatabaseManager.toSqlValue(true));
        eq("false", 0, DatabaseManager.toSqlValue(false));
        eq("money 200.50", 20050L, DatabaseManager.toSqlValue(new BigDecimal("200.50")));
        eq("money 200", 20000L, DatabaseManager.toSqlValue(new BigDecimal("200")));
        eq("null", null, DatabaseManager.toSqlValue(null));
        eq("int unchanged", 7, DatabaseManager.toSqlValue(7));
        eq("string unchanged", "x", DatabaseManager.toSqlValue("x"));
        eq("piasters back to money", new BigDecimal("200.50"), DatabaseManager.toMoney(20050));
        boolean thrown = false;
        try { DatabaseManager.toSqlValue(new BigDecimal("200.505")); } catch (ArithmeticException e) { thrown = true; }
        eq("fraction of a piaster is rejected", true, thrown);
        System.out.println("passed=" + passed + " failed=" + failed);
    }

    private static void eq(String name, Object expected, Object actual) {
        boolean ok = expected == null ? actual == null : expected.equals(actual);
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name + " | expected=" + expected + " actual=" + actual);
    }
}
