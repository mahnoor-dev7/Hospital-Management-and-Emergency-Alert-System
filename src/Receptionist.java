import javax.swing.*;

public class Receptionist extends User {

    public Receptionist(String fullName, String username, String password) {
        super(fullName, username, password, "Receptionist");
    }

    @Override
    public JPanel buildDashboardPanel(JFrame parentFrame) {
        return ReceptionistDashboard.build(this, parentFrame);
    }

    @Override
    public String[] getRelevantAlertTypes() {
        return new String[]{"Ambulance Required", "Fire", "Security Threat", "Cardiac Arrest", "Medical Emergency", "Equipment Failure"};
    }

    @Override
    public boolean canViewPatients() { return true; }
}
