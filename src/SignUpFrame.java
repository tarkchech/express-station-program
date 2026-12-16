import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SignUpFrame extends JFrame {
    private JTextField nameField;
    private JTextField adminNoField;
    private JPasswordField adminPwdField;
    private JPasswordField adminAgainPwdField;

    public SignUpFrame() {
        setTitle("Express Station - Admin Registration");
        setSize(500,500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel();
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20,0,10,0));
        JLabel titleLabel=new JLabel("Sign Up New Admin");
        titleLabel.setFont(new Font("Arial",Font.BOLD,24));
        headerPanel.add(titleLabel);
        add(headerPanel,BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel,BoxLayout.Y_AXIS));

        JPanel row1=new JPanel(new FlowLayout(FlowLayout.CENTER));
        row1.add(new JLabel("      Real Name:     "));
        nameField = new JTextField(15);
        row1.add(nameField);
        formPanel.add(row1);

        JPanel row2 =new JPanel(new FlowLayout(FlowLayout.CENTER));
        row2.add(new JLabel("      Admin ID:      "));
        adminNoField=new JTextField(15);
        row2.add(adminNoField);
        formPanel.add(row2);

        JPanel row3 =new JPanel(new FlowLayout(FlowLayout.CENTER));
        row3.add(new JLabel("      Password:      "));
        adminPwdField=new JPasswordField(15);
        row3.add(adminPwdField);
        formPanel.add(row3);

        JPanel row4 =new JPanel(new FlowLayout(FlowLayout.CENTER));
        row4.add(new JLabel("Enter Password again:"));
        adminAgainPwdField=new JPasswordField(15);
        row4.add(adminAgainPwdField);
        formPanel.add(row4);

        formPanel.add(Box.createVerticalStrut(20));

        JPanel btnPanel=new JPanel(new FlowLayout(FlowLayout.CENTER,15,0));
        JButton signUpButton=new JButton("Sign Up");
        JButton backButton=new JButton("Back to Login");
        signUpButton.setPreferredSize(new Dimension(120,35));
        backButton.setPreferredSize(new Dimension(120,35));
        btnPanel.add(signUpButton);
        btnPanel.add(backButton);
        formPanel.add(btnPanel);

        add(formPanel,BorderLayout.CENTER);

        signUpButton.addActionListener(e -> doSignUp());

        backButton.addActionListener(e -> {
            this.dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private void doSignUp(){
        String name=nameField.getText().trim();
        String adminNo=adminNoField.getText().trim();
        String pwd=new String(adminPwdField.getPassword());
        String againPwd=new String(adminAgainPwdField.getPassword());

        if(name.isEmpty()||adminNo.isEmpty()||pwd.isEmpty()||againPwd.isEmpty()){
            JOptionPane.showMessageDialog(this,"Real name, Admin ID and password can't be empty!","Warning",JOptionPane.WARNING_MESSAGE);
            return;
        }

        if(!pwd.equals(againPwd)){
            JOptionPane.showMessageDialog(this,"Two Passwords don't match!","Warning",JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql="INSERT INTO admins (admin_code,name,password) VALUES (?,?,?)";
        try(Connection conn=DriverManager.getConnection(Utils.url,Utils.username,Utils.password);
            PreparedStatement ps=conn.prepareStatement(sql);){

            ps.setString(1,adminNo);
            ps.setString(2,name);
            ps.setString(3,pwd);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,"Admin Account Successfully created!","Success",JOptionPane.INFORMATION_MESSAGE);
            this.dispose();
            new LoginFrame().setVisible(true);

        } catch (SQLIntegrityConstraintViolationException dup){
            JOptionPane.showMessageDialog(this,"Admin ID already exists! Please try another!","Error",JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex){
            JOptionPane.showMessageDialog(this,"Database Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }
}
