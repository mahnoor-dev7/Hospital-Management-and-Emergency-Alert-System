import javax.swing.*;

public class SecurityStaff extends User {

    public SecurityStaff(String fullName, String username, String password) {
        super(fullName, username, password, "Security");
    }

    @Override
    public JPanel buildDashboardPanel(JFrame parentFrame) {
        return SecurityDashboard.build(this, parentFrame);
    }

    @Override
    public String[] getRelevantAlertTypes() {
        return new String[]{"Fire", "Security Threat", "Ambulance Required"};
    }

    @Override
    public boolean canViewPatients() { return false; }
}
