import java.sql.*;

public class DBUtil {
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:mysql://localhost:3306/friendsphere_db", "root", "");
    }
}
