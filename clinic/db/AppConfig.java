package clinic.db;

public class AppConfig {
    private final String dbPath;

    public AppConfig() { this("clinic.db"); }

    public AppConfig(String dbPath) { this.dbPath = dbPath; }

    public String getDbPath() { return dbPath; }
}
