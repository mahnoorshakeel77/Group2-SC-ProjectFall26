package hmteams.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a fresh JDBC connection for each database operation. */
public final class DatabaseConnection {
    private static final String URL = System.getProperty("hmteams.db.url", env("HM_TEAMS_DB_URL", "jdbc:mysql://localhost:3306/hm_teams?useSSL=false&connectTimeout=5000&socketTimeout=60000"));
    private static final String USER = System.getProperty("hmteams.db.user", env("HM_TEAMS_DB_USER", "root"));
    private static final String PASSWORD = System.getProperty("hmteams.db.password", env("HM_TEAMS_DB_PASSWORD", ""));
    private DatabaseConnection() { }
    private static String env(String key,String fallback){String value=System.getenv(key);return value==null?fallback:value;}
    public static Connection getConnection() throws SQLException {
        try { Class.forName("com.mysql.cj.jdbc.Driver"); }
        catch (ClassNotFoundException e) { throw new SQLException("MySQL JDBC driver was not found. Keep mysql-connector-j in the lib folder.", e); }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
