import java.sql.*;

public class TestDB {
    public static void main(String[] args) throws Exception {
        String url="jdbc:mysql://localhost:3306/express_station?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Shanghai";
        Connection conn=DriverManager.getConnection(url,"root","Yuanli0311");
        Statement stmt=conn.createStatement();
        ResultSet rs=stmt.executeQuery("SELECT * FROM packages");
        while(rs.next()){
            System.out.println(rs.getString("tracking_number")+" | "+rs.getString("phone")+" | "+rs.getString("status")+" | "+rs.getString("create_time"));
        }
        conn.close();
    }
}
