import java.sql.Connection;
import java.sql.DriverManager;

public class Database {
    public static Connection connect() {
        try {
            
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection("jdbc:mysql://localhost:3306/ycf_bakers", "root", "root");
        } catch (Exception e) {
            System.out.println("Database Connection Failed: " + e.getMessage());
            return null;
        }
    }
}