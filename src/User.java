import javax.swing.*;
import java.awt.*;
public abstract class User {

    protected String fullName;
    protected String username;
    protected String password;
    protected String role;

    public User(String fullName, String username, String password, String role) {
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getFullName() { return fullName; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public abstract JPanel buildDashboardPanel(JFrame parentFrame);
    public abstract String[] getRelevantAlertTypes();

    public abstract boolean canViewPatients();

    protected JPanel buildHeader(JFrame parentFrame) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.NAVY);
        // Tall enough to fit name + role badge + Logout button with real breathing room, so the
        // Logout button is never clipped regardless of window size.
        header.setPreferredSize(new Dimension(0, 104));
        header.setMinimumSize(new Dimension(0, 104));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.PRIMARY),
                BorderFactory.createEmptyBorder(Theme.SPACE_SM, Theme.SPACE_XL, Theme.SPACE_SM, Theme.SPACE_XL)));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("HOSPITAL MANAGEMENT & EMERGENCY ALERT SYSTEM");
        title.setForeground(Theme.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel subtitle = new JLabel("Emergency & Care Coordination");
        subtitle.setForeground(Theme.CYAN_ACCENT);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        titleBlock.add(Box.createVerticalGlue());
        titleBlock.add(title);
        titleBlock.add(subtitle);
        titleBlock.add(Box.createVerticalGlue());

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(fullName, SwingConstants.RIGHT);
        name.setForeground(Theme.WHITE);
        name.setFont(new Font("SansSerif", Font.BOLD, 14));
        name.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JPanel rolePillRow = new JPanel();
        rolePillRow.setOpaque(false);
        rolePillRow.setLayout(new BoxLayout(rolePillRow, BoxLayout.X_AXIS));
        rolePillRow.setAlignmentX(Component.RIGHT_ALIGNMENT);
        rolePillRow.add(Box.createHorizontalGlue());
        rolePillRow.add(Theme.badge(role.toUpperCase(), Theme.PRIMARY));

        JButton logout = Theme.darkButton("Logout");
        logout.setAlignmentX(Component.RIGHT_ALIGNMENT);
        Dimension logoutSize = new Dimension(110, Theme.BTN_HEIGHT);
        logout.setPreferredSize(logoutSize);
        logout.setMinimumSize(logoutSize);
        logout.setMaximumSize(logoutSize);
        logout.addActionListener(e -> {
            parentFrame.dispose();
            new AuthPage().setVisible(true);
        });

        right.add(Box.createVerticalGlue());
        right.add(name);
        right.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_XS)));
        right.add(rolePillRow);
        right.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));
        right.add(logout);
        right.add(Box.createVerticalGlue());

        header.add(titleBlock, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }
}
