package system;
import java.sql.*;

public class Conn {
    public Connection c;  // <-- changed from 'con' to 'c' and made public
    public Statement s;

    public Conn() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            c = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/bankmanagementsystem?useSSL=false&allowPublicKeyRetrieval=true",
                "root",
                "Hpm@1234AB!"
            );
            s = c.createStatement();
            System.out.println("Database connection successful!");
        } catch (Exception e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }
    }
}