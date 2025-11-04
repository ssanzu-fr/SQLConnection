import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MyJDBC {
    public static void main(String[] args) {
        String url = "jdbc:mysql://127.0.0.1:3306/samplesql";
        String user = "root";
        String password = "password"; // change this to your actual MySQL password

        try {
            Connection connection = DriverManager.getConnection(url, user, password);
            System.out.println("✅ Connection successful!");

            connection.close();
        } catch (SQLException e) {
            System.out.println("❌ Connection failed!");
            e.printStackTrace();
        }
    }
}
