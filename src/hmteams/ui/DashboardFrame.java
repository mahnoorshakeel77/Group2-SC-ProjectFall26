package hmteams.ui;

import hmteams.business.model.*;
import hmteams.business.Controllers;
import javax.swing.*;
import java.awt.*;

// Main application window. Each role sees its own tabs, while the brand stays visible.
public class DashboardFrame extends JFrame {
    private final Controllers controllers;
    private final User user;
    private final JTabbedPane tabs = new JTabbedPane();

    public DashboardFrame(Controllers controllers, User user) {
        this.controllers = controllers; this.user = user;
        setTitle("H&M Teams");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 760); setMinimumSize(new Dimension(900, 620)); setLocationRelativeTo(null);
        getContentPane().setBackground(UiUtil.BACKGROUND);
        add(createHeader(), BorderLayout.NORTH);

        if (user.getRole() == Role.STUDENT) {
            tabs.addTab("Courses", new StudentPanel(controllers.student, user));
        } else if (user.getRole() == Role.TEACHER) {
            tabs.addTab("Courses", new TeacherPanel(controllers.teacher, user));
        } else {
            add(new AdminPanel(controllers.admin), BorderLayout.CENTER);
        }
        if (user.getRole() != Role.ADMINISTRATOR) {
            tabs.addTab("Notifications", notificationsPanel());
            tabs.setFont(new Font("SansSerif", Font.BOLD, 13));
            add(tabs, BorderLayout.CENTER);
        }
    }

    // The pink header is shared by Admin, Teacher and Student dashboards.
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(12, 4));
        header.setBackground(UiUtil.PINK_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        JLabel brand = new JLabel("H&M Teams");
        brand.setForeground(Color.WHITE); brand.setFont(new Font("SansSerif", Font.BOLD, 25));
        JPanel labels = new JPanel(); labels.setOpaque(false); labels.setLayout(new BoxLayout(labels, BoxLayout.Y_AXIS));
        String displayName = user.getName();
        if (user.getRole() == Role.STUDENT) displayName = displayName.replaceAll("(?i)\\bStudent\\b", "").replaceAll("\\s+", " ").trim();
        JLabel welcome = new JLabel("Welcome, " + displayName);
        welcome.setForeground(Color.WHITE); welcome.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel role = new JLabel(user.getRole().toString());
        role.setForeground(new Color(255, 238, 245)); role.setFont(new Font("SansSerif", Font.PLAIN, 12));
        labels.add(welcome); labels.add(role);
        JButton logout = UiUtil.button("Log out");
        logout.addActionListener(e -> { new LoginFrame(controllers).setVisible(true); dispose(); });
        header.add(brand, BorderLayout.WEST); header.add(labels, BorderLayout.CENTER); header.add(logout, BorderLayout.EAST);
        return header;
    }

    // Notifications are separate from course content, as requested.
    private JPanel notificationsPanel() {
        JPanel panel = UiUtil.page();
        JTextArea area = UiUtil.readOnlyArea(12);
        for (String notification : controllers.notifications.forUser(user.getUserID())) area.append("•  " + notification + "\n\n");
        if (area.getText().isBlank()) area.setText("You’re all caught up. No notifications yet.");
        panel.add(UiUtil.heading("Notifications"), BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }
}
