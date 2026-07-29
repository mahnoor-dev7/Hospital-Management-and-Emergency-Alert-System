import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AuthPage extends JFrame {

    private CardLayout cardLayout;
    private JPanel cardPanel;
    private JButton loginTab;
    private JButton registerTab;

    public AuthPage() {
        setTitle("Hospital Management and Emergency Alert System");
        setSize(1300, 750);
        setMinimumSize(new Dimension(1050, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Temporary comment
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.NAVY);
        header.setPreferredSize(new Dimension(0, 64));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 3, 0, Theme.PRIMARY),
                new EmptyBorder(0, Theme.SPACE_XL, 0, Theme.SPACE_XL)));

        JLabel title = new JLabel("HOSPITAL MANAGEMENT & EMERGENCY ALERT SYSTEM");
        title.setForeground(Theme.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy | hh:mm a"));
        JLabel dateTime = new JLabel(now);
        dateTime.setForeground(Theme.CYAN_ACCENT);
        dateTime.setFont(new Font("SansSerif", Font.BOLD, 13));

        header.add(title, BorderLayout.WEST);
        header.add(dateTime, BorderLayout.EAST);
        return header;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridy = 0;
        gbc.weighty = 1;

        gbc.gridx = 0;
        gbc.weightx = 0.5;
        body.add(buildLeftPanel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.5;
        body.add(buildRightPanel(), gbc);
        return body;
    }

    private JPanel buildLeftPanel() {
        JPanel left = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(
                        0, 0, Theme.NAVY,
                        getWidth(), getHeight(), Theme.PRIMARY_DARK);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(new EmptyBorder(0, 60, 0, 60));

        left.add(Box.createVerticalGlue());

        JLabel line1 = new JLabel("HOSPITAL");
        line1.setForeground(Theme.WHITE);
        line1.setFont(new Font("SansSerif", Font.BOLD, 44));

        JLabel line2 = new JLabel("MANAGEMENT &");
        line2.setForeground(Theme.CYAN_ACCENT);
        line2.setFont(new Font("SansSerif", Font.BOLD, 38));

        JLabel line3 = new JLabel("EMERGENCY ALERT");
        line3.setForeground(Theme.CYAN_ACCENT);
        line3.setFont(new Font("SansSerif", Font.BOLD, 32));

        left.add(line1);
        left.add(line2);
        left.add(line3);

        left.add(Box.createRigidArea(new Dimension(0, 26)));

        JLabel tagline = new JLabel("Your Safety, Our Priority");
        tagline.setForeground(Theme.WHITE);
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 18));
        left.add(tagline);

        left.add(Box.createRigidArea(new Dimension(0, 15)));

        JTextArea desc = new JTextArea(
                "A role-based hospital system connecting Doctors, Nurses,\n" +
                        "Receptionists and Security - covering patient admission,\n" +
                        "treatment, and real-time emergency alerts in one place."
        );
        desc.setForeground(new Color(0xDA, 0xE3, 0xEA));
        desc.setFont(new Font("SansSerif", Font.PLAIN, 15));
        desc.setOpaque(false);
        desc.setEditable(false);
        desc.setFocusable(false);
        desc.setLineWrap(true);
        desc.setWrapStyleWord(true);
        desc.setMaximumSize(new Dimension(550, 100));
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(desc);

        left.add(Box.createVerticalGlue());
        return left;
    }

    private JPanel buildRightPanel() {
        JPanel right = new JPanel(new GridBagLayout());
        right.setBackground(Theme.BG);

        JPanel outer = new JPanel();
        outer.setOpaque(false);
        outer.setLayout(new BoxLayout(outer, BoxLayout.Y_AXIS));
        outer.setPreferredSize(new Dimension(440, 600));

        outer.add(buildTabToggle());
        outer.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_LG)));

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);
        cardPanel.add(buildLoginCard(), "LOGIN");
        cardPanel.add(buildRegisterCard(), "REGISTER");
        cardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        outer.add(cardPanel);

        GridBagConstraints gbc = new GridBagConstraints();
        right.add(outer, gbc);

        showLogin();
        return right;
    }

    private JPanel buildTabToggle() {
        JPanel toggle = new JPanel(new GridLayout(1, 2, 0, 0));
        toggle.setPreferredSize(new Dimension(360, 46));
        toggle.setMaximumSize(new Dimension(360, 46));
        toggle.setAlignmentX(Component.CENTER_ALIGNMENT);
        toggle.setBorder(Theme.roundedLine(Theme.BORDER_GRAY, 1, 10));
        toggle.setOpaque(false);

        loginTab = tabButton("LOGIN", true);
        registerTab = tabButton("REGISTER", false);

        loginTab.addActionListener(e -> showLogin());
        registerTab.addActionListener(e -> showRegister());

        toggle.add(loginTab);
        toggle.add(registerTab);
        return toggle;
    }

    private JButton tabButton(String text, boolean active) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        applyTabStyle(btn, active);
        return btn;
    }

    private void applyTabStyle(JButton btn, boolean active) {
        btn.setBackground(active ? Theme.PRIMARY : Theme.WHITE);
        btn.setForeground(active ? Theme.WHITE : Theme.SUBTLE_GRAY);
        btn.repaint();
    }

    private void showLogin() {
        cardLayout.show(cardPanel, "LOGIN");
        applyTabStyle(loginTab, true);
        applyTabStyle(registerTab, false);
    }

    private void showRegister() {
        cardLayout.show(cardPanel, "REGISTER");
        applyTabStyle(loginTab, false);
        applyTabStyle(registerTab, true);
    }

    private JPanel buildLoginCard() {
        JPanel card = new JPanel();
        card.setBackground(Theme.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                Theme.roundedLine(),
                new EmptyBorder(Theme.SPACE_XL, Theme.SPACE_XL, Theme.SPACE_XL, Theme.SPACE_XL)));

        JLabel welcome = new JLabel("WELCOME BACK");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 24));
        welcome.setForeground(Theme.NAVY);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(welcome);

        JLabel sub = new JLabel("Sign in to continue to your dashboard");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sub.setForeground(Theme.SUBTLE_GRAY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);
        sub.setBorder(new EmptyBorder(4, 0, 0, 0));
        card.add(sub);

        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_XL)));

        JTextField usernameField = new JTextField();
        card.add(labeledField("Username", usernameField));
        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_MD)));

        JPasswordField passwordField = new JPasswordField();
        card.add(labeledPasswordField("Password", passwordField));

        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_LG)));

        JButton loginBtn = Theme.solidButton("LOGIN");
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(360, 46));
        loginBtn.setPreferredSize(new Dimension(360, 46));
        card.add(loginBtn);

        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_MD)));

        JLabel registerLink = new JLabel("<html>Don't have an account? <b><u>Register here</u></b></html>");
        registerLink.setFont(new Font("SansSerif", Font.PLAIN, 13));
        registerLink.setForeground(Theme.PRIMARY);
        registerLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) { showRegister(); }
        });
        card.add(registerLink);

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter username and password.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }

            User user = DataStore.findUser(username, password);
            if (user != null) {
                dispose();
                new DashboardFrame(user).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.",
                        "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        return card;
    }

    private JPanel buildRegisterCard() {
        JPanel card = new JPanel();
        card.setBackground(Theme.WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                Theme.roundedLine(),
                new EmptyBorder(Theme.SPACE_XL, Theme.SPACE_XL, Theme.SPACE_XL, Theme.SPACE_XL)));

        JLabel heading = new JLabel("CREATE STAFF ACCOUNT");
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        heading.setForeground(Theme.NAVY);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(heading);

        JLabel subheading = new JLabel("Register as hospital staff");
        subheading.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subheading.setForeground(Theme.SUBTLE_GRAY);
        subheading.setAlignmentX(Component.CENTER_ALIGNMENT);
        subheading.setBorder(new EmptyBorder(4, 0, 0, 0));
        card.add(subheading);

        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_LG)));

        JTextField fullNameField = new JTextField();
        card.add(labeledField("Full Name", fullNameField));
        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM + 4)));

        JTextField usernameField = new JTextField();
        card.add(labeledField("Username", usernameField));
        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM + 4)));

        JPanel rolePanel = new JPanel();
        rolePanel.setLayout(new BoxLayout(rolePanel, BoxLayout.Y_AXIS));
        rolePanel.setOpaque(false);
        rolePanel.setMaximumSize(new Dimension(360, 60));
        rolePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel roleLabel = new JLabel("Role");
        roleLabel.setFont(Theme.FONT_LABEL);
        roleLabel.setForeground(Theme.LABEL_GRAY);
        roleLabel.setBorder(new EmptyBorder(0, 5, 4, 0));

        JComboBox<String> roleBox = new JComboBox<>(new String[]{
                "Doctor", "Nurse", "Security", "Receptionist"
        });
        roleBox.setFont(new Font("SansSerif", Font.PLAIN, 14));
        roleBox.setMaximumSize(new Dimension(360, 40));
        roleBox.setPreferredSize(new Dimension(360, 40));
        roleBox.setBackground(Theme.WHITE);

        rolePanel.add(roleLabel);
        rolePanel.add(roleBox);
        card.add(rolePanel);

        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM + 4)));

        JPasswordField passwordField = new JPasswordField();
        card.add(labeledPasswordField("Password", passwordField));
        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM + 4)));

        JPasswordField confirmField = new JPasswordField();
        card.add(labeledPasswordField("Confirm Password", confirmField));

        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_LG)));

        JButton registerBtn = Theme.solidButton("REGISTER");
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerBtn.setMaximumSize(new Dimension(360, 46));
        registerBtn.setPreferredSize(new Dimension(360, 46));
        card.add(registerBtn);

        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_MD)));

        JLabel loginLink = new JLabel("<html>Already have an account? <b><u>Login here</u></b></html>");
        loginLink.setFont(new Font("SansSerif", Font.PLAIN, 13));
        loginLink.setForeground(Theme.PRIMARY);
        loginLink.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) { showLogin(); }
        });
        card.add(loginLink);

        registerBtn.addActionListener(e -> {
            String fullName = fullNameField.getText().trim();
            String username = usernameField.getText().trim();
            String role = (String) roleBox.getSelectedItem();
            String password = new String(passwordField.getPassword());
            String confirm = new String(confirmField.getPassword());

            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!password.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (DataStore.usernameExists(username)) {
                JOptionPane.showMessageDialog(this, "Username already taken.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                DataStore.registerUser(fullName, username, password, role);
                JOptionPane.showMessageDialog(this, "Account created! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
                fullNameField.setText("");
                usernameField.setText("");
                passwordField.setText("");
                confirmField.setText("");
                showLogin();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error saving account: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return card;
    }

    private JPanel labeledField(String labelText, JTextField field) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(360, 60));
        wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_LABEL);
        label.setForeground(Theme.LABEL_GRAY);
        label.setBorder(new EmptyBorder(0, 5, 4, 0));

        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                Theme.roundedLine(),
                new EmptyBorder(8, 10, 8, 10)
        ));
        field.setMaximumSize(new Dimension(360, 40));
        field.setPreferredSize(new Dimension(360, 40));

        wrapper.add(label);
        wrapper.add(field);
        return wrapper;
    }

    private JPanel labeledPasswordField(String labelText, JPasswordField field) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.setMaximumSize(new Dimension(360, 60));
        wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel label = new JLabel(labelText);
        label.setFont(Theme.FONT_LABEL);
        label.setForeground(Theme.LABEL_GRAY);
        label.setBorder(new EmptyBorder(0, 5, 4, 0));

        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                Theme.roundedLine(),
                new EmptyBorder(8, 10, 8, 10)
        ));
        field.setMaximumSize(new Dimension(360, 40));
        field.setPreferredSize(new Dimension(360, 40));

        wrapper.add(label);
        wrapper.add(field);
        return wrapper;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AuthPage frame = new AuthPage();
            frame.setVisible(true);
        });
    }
}
