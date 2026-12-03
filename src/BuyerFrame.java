import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BuyerFrame extends JFrame{
    private DefaultTableModel model;
    private String currentPhone;

    private static final String url="jdbc:mysql://localhost:3306/express_station?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Shanghai";
    private static final String username="root";
    private static final String password="Yuanli0311";

    public BuyerFrame(String phone){
        this.currentPhone=phone;
        setTitle("Express Station - Buyer Package Query - "+phone);
        setSize(600,400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns={"Tracking Number", "Status","Inbound Time"};
        model=new DefaultTableModel(columns,0);
        JTable table=new JTable(model);
        add(new JScrollPane(table),BorderLayout.CENTER);

        JPanel bottomPanel=new JPanel();
        JButton refreshButton=new JButton("Refresh");
        JButton exitButton=new JButton("Exit");
        bottomPanel.add(refreshButton);
        bottomPanel.add(exitButton);
        add(bottomPanel,BorderLayout.SOUTH);

        refreshButton.addActionListener(e->loadBuyerData());
        exitButton.addActionListener(e-> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });

        loadBuyerData();
    }

    private void loadBuyerData(){
        model.setRowCount(0);
        String sql="SELECT tracking_number, status, create_time FROM packages WHERE phone =? AND status IN ('stored','picked up')";
        try(Connection conn=DriverManager.getConnection(url,username,password);
            PreparedStatement ps=conn.prepareStatement(sql);){
            ps.setString(1,currentPhone);
            ResultSet rs=ps.executeQuery();
            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getString("tracking_number"),
                        rs.getString("status"),
                        rs.getString("create_time")
                });
            }
            if(model.getRowCount()==0){
                JOptionPane.showMessageDialog(this,"No inbound packages found!","Error",JOptionPane.ERROR_MESSAGE);
            }
        } catch(Exception ex){
            JOptionPane.showMessageDialog(this,"Failed to query! "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }
}
