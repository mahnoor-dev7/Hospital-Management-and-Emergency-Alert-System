import javax.swing.*;

public class Nurse extends User {

    public Nurse(String fullName, String username, String password) {
        super(fullName, username, password, "Nurse");
    }

    @Override
    public JPanel buildDashboardPanel(JFrame parentFrame) {
        return NurseDashboard.build(this, parentFrame);
    }

    @Override
    public String[] getRelevantAlertTypes() {
        return new String[]{"Cardiac Arrest", "Medical Emergency", "Equipment Failure"};
    }

    @Override
    public boolean canViewPatients() { return true; }
}
