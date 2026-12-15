package clinic.db;

import clinic.ds.DynamicArray;
import java.math.BigDecimal;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** الاتصال وتنفيذ الـ SQL بس. محتاج مكتبة sqlite-jdbc في المشروع. */
public class DatabaseManager {

    /** بيحول صف من النتيجة لكائن. */
    public interface RowMapper<T> {
        T map(ResultSet row) throws SQLException;
    }

    private final String dbPath;
    private Connection connection;

    public DatabaseManager(AppConfig config) { this.dbPath = config.getDbPath(); }

    public void connect() throws SQLException {
        if (connection != null && !connection.isClosed()) return;
        connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (Statement s = connection.createStatement()) {
            s.execute("PRAGMA foreign_keys = ON");
        }
    }

    public void close() throws SQLException {
        if (connection != null) connection.close();
        connection = null;
    }

    public void createTablesIfMissing() throws SQLException { new DatabaseSchema(this).createTables(); }

    /** INSERT / UPDATE / DELETE. بترجع عدد الصفوف. */
    public int execute(String sql, Object... params) throws SQLException {
        try (PreparedStatement s = prepare(sql, params)) {
            return s.executeUpdate();
        }
    }

    /** INSERT وبترجع الـ id اللي الداتابيز ولدته. */
    public int insert(String sql, Object... params) throws SQLException {
        execute(sql, params);
        return query("SELECT last_insert_rowid()", row -> row.getInt(1)).get(0);
    }

    public <T> DynamicArray<T> query(String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        DynamicArray<T> out = new DynamicArray<>();
        try (PreparedStatement s = prepare(sql, params); ResultSet rows = s.executeQuery()) {
            while (rows.next()) out.add(mapper.map(rows));
        }
        return out;
    }

    /** يبدأ transaction: لحد commit أو rollback مفيش حاجة بتتحفظ. */
    public void begin() throws SQLException {
        if (connection == null) throw new SQLException("not connected");
        connection.setAutoCommit(false);
    }

    public void commit() throws SQLException {
        connection.commit();
        connection.setAutoCommit(true);
    }

    public void rollback() throws SQLException {
        connection.rollback();
        connection.setAutoCommit(true);
    }

    /** يضيف شخص جديد ويرجع الـ id الفريد اللي الداتابيز ولدته (من جدول persons). */
    public int insertPerson(String name, String phone) throws SQLException {
        return insert("INSERT INTO persons(name, phone) VALUES (?, ?)", name, phone);
    }

    /** رقم الدور الجاي لدكتور في يوم: بيبدأ من 1 لكل يوم جديد. */
    public int nextQueueNumber(int doctorId, String date) throws SQLException {
        return query("SELECT COALESCE(MAX(queue_number), 0) + 1 FROM appointments"
                + " WHERE doctor_id = ? AND date = ?", row -> row.getInt(1), doctorId, date).get(0);
    }

    /**
     * رقم قايمة الانتظار الجاي لدكتور في يوم. بيبدأ من 1 في اليوم الجديد.
     * بيعد كل الصفوف (حتى اللي اتشالت) فالرقم عمره ما بيتكرر في نفس اليوم.
     */
    public int nextWaitingNumber(int doctorId, String date) throws SQLException {
        return query("SELECT COALESCE(MAX(waiting_number), 0) + 1 FROM waiting_list"
                + " WHERE doctor_id = ? AND date = ?", row -> row.getInt(1), doctorId, date).get(0);
    }

    /**
     * يحول قيمة Java للشكل اللي بيتخزن في الداتابيز، عشان كل الـ Repositories تخزن بنفس الطريقة:
     * تاريخ "2026-12-08"، وقت "09:00"، تاريخ ووقت "2026-12-08T09:05" (من غير ثواني)،
     * enum باسمه، boolean 1/0، والفلوس BigDecimal بالقروش (200.50 تبقى 20050).
     */
    public static Object toSqlValue(Object v) {
        if (v instanceof LocalDate) return v.toString();
        if (v instanceof LocalTime) return ((LocalTime) v).truncatedTo(ChronoUnit.MINUTES).toString();
        if (v instanceof LocalDateTime) return ((LocalDateTime) v).truncatedTo(ChronoUnit.MINUTES).toString();
        if (v instanceof Enum) return ((Enum<?>) v).name();
        if (v instanceof Boolean) return ((Boolean) v) ? 1 : 0;
        if (v instanceof BigDecimal) return ((BigDecimal) v).movePointRight(2).longValueExact();
        return v;
    }

    /** عكس الفلوس: 20050 قرش -> 200.50. */
    public static BigDecimal toMoney(long piasters) { return BigDecimal.valueOf(piasters, 2); }

    private PreparedStatement prepare(String sql, Object[] params) throws SQLException {
        if (connection == null) throw new SQLException("not connected");
        PreparedStatement s = connection.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            Object v = toSqlValue(params[i]);
            if (v == null) s.setNull(i + 1, Types.NULL);
            else s.setObject(i + 1, v);
        }
        return s;
    }
}
