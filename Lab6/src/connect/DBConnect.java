    package connect;

    import java.sql.Connection;
    import java.sql.DriverManager;
    import java.sql.SQLException;

    /**
     * Bài 1 – Lớp chịu trách nhiệm tạo kết nối tới SQL Server.
     * Các lớp Repository chỉ cần gọi DBConnect.getConnection().
     *
     * >>> SỬA USER / PASSWORD cho đúng với SQL Server trên máy bạn <<<
     */
    public class DBConnect {

        //  jdbc:sqlserver://  localhost:1433  ;databaseName=lab06_jdbc  ;encrypt=true;trustServerCertificate=true;
        //  └ loại CSDL ┘      └ máy : cổng ┘   └──── tên database ───┘   └ bỏ kiểm tra chứng chỉ SSL (môi trường học) ┘
        private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=lab06_jdbc;encrypt=true;trustServerCertificate=true;";
        private static final String USER = "sa";
        private static final String PASSWORD = "123456";    

        /**
         * TODO (DEMO Bài 1):
         *   1. return DriverManager.getConnection(URL, USER, PASSWORD);   (import java.sql.DriverManager)
         *   2. Không cần Class.forName(...): từ JDBC 4.0 driver tự nạp khi có file .jar trong classpath (thư mục lib/)
         *   Thử cố tình làm sai để SV thấy từng thông báo lỗi:
         *     - bỏ jar khỏi Build Path        -> No suitable driver found
         *     - sai PASSWORD                  -> Login failed for user 'sa'
         *     - sai databaseName              -> Cannot open database "..."
         *     - tắt TCP/IP hoặc sai cổng      -> The TCP/IP connection to the host localhost, port 1433 has failed
         */
        public static Connection getConnection() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối SQL Server: " + e.getMessage());
            e.printStackTrace();
        }
        return conn;
    }

        public static void main(String[] args) {
            try (Connection conn = getConnection()) {
                System.out.println("Kết nối thành công tới: " + conn.getCatalog());
                System.out.println("SQL Server: " + conn.getMetaData().getDatabaseProductVersion());
            } catch (SQLException e) {
                System.out.println("Kết nối thất bại: " + e.getMessage());
            }
        }
}
