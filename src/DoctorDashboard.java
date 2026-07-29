import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class DoctorDashboard {

    public static JPanel build(Doctor doctor, JFrame frame) {
        JPanel root = new JPanel(new BorderLayout());
        root.add(doctor.buildHeader(frame), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.6);
        split.setBorder(null);
        split.setDividerSize(6);

        split.setLeftComponent(buildPatientPanel(doctor));
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.LIGHT_GRAY);
        right.setBorder(new EmptyBorder(Theme.SPACE_LG, Theme.SPACE_MD, Theme.SPACE_LG, Theme.SPACE_LG));
        right.add(AlertPanel.build(doctor, false), BorderLayout.CENTER);
        split.setRightComponent(right);

        root.add(split, BorderLayout.CENTER);
        return root;
    }

    private static JPanel buildPatientPanel(Doctor doctor) {
        JPanel wrapper = new JPanel(new BorderLayout(0, Theme.SPACE_MD));
        wrapper.setBackground(Theme.WHITE);
        wrapper.setBorder(new EmptyBorder(Theme.SPACE_LG, Theme.SPACE_LG, Theme.SPACE_LG, Theme.SPACE_MD));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.add(Theme.sectionLabel("\uD83E\uDE7A  My Assigned Patients"));
        top.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_MD)));

        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_MD, 0));
        statsRow.setOpaque(false);
        top.add(statsRow);
        wrapper.add(top, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Theme.WHITE);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        wrapper.add(scroll, BorderLayout.CENTER);

        Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            list.removeAll();
            List<Patient> all = DataStore.loadPatients();
            boolean any = false;
            int total = 0, critical = 0;
            for (Patient p : all) {
                if (!doctor.getUsername().equals(p.getAssignedDoctor())) continue;
                if (p.getStatus().equals("Discharged")) continue;
                any = true;
                total++;
                if ("Critical".equals(p.getStatus())) critical++;
                list.add(buildPatientCard(p, doctor, refresh));
                list.add(Box.createRigidArea(new Dimension(0, 12)));
            }
            if (!any) {
                JLabel empty = new JLabel("No patients assigned to you yet.");
                empty.setForeground(Theme.SUBTLE_GRAY);
                list.add(empty);
            }
            statsRow.removeAll();
            statsRow.add(Theme.statCard("My Patients", String.valueOf(total), Theme.PRIMARY));
            statsRow.add(Theme.statCard("Critical", String.valueOf(critical), Theme.DANGER));
            statsRow.revalidate();
            statsRow.repaint();
            list.revalidate();
            list.repaint();
        };
        refresh[0].run();

        Timer timer = new Timer(5000, e -> refresh[0].run());
        timer.start();

        return wrapper;
    }

    private static final int CARD_HEIGHT = 188;

    private static JPanel buildPatientCard(Patient p, Doctor doctor, Runnable[] refresh) {
        Theme.AccentCard card = Theme.accentCard(statusColor(p.getStatus()));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(2000, CARD_HEIGHT));
        card.setPreferredSize(new Dimension(2000, CARD_HEIGHT));
        card.setMinimumSize(new Dimension(500, CARD_HEIGHT));

        JLabel noteLbl = new JLabel(" ");
        noteLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (p.isFlaggedForDoctor()) {
            noteLbl.setText("\u26A0 Flagged by nurse: " + p.getFlagReason());
            noteLbl.setForeground(Theme.DANGER);
            noteLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        } else if (p.isDischargeApprovedByDoctor()) {
            noteLbl.setText("\u2713 Discharge approved - awaiting reception.");
            noteLbl.setForeground(Theme.GREEN);
            noteLbl.setFont(new Font("SansSerif", Font.ITALIC, 12));
        } else {
            noteLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        }
        card.add(noteLbl);
        card.add(Box.createRigidArea(new Dimension(0, 4)));

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);
        headerRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel infoBlock = new JPanel();
        infoBlock.setOpaque(false);
        infoBlock.setLayout(new BoxLayout(infoBlock, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(p.getName());
        name.setFont(new Font("SansSerif", Font.BOLD, 16));
        name.setForeground(Theme.NAVY);
        name.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBlock.add(name);
        infoBlock.add(Box.createRigidArea(new Dimension(0, 4)));

        JLabel details = new JLabel("ID: " + p.getId() + "   \u2022   Age: " + p.getAge() + "   \u2022   Room: " + p.getRoom());
        details.setFont(new Font("SansSerif", Font.PLAIN, 12));
        details.setForeground(Theme.SUBTLE_GRAY);
        details.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBlock.add(details);
        infoBlock.add(Box.createRigidArea(new Dimension(0, 2)));

        JLabel complaint = new JLabel("Complaint: " + p.getComplaint());
        complaint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        complaint.setForeground(Theme.SUBTLE_GRAY);
        complaint.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBlock.add(complaint);

        headerRow.add(infoBlock, BorderLayout.WEST);

        JPanel badgeWrap = new JPanel(new BorderLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(modernBadge(p.getStatus().toUpperCase(), statusColor(p.getStatus())), BorderLayout.NORTH);
        headerRow.add(badgeWrap, BorderLayout.EAST);

        card.add(headerRow);
        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));

        JSeparator divider = new JSeparator();
        divider.setForeground(Theme.BORDER_GRAY);
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setMaximumSize(new Dimension(3000, 1));
        card.add(divider);
        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
        controls.setOpaque(false);
        controls.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> statusBox = new JComboBox<>(new String[]{"Critical", "Stable", "Recovering"});
        statusBox.setSelectedItem(p.getStatus().equals("Discharged") ? "Stable" : p.getStatus());
        sizeControl(statusBox, 118);
        JButton updateBtn = Theme.darkButton("Update Status");
        updateBtn.addActionListener(e -> {
            List<Patient> all = DataStore.loadPatients();
            for (Patient x : all) if (x.getId().equals(p.getId())) x.setStatus((String) statusBox.getSelectedItem());
            DataStore.savePatients(all);
            refresh[0].run();
        });

        JButton noteBtn = Theme.darkButton("Add Note");
        noteBtn.addActionListener(e -> {
            String note = JOptionPane.showInputDialog("Treatment note / prescription for " + p.getName() + ":");
            if (note != null && !note.trim().isEmpty()) {
                List<Patient> all = DataStore.loadPatients();
                for (Patient x : all) if (x.getId().equals(p.getId())) x.addTreatmentNote(doctor.getFullName(), note.trim());
                DataStore.savePatients(all);
                refresh[0].run();
            }
        });

        JButton historyBtn = Theme.darkButton("View Notes");
        historyBtn.addActionListener(e -> showHistory(p));

        JButton dischargeBtn = Theme.solidButton("Approve Discharge");
        dischargeBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(null,
                    "Mark " + p.getName() + " as medically clear for discharge?\n(Receptionist will complete the discharge.)",
                    "Approve Discharge", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                List<Patient> all = DataStore.loadPatients();
                for (Patient x : all) if (x.getId().equals(p.getId())) x.setDischargeApprovedByDoctor(true);
                DataStore.savePatients(all);
                refresh[0].run();
            }
        });

        List<User> otherDoctors = DataStore.loadUsersByRole("Doctor");
        JComboBox<String> transferBox = new JComboBox<>();
        for (User u : otherDoctors) if (!u.getUsername().equals(doctor.getUsername())) transferBox.addItem(u.getFullName() + " (" + u.getUsername() + ")");
        sizeControl(transferBox, 170);
        JButton transferBtn = Theme.darkButton("Transfer");
        transferBtn.addActionListener(e -> {
            String sel = (String) transferBox.getSelectedItem();
            if (sel == null) {
                JOptionPane.showMessageDialog(null, "No other doctor available to transfer to.");
                return;
            }
            String username = sel.substring(sel.indexOf('(') + 1, sel.indexOf(')'));
            List<Patient> all = DataStore.loadPatients();
            for (Patient x : all) if (x.getId().equals(p.getId())) x.setAssignedDoctor(username);
            DataStore.savePatients(all);
            refresh[0].run();
        });

        controls.add(statusBox);
        controls.add(updateBtn);
        controls.add(noteBtn);
        controls.add(historyBtn);
        controls.add(dischargeBtn);
        if (transferBox.getItemCount() > 0) {
            controls.add(transferBox);
            controls.add(transferBtn);
        }

        card.add(controls);
        return card;
    }

    static JLabel modernBadge(String text, Color bg) {
        JLabel l = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setBackground(bg);
        l.setForeground(Theme.WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 10));
        l.setBorder(new EmptyBorder(3, 9, 3, 9));
        return l;
    }

    static void sizeControl(JComponent c, int width) {
        Dimension d = new Dimension(width, Theme.BTN_HEIGHT);
        c.setPreferredSize(d);
        c.setMinimumSize(d);
        c.setMaximumSize(d);
    }

    private static void showHistory(Patient p) {
        StringBuilder sb = new StringBuilder();
        if (p.getTreatmentNotes().isEmpty()) sb.append("No notes yet.");
        for (String n : p.getTreatmentNotes()) {
            String[] parts = n.split("\\|", 3);
            if (parts.length == 3) sb.append(parts[0]).append(" - ").append(parts[1]).append(":\n  ").append(parts[2]).append("\n\n");
        }
        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(420, 320));
        JOptionPane.showMessageDialog(null, sp, "Treatment History - " + p.getName(), JOptionPane.PLAIN_MESSAGE);
    }

    static Color statusColor(String status) {
        switch (status) {
            case "Critical": return Theme.RED;
            case "Stable": return Theme.GREEN;
            case "Recovering": return Theme.ORANGE;
            default: return Theme.SUBTLE_GRAY;
        }
    }
}
