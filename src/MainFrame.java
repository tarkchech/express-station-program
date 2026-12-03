import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.awt.*;

public class MainFrame extends JFrame{
    private DefaultTableModel model;
    private JTable table;
    private JLabel statusLabel;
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

        JMenuBar menuBar=new JMenuBar();
        JMenu queryMenu=new JMenu("Query");
        JMenu toolsMenu=new JMenu("Tools");
        JMenuItem refreshItem=new JMenuItem("Refresh table");
        JMenuItem searchByPhoneItem=new JMenuItem("Search By Phone Number");
        JMenuItem exitItem=new JMenuItem("Exit Login");

        queryMenu.add(searchByPhoneItem);
        toolsMenu.add(refreshItem);
        toolsMenu.add(exitItem);
        menuBar.add(queryMenu);
        menuBar.add(toolsMenu);

        setJMenuBar(menuBar);

        refreshItem.addActionListener(e->loadData());
        searchByPhoneItem.addActionListener(e->{
            String inputPhone=JOptionPane.showInputDialog(
                    this,
                    "Enter phone number to search for belonging packages: ",
                    "Search by Phone Number",JOptionPane.QUESTION_MESSAGE);
            if(inputPhone==null||inputPhone.trim().isEmpty()){
                return;
            }
            loadDataByPhone(inputPhone.trim());
        });
        exitItem.addActionListener(e->{
            this.dispose();
            new LoginFrame().setVisible(true);
        });

        String[] columns={"Tracking Number","Phone","Status","Inbound Time","Outbound Time"};
        model=new DefaultTableModel(columns,0);
        table=new JTable(model);
        add(new JScrollPane(table),BorderLayout.CENTER);

        JPanel statusPanel=new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusLabel=new JLabel("Standby");
        statusLabel.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        statusPanel.add(statusLabel);
        add(statusPanel,BorderLayout.SOUTH);

        inButton.addActionListener(e -> doInBound());
        trackingField.addActionListener(e -> doInBound());
        outButton.addActionListener(e -> doOutBound());
        loadData();
        updateStatusBar();
        setVisible(true);
    }

    private void doInBound(){
        String tracking=trackingField.getText().trim();
        String phone=phoneField.getText().trim();
        if(!phone.matches("^1[3-9]\\d{9}$")){
            showCustomDialog("Please enter proper phone number with 11 digits!","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }
        if(tracking.isEmpty()){
            showCustomDialog("Please enter tracking number!","Warning",JOptionPane.WARNING_MESSAGE);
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
            showCustomDialog("Successfully inserted package!","Success",JOptionPane.INFORMATION_MESSAGE);
        }catch(SQLIntegrityConstraintViolationException dup){
            showCustomDialog("This tracking number already exists! Please don't duplicate it for storage!","Warning",JOptionPane.WARNING_MESSAGE);
        }catch(Exception e){
            showCustomDialog("Failed to insert the package: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
        updateStatusBar();
    }

    private void doOutBound(){
        int selectedRow=table.getSelectedRow();
        if(selectedRow==-1){
            showCustomDialog("Please select a package to be outbound in the table!","Warning",JOptionPane.WARNING_MESSAGE);
            return;
        }
        String trackingNumber=(String)model.getValueAt(selectedRow,0);
        String currentStatus=(String)model.getValueAt(selectedRow,2);

        if("picked up".equals(currentStatus)){
            showCustomDialog("The selected package has already been picked up. Please try another one!","Warning",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql="UPDATE packages SET status = 'picked up',outbound_time=NOW() WHERE tracking_number =?";
        try(Connection conn=DriverManager.getConnection(url,username,password);
            PreparedStatement ps=conn.prepareStatement(sql);){
            ps.setString(1,trackingNumber);
            int affectedRows=ps.executeUpdate();

            if(affectedRows>0){
                showCustomDialog("Successfully take out the package!","Success",JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else{
                showCustomDialog("Failed to take out the package: didn't match the input tracking number!","Error",JOptionPane.ERROR_MESSAGE);
            }
        }catch(Exception ex){
            showCustomDialog("Failed to operate database: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
        updateStatusBar();
    }

    private void loadData(){
        model.setRowCount(0);
        try(Connection conn=DriverManager.getConnection(url,username,password);
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery("SELECT * FROM packages ORDER BY create_time DESC"))
        {
            while(rs.next()){
                model.addRow(new Object[]{
                        rs.getString("tracking_number"),
                        rs.getString("phone"),
                        rs.getString("status"),
                        rs.getTimestamp("create_time"),
                        rs.getTimestamp("outbound_time")
                });
            }

        } catch(Exception e){
            showCustomDialog("Failed to connect to database: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDataByPhone(String phone){
        model.setRowCount(0);
        String sql="SELECT * FROM packages WHERE phone =? ORDER BY create_time DESC";

        try(Connection conn=DriverManager.getConnection(url,username,password);
            PreparedStatement ps=conn.prepareStatement(sql);){
            ps.setString(1,phone);
            try(ResultSet rs=ps.executeQuery()){
                while(rs.next()){
                    model.addRow(new Object[]{
                            rs.getString("tracking_number"),
                            rs.getString("phone"),
                            rs.getString("status"),
                            rs.getTimestamp("create_time"),
                            rs.getTimestamp("outbound_time")
                    });
                }
            }

            if(model.getRowCount()==0){
                showCustomDialog("No packages found!","Information",JOptionPane.INFORMATION_MESSAGE);
            }
        }catch(SQLException e){
            showCustomDialog("Failed to operate database: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }catch(Exception e){
            showCustomDialog("Failed to search: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
        statusLabel.setText("Result: "+model.getRowCount()+" records in total");
    }

    private void updateStatusBar(){
        String sql="SELECT COUNT(*) FROM packages WHERE status = 'stored'";
        try(Connection conn=DriverManager.getConnection(url,username,password);
            Statement stmt=conn.createStatement();
            ResultSet rs=stmt.executeQuery(sql);){
            if(rs.next()){
                int pendingCount=rs.getInt(1);
                statusLabel.setText("Current sum of inbound packages: "+pendingCount);
            }
        }catch(Exception e){
            statusLabel.setText("Failed to avail current status: "+e.getMessage());
        }
    }

    private void showCustomDialog(String message,String title,int messageType){
        JOptionPane.showOptionDialog(
                this,message,title,
                JOptionPane.DEFAULT_OPTION,messageType,null,
                new Object[]{"Done"},"Done"
        );
    }

    public static void main(String[] args) {
        try{
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }catch(Exception e){
            e.printStackTrace();
        }
        UIManager.put("OptionPane.okButtonText", "Done");
        UIManager.put("OptionPane.cancelButtonText", "Cancel");
        UIManager.put("OptionPane.yesButtonText", "Yes");
        UIManager.put("OptionPane.noButtonText", "No");

        new LoginFrame().setVisible(true);
    }
}