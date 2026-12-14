import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class MainFrame extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JLabel statusLabel;

    private JTextField trackingField;
    private JTextField phoneField;
    private JButton inButton;
    private JButton outButton;
    private JButton deleteButton;
    private JButton updateButton;

    private static final String url = "jdbc:mysql://localhost:3306/express_station?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Shanghai";
    private static final String username = "root";
    private static final String password = "Yuanli0311";

    public MainFrame() {
        setTitle("Express Station Management System");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        String[] columns = {"Tracking Number", "Phone", "Status", "Inbound Time", "Outbound Time"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(25);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(), "Package Operation", TitledBorder.LEFT, TitledBorder.TOP, new Font("Arial", Font.BOLD, 14)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        rightPanel.setPreferredSize(new Dimension(320, 0));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");
        searchButton.setPreferredSize(new Dimension(90, 28));
        refreshButton.setPreferredSize(new Dimension(90, 28));
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);
        rightPanel.add(searchPanel);

        rightPanel.add(Box.createVerticalStrut(40));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Tracking No:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1.0;
        trackingField = new JTextField();
        formPanel.add(trackingField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Phone:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1.0;
        phoneField = new JTextField();
        formPanel.add(phoneField, gbc);

        rightPanel.add(formPanel);

        rightPanel.add(Box.createVerticalStrut(40));

        JPanel actionPanel = new JPanel(new GridLayout(2,2,10,10));
        inButton = new JButton("Inbound");
        outButton = new JButton("Outbound");
        deleteButton = new JButton("Delete");
        updateButton = new JButton("Update");

        actionPanel.add(inButton);
        actionPanel.add(outButton);
        actionPanel.add(deleteButton);
        actionPanel.add(updateButton);
        rightPanel.add(actionPanel);

        rightPanel.add(Box.createVerticalGlue());

        add(rightPanel, BorderLayout.EAST);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        statusLabel = new JLabel("Loading...");
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);

        inButton.addActionListener(e -> doInBound());
        outButton.addActionListener(e -> doOutBound());
        deleteButton.addActionListener(e -> doDelete());
        updateButton.addActionListener(e -> doUpdate());

        trackingField.addActionListener(e -> doInBound());

        searchButton.addActionListener(e -> {
            String phone = JOptionPane.showInputDialog(this, "Enter phone number to search:", "Search", JOptionPane.QUESTION_MESSAGE);
            if (phone != null && !phone.trim().isEmpty()) {
                loadDataByPhone(phone.trim());
            }
        });

        refreshButton.addActionListener(e -> {
            loadData();
        });

        deleteButton.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("DELETE"),"doDelete");
        deleteButton.getActionMap().put("doDelete",new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e){
                doDelete();
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if(e.getValueIsAdjusting()) return;

            int selectedRow = table.getSelectedRow();
            if(selectedRow >= 0) {
                String tracking = (String) model.getValueAt(selectedRow, 0);
                String phone = (String) model.getValueAt(selectedRow, 1);

                trackingField.setText(tracking);
                phoneField.setText(phone);
            }
        });

        loadData();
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
        updateStatusBar();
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

    private void doDelete(){
        int selectedRow=table.getSelectedRow();
        if(selectedRow==-1){
            showCustomDialog("Please select a row!","Warning",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String trackingNumber=(String)model.getValueAt(selectedRow,0);
        String status=(String)model.getValueAt(selectedRow,2);

        if("stored".equals(status)){
            showCustomDialog("Cannot delete a package that is still stored!","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm=JOptionPane.showConfirmDialog(this,"Are you sure you want to permanently delete record: "+trackingNumber+"?","Confirm Deletion",JOptionPane.YES_NO_OPTION);
        if(confirm!=JOptionPane.YES_OPTION){
            return;
        }

        String sql="DELETE FROM packages WHERE tracking_number=?";
        try(Connection conn=DriverManager.getConnection(url,username,password);
            PreparedStatement ps=conn.prepareStatement(sql);){
            ps.setString(1,trackingNumber);
            int affectedRows=ps.executeUpdate();

            if(affectedRows>0){
                showCustomDialog("Successfully deleted!","Success",JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                showCustomDialog("Failed to delete package!","Error",JOptionPane.ERROR_MESSAGE);
            }
        } catch(Exception e){
            showCustomDialog("Failed to operate database: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doUpdate(){
        int selectedRow=table.getSelectedRow();
        if(selectedRow==-1){
            showCustomDialog("Please select a row!","Warning",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String oldTrackingNumber=(String)model.getValueAt(selectedRow,0);
        String newTrackingNumber=trackingField.getText().trim();
        String newPhone=phoneField.getText().trim();

        if(newTrackingNumber.isEmpty()){
            showCustomDialog("Please enter a tracking number!","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }

        String sql = "UPDATE packages SET tracking_number = ?, phone = ? WHERE tracking_number = ?";
        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newTrackingNumber);
            ps.setString(2, newPhone);
            ps.setString(3, oldTrackingNumber);

            int affectedRows = ps.executeUpdate();
            if(affectedRows>0){
                showCustomDialog("Successfully updated!","Success",JOptionPane.INFORMATION_MESSAGE);
                loadData();
            } else {
                showCustomDialog("Failed to update package!","Error",JOptionPane.ERROR_MESSAGE);
            }
        } catch(SQLIntegrityConstraintViolationException dup){
            showCustomDialog("Update failed: Tracking number already exists!","Error",JOptionPane.ERROR_MESSAGE);
        } catch(Exception e){
            showCustomDialog("Failed to operate database: "+e.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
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