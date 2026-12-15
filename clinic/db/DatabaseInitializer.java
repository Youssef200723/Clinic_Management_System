package clinic.db;

import java.sql.SQLException;

public class DatabaseInitializer {
    private final DatabaseManager db;

    public DatabaseInitializer(DatabaseManager db) { this.db = db; }

    /** connect وبعدين الجداول. لو الاتصال فشل ما يكملش. */
    public void initialize() throws SQLException {
        db.connect();
        db.createTablesIfMissing();
    }
}
