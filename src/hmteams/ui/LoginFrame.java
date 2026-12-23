package hmteams.ui;

import hmteams.business.model.User;
import hmteams.business.Controllers;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final Controllers controllers;
    private final JTextField userID=new JTextField(18);
    private final JPasswordField password=new JPasswordField(18);

    public LoginFrame(Controllers controllers){
        this.controllers=controllers;
        setTitle("H&M Teams | Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430,280);setLocationRelativeTo(null);  JButton login=new JButton("Log in");login.addActionListener(e->login());
        JPanel root=new JPanel(new GridBagLayout());root.setBackground(UiUtil.BACKGROUND);root.setBorder(BorderFactory.createEmptyBorder(25,25,25,25));
        JPanel form=UiUtil.form();
        JLabel heading=new JLabel("H&M Teams");heading.setForeground(UiUtil.PINK_DARK);heading.setFont(new Font("SansSerif",Font.BOLD,26));
        GridBagConstraints h=new GridBagConstraints();h.gridx=0;h.gridy=0;h.gridwidth=2;h.insets=new Insets(0,0,18,0);form.add(heading,h);
        UiUtil.addRow(form,1,"User ID",userID);UiUtil.addRow(form,2,"Password",password);
      
        JButton forgot=new JButton("Forgot password?");forgot.addActionListener(e->
                UiUtil.message(this,"For this classroom prototype, contact the administrator to reset a demo password."));
        JPanel buttons=new JPanel();buttons.add(login);buttons.add(forgot);
        GridBagConstraints b=new GridBagConstraints();b.gridx=0;b.gridy=3;b.gridwidth=2;b.insets=new Insets(12,0,0,0);form.add(buttons,b);
        JLabel demo=new JLabel("<html><center>Demo: Admin 1001 / admin123<br>Teacher 2001 / teacher123<br>Student 04072413001 / student123</center></html>");
        GridBagConstraints d=new GridBagConstraints();d.gridx=0;d.gridy=4;d.gridwidth=2;d.insets=new Insets(12,0,0,0);form.add(demo,d);
        root.add(form);setContentPane(root);
        getRootPane().setDefaultButton(login);
    }
    private void login(){
        try {
            User user=controllers.auth.login(userID.getText(),new String(password.getPassword()));
            new DashboardFrame(controllers,user).setVisible(true);
            dispose();
        } catch(IllegalArgumentException ex) {
            UiUtil.error(this,ex);
        } catch(Throwable ex) {
            // Also catches driver errors, so the button never fails silently.
            ex.printStackTrace();
            Throwable cause=ex;
            while(cause.getCause()!=null)cause=cause.getCause();
            JOptionPane.showMessageDialog(this,"Could not log in. Check that MySQL is running and the database is imported.\n\n"+cause.getMessage(),"Database problem",JOptionPane.ERROR_MESSAGE);
        }
    }
}
