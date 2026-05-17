package util;
import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {
    // Sửa lại cho khớp với MySQL XAMPP của bạn
    private static final String URL = "jdbc:mysql://localhost:3306/quanlygacthi?useUnicode=true&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }
}