import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class BuyerFrame extends JFrame{
    private DefaultTableModel model;
    private String currentPhone;
    private JTable table;

    public BuyerFrame(String phone){
        this.currentPhone=phone;
        setTitle("Express Station - Buyer Package Query - "+phone);
        setSize(600,400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns={"Tracking Number", "Status","Inbound Time"};
        model=new DefaultTableModel(columns,0);
        table=new JTable(model);
        add(new JScrollPane(table),BorderLayout.CENTER);

        JPanel bottomPanel=new JPanel();
        JButton refreshButton=new JButton("Refresh");
        JButton outButton=new JButton("Outbound");
        JButton exitButton=new JButton("Exit");
        bottomPanel.add(outButton);
        bottomPanel.add(refreshButton);
        bottomPanel.add(exitButton);
        add(bottomPanel,BorderLayout.SOUTH);

        outButton.addActionListener(e -> doBuyerOutBound());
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
        try(Connection conn=DriverManager.getConnection(Utils.url,Utils.username,Utils.password);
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

    private void doBuyerOutBound(){
        int selectedRow=table.getSelectedRow();
        if(selectedRow==-1){
            JOptionPane.showMessageDialog(this,"Please select a package to pick up!","Error",JOptionPane.ERROR_MESSAGE);
            return;
        }

        String tracking_number=(String)model.getValueAt(selectedRow,0);

        int confirm=JOptionPane.showConfirmDialog(this,"Confirm pickup for tracking number: "+tracking_number+"?","Confirm",JOptionPane.YES_NO_OPTION);
        if(confirm!=JOptionPane.YES_OPTION) return;

        String sql="UPDATE packages SET status = 'picked up', outbound_time = NOW() WHERE tracking_number = ? AND phone = ? AND status = 'stored'";
        try(Connection conn=DriverManager.getConnection(Utils.url,Utils.username,Utils.password);
            PreparedStatement ps=conn.prepareStatement(sql);){

            ps.setString(1,tracking_number);
            ps.setString(2,currentPhone);

            int affectedRows=ps.executeUpdate();
            if(affectedRows>0){
                JOptionPane.showMessageDialog(this,"Package picked up successfully!","Success",JOptionPane.INFORMATION_MESSAGE);
                loadBuyerData();
            } else {
                JOptionPane.showMessageDialog(this,"Failed to pick up packages!","Error",JOptionPane.ERROR_MESSAGE);
            }
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"Database error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }
}
