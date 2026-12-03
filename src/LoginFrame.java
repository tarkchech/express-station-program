import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    private JComboBox<String> roleCombo;
    private JTextField phoneField;
    private JTextField adminNoField;
    private JPasswordField adminPwdField;

    private JPanel buyerPanel;
    private JPanel adminPanel;
    private JPanel centerContainer;

    private static final String url="jdbc:mysql://localhost:3306/express_station?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Shanghai";
    private static final String username="root";
    private static final String password="Yuanli0311";

    public LoginFrame() {
        setTitle("Express Station - Login");
        setSize(450,300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER,10,20));
        topPanel.add(new JLabel("Please choose your role: "));
        roleCombo=new JComboBox<>(new String[]{"Buyer","Admin"});
        topPanel.add(roleCombo);
        add(topPanel,BorderLayout.NORTH);

        centerContainer = new JPanel(new CardLayout());

        buyerPanel = new JPanel();
        buyerPanel.setLayout(new BoxLayout(buyerPanel, BoxLayout.Y_AXIS));

        JPanel buyerInputRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buyerInputRow.add(new JLabel("Enter your phone number: "));
        phoneField = new JTextField(15);
        buyerInputRow.add(phoneField);
        buyerPanel.add(buyerInputRow);

        buyerPanel.add(Box.createVerticalStrut(20));

        JPanel buyerBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton buyerLoginButton = new JButton("Search My Packages");
        buyerBtnRow.add(buyerLoginButton);
        buyerPanel.add(buyerBtnRow);

        centerContainer.add(buyerPanel, "BUYER");

        adminPanel = new JPanel();
        adminPanel.setLayout(new BoxLayout(adminPanel, BoxLayout.Y_AXIS));

        JPanel adminIdRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        adminIdRow.add(new JLabel("Enter your admin ID:        "));
        adminNoField = new JTextField(15);
        adminIdRow.add(adminNoField);
        adminPanel.add(adminIdRow);

        JPanel adminPwdRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        adminPwdRow.add(new JLabel("Enter your admin Password: "));
        adminPwdField = new JPasswordField(15);
        adminPwdRow.add(adminPwdField);
        adminPanel.add(adminPwdRow);

        adminPanel.add(Box.createVerticalStrut(20));

        JPanel adminBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton adminLoginButton = new JButton("Login");
        adminBtnRow.add(adminLoginButton);
        adminPanel.add(adminBtnRow);

        centerContainer.add(adminPanel, "ADMIN");

        add(centerContainer, BorderLayout.CENTER);

        roleCombo.addActionListener(e -> {
            CardLayout cl = (CardLayout) centerContainer.getLayout();
            if (roleCombo.getSelectedIndex() == 0) {
                cl.show(centerContainer, "BUYER");
            } else {
                cl.show(centerContainer, "ADMIN");
            }
        });

        buyerLoginButton.addActionListener(e -> {
            String phone=phoneField.getText().trim();
            if(phone.isEmpty()){
                JOptionPane.showMessageDialog(LoginFrame.this,"Please enter your phone number!");
                return;
            }
            this.dispose();
            new BuyerFrame(phone).setVisible(true);
        });

        adminLoginButton.addActionListener(e -> {
           String adminNo=adminNoField.getText().trim();
           String adminPwd=new String(adminPwdField.getPassword());
           String sql="SELECT * FROM admins WHERE admin_code = ? AND password= ?";
           try(Connection conn=DriverManager.getConnection(url,username,password);
               PreparedStatement ps=conn.prepareStatement(sql);){
               ps.setString(1,adminNo);
               ps.setString(2,adminPwd);
               ResultSet rs=ps.executeQuery();
               if(rs.next()){
                   JOptionPane.showMessageDialog(LoginFrame.this,"You have successfully logged in!","Success",JOptionPane.INFORMATION_MESSAGE);
                   this.dispose();
                   new MainFrame().setVisible(true);
               } else {
                   JOptionPane.showMessageDialog(LoginFrame.this,"Invalid Admin Code or Password!","Error",JOptionPane.ERROR_MESSAGE);
               }
           } catch(SQLException ex){
               JOptionPane.showMessageDialog(LoginFrame.this,"Failed to connect to database: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
           } catch(Exception ex){
               JOptionPane.showMessageDialog(LoginFrame.this,"Failed to login: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
           }
        });
    }
}
