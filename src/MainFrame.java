import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.awt.*;

public class MainFrame extends JFrame{
    private DefaultTableModel model;
    private JTable table;
    private JTextField trackingField;
    private JTextField phoneField;

    private static final String url="jdbc:mysql://localhost:3306/express_station?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Shanghai";
    private static final String username="root";
    private static final String password="Yuanli0311";

    public MainFrame(){
        setTitle("Express Station Management System");
        setSize(1200,675);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel topPanel=new JPanel(new FlowLayout(FlowLayout.LEFT));
        trackingField=new JTextField(15);
        phoneField=new JTextField(12);
        JButton inButton=new JButton("Inbound");
        JButton outButton=new JButton("Outbound");
        topPanel.add(new JLabel("Tracking Number: "));
        topPanel.add(trackingField);
        topPanel.add(new JLabel("Phone Number: "));
        topPanel.add(phoneField);
        topPanel.add(inButton);
        topPanel.add(outButton);
        add(topPanel,BorderLayout.NORTH);

        String[] columns={"Tracking Number","Phone","Status","Inbound Time","Outbound Time"};
        model=new DefaultTableModel(columns,0);
        table=new JTable(model);
        add(new JScrollPane(table),BorderLayout.CENTER);

        inButton.addActionListener(e -> doInBound());
        outButton.addActionListener(e -> doOutBound());
        loadData();
        setVisible(true);
    }

    private void doInBound(){
        String tracking=trackingField.getText().trim();
        String phone=phoneField.getText().trim();
        if(tracking.isEmpty()){
            JOptionPane.showMessageDialog(this,"Please enter a tracking number!");
            return;
        }
        String sql="INSERT INTO packages (tracking_number, phone) VALUES (?,?)";
        try(Connection conn=DriverManager.getConnection(url,username,password);
            PreparedStatement ps =conn.prepareStatement(sql)){
            ps.setString(1,tracking);
            ps.setString(2,phone);
            ps.executeUpdate();
            trackingField.setText("");
            phoneField.setText("");
            loadData();
            JOptionPane.showMessageDialog(this,"Successfully inserted packages!");
        }catch(SQLIntegrityConstraintViolationException dup){
            JOptionPane.showMessageDialog(this,"This tracking number already exists! Please don't duplicate it for storage!","Warning",JOptionPane.WARNING_MESSAGE);
        }catch(Exception e){
            JOptionPane.showMessageDialog(this,"Failed to insert the package: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doOutBound(){
        int selectedRow=table.getSelectedRow();
        if(selectedRow==-1){
            JOptionPane.showMessageDialog(this,"Please select a package to be outbound in the table!","Warning",JOptionPane.WARNING_MESSAGE);
            return;
        }
        String trackingNumber=(String)model.getValueAt(selectedRow,0);
        String currentStatus=(String)model.getValueAt(selectedRow,2);

        if("picked up".equals(currentStatus)){
            JOptionPane.showMessageDialog(this,"The selected package has already been picked up. Please try another one!","Warning",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql="UPDATE packages SET status = 'picked up',outbound_time=NOW() WHERE tracking_number =?";
        try(Connection conn=DriverManager.getConnection(url,username,password);
            PreparedStatement ps=conn.prepareStatement(sql);){
            ps.setString(1,trackingNumber);
            int affectedRows=ps.executeUpdate();

            if(affectedRows>0){
                JOptionPane.showMessageDialog(this,"Successfully take out the package!");
                loadData();
            } else{
                JOptionPane.showMessageDialog(this,"Failed to take out the package: didn't match the input tracking number!","Error",JOptionPane.ERROR_MESSAGE);
            }
        }catch(Exception ex){
            JOptionPane.showMessageDialog(this,"Failed to operate the database: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData(){
        model.setRowCount(0);
        try(Connection conn=DriverManager.getConnection(url,username,password);
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery("SELECT * FROM packages ORDER BY create_time DESC"))
        {
            while(rs.next()){
                model.addRow(new Object[]{
                   rs.getString("tracking_number"),rs.getString("phone"),rs.getString("status"),rs.getTimestamp("create_time"),rs.getTimestamp("outbound_time")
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