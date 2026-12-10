package connect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Kết nối tới CSDL lab06_jdbc (Lab 7 dùng chung database với Lab 6).
 * >>> SỬA USER / PASSWORD cho đúng với SQL Server trên máy bạn <<<
 * (hoặc ghi đè khi chạy: -Ddb.user=... -Ddb.password=... -Ddb.url=...)
 */
public class DBConnect {
    
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=lab06_jdbc;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASSWORD = "123456";    

    

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Bài 1: chạy file này để kiểm tra kết nối. */
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Kết nối thành công tới database: " + conn.getCatalog());
        } catch (SQLException e) {
            System.out.println("Kết nối thất bại: " + e.getMessage());
        }
    }
}
