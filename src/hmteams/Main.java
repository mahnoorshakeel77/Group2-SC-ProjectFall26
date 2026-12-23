package hmteams;

import hmteams.business.Controllers;
import hmteams.ui.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) { /* Keep Java's default Swing look and feel. */ }
            new LoginFrame(new Controllers()).setVisible(true);
        });
    }
}
