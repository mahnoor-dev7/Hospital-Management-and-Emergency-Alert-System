import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    public DashboardFrame(User user) {
        setTitle("Hospital Management and Emergency Alert System - " + user.getRole() + " Dashboard");
        setSize(1300, 800);
        setMinimumSize(new Dimension(1100, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setContentPane(user.buildDashboardPanel(this));
    }
}
