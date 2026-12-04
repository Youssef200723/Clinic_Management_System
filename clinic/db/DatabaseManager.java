package clinic.db;

import clinic.ds.DynamicArray;
import java.sql.*;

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

    private PreparedStatement prepare(String sql, Object[] params) throws SQLException {
        if (connection == null) throw new SQLException("not connected");
        PreparedStatement s = connection.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) s.setObject(i + 1, params[i]);
        return s;
    }
}
