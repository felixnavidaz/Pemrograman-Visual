package desain;

import java.sql.Connection;
import java.sql.DriverManager;

public final class Db {

    private Db() {
    }

    public static Connection getConnection() throws Exception {
        ensureMysqlDriver();
        String url = "jdbc:mysql://localhost:3306/db_login"
                + "?useSSL=false"
                + "&allowPublicKeyRetrieval=true"
                + "&serverTimezone=UTC";
        return DriverManager.getConnection(url, "root", "");
    }

    private static void ensureMysqlDriver() throws Exception {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return;
        } catch (ClassNotFoundException ignored) {
            // try legacy
        }
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new Exception("Driver MySQL belum ditemukan. Taruh mysql-connector-j*.jar di folder 'lib' project, lalu Clean and Build.", e);
        }
    }
}
