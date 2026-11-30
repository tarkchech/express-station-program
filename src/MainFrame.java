import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class MainFrame extends JFrame{
    private DefaultTableModel model;
    private JTable table;

    public MainFrame(){
        setTitle("Express Station Management System");
        setSize(800,500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        String[] columns={"ID","Tracking Number","Phone","Status","Storage Time"};
        model=new DefaultTableModel(columns,0);
        table=new JTable(model);
        add(new JScrollPane(table));
        loadData();
        setVisible(true);
    }
    private void loadData(){
        model.setRowCount(0);
        String url="jdbc:mysql://localhost:3306/express_station?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Shanghai";
        try(Connection conn=DriverManager.getConnection(url,"root","Yuanli0311");
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery("SELECT * FROM packages ORDER BY create_time DESC"))
        {
            while(rs.next()){
                model.addRow(new Object[]{
                   rs.getInt("id"), rs.getString("tracking_number"),rs.getString("phone"),rs.getString("status"),rs.getTimestamp("create_time")
                });
            }
        } catch(Exception e){
            JOptionPane.showMessageDialog(this,"Failed to connect to database: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }
    public static void main(String[] args){
        new MainFrame();
    }
}
