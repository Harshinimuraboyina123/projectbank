import java.sql.*;

public class QueryTest {
    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/bankmanagementsystem?useSSL=false&allowPublicKeyRetrieval=true",
                "root",
                "Hpm@1234AB!"
            );

            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM login");

            System.out.println("Data from login table:");
            while (rs.next()) {
                System.out.println(
                    "FormNo: " + rs.getString("formno") +
                    ", CardNumber: " + rs.getString("cardnumber") +
                    ", PIN: " + rs.getString("pin")
                );
            }

            con.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
