import javax.swing.*;

public class Doctor extends User {

    public Doctor(String fullName, String username, String password) {
        super(fullName, username, password, "Doctor");
    }

    @Override
    public JPanel buildDashboardPanel(JFrame parentFrame) {
        return DoctorDashboard.build(this, parentFrame);
    }

    @Override
    public String[] getRelevantAlertTypes() {
        return new String[]{"Cardiac Arrest", "Medical Emergency", "Ambulance Required"};
    }

    @Override
    public boolean canViewPatients() { return true; }
}
