import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class NurseDashboard {

    public static JPanel build(Nurse nurse, JFrame frame) {
        JPanel root = new JPanel(new BorderLayout());
        root.add(nurse.buildHeader(frame), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.6);
        split.setBorder(null);
        split.setDividerSize(6);

        split.setLeftComponent(buildPatientPanel(nurse));
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.LIGHT_GRAY);
        right.setBorder(new EmptyBorder(Theme.SPACE_LG, Theme.SPACE_MD, Theme.SPACE_LG, Theme.SPACE_LG));
        right.add(AlertPanel.build(nurse, true), BorderLayout.CENTER);
        split.setRightComponent(right);

        root.add(split, BorderLayout.CENTER);
        return root;
    }

    private static JPanel buildPatientPanel(Nurse nurse) {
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
                if (!nurse.getUsername().equals(p.getAssignedNurse())) continue;
                if (p.getStatus().equals("Discharged")) continue;
                any = true;
                total++;
                if ("Critical".equals(p.getStatus())) critical++;
                list.add(buildPatientCard(p, nurse, refresh));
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

    private static final int CARD_HEIGHT = 184;

    private static JPanel buildPatientCard(Patient p, Nurse nurse, Runnable[] refresh) {
        Theme.AccentCard card = Theme.accentCard(DoctorDashboard.statusColor(p.getStatus()));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(2000, CARD_HEIGHT));
        card.setPreferredSize(new Dimension(2000, CARD_HEIGHT));
        card.setMinimumSize(new Dimension(500, CARD_HEIGHT));

        // ---- Patient info (left-aligned) + compact status badge (top-right) ----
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

        JLabel details = new JLabel("ID: " + p.getId() + "   \u2022   Room: " + p.getRoom());
        details.setFont(new Font("SansSerif", Font.PLAIN, 12));
        details.setForeground(Theme.SUBTLE_GRAY);
        details.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBlock.add(details);
        infoBlock.add(Box.createRigidArea(new Dimension(0, 2)));

        // Explicit status text (in addition to the badge) so a doctor's status update is
        // immediately clear to the nurse on the next refresh, not just via badge color.
        JLabel statusLbl = new JLabel("Status: " + p.getStatus());
        statusLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusLbl.setForeground(DoctorDashboard.statusColor(p.getStatus()));
        statusLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBlock.add(statusLbl);
        infoBlock.add(Box.createRigidArea(new Dimension(0, 2)));

        JLabel doctorLbl = new JLabel("Doctor: " + p.getAssignedDoctor());
        doctorLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
        doctorLbl.setForeground(Theme.SUBTLE_GRAY);
        doctorLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoBlock.add(doctorLbl);

        headerRow.add(infoBlock, BorderLayout.WEST);

        JPanel badgeWrap = new JPanel(new BorderLayout());
        badgeWrap.setOpaque(false);
        badgeWrap.add(DoctorDashboard.modernBadge(p.getStatus().toUpperCase(), DoctorDashboard.statusColor(p.getStatus())), BorderLayout.NORTH);
        headerRow.add(badgeWrap, BorderLayout.EAST);

        card.add(headerRow);
        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));

        JSeparator divider = new JSeparator();
        divider.setForeground(Theme.BORDER_GRAY);
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setMaximumSize(new Dimension(3000, 1));
        card.add(divider);
        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));

        // ---- Action row: everything in one aligned horizontal line ----
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
        controls.setOpaque(false);
        controls.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton vitalsBtn = Theme.darkButton("Log Vitals");
        vitalsBtn.addActionListener(e -> {
            JTextField temp = new JTextField();
            JTextField bp = new JTextField();
            JTextField pulse = new JTextField();
            JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
            panel.add(new JLabel("Temperature (F):"));
            panel.add(temp);
            panel.add(new JLabel("Blood Pressure:"));
            panel.add(bp);
            panel.add(new JLabel("Pulse (bpm):"));
            panel.add(pulse);
            int res = JOptionPane.showConfirmDialog(null, panel, "Log Vitals - " + p.getName(), JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                List<Patient> all = DataStore.loadPatients();
                for (Patient x : all) if (x.getId().equals(p.getId()))
                    x.addVitals(nurse.getFullName(), temp.getText().trim(), bp.getText().trim(), pulse.getText().trim());
                DataStore.savePatients(all);
                refresh[0].run();
            }
        });

        JButton medBtn = Theme.darkButton("Log Medicine Given");
        medBtn.addActionListener(e -> {
            String med = JOptionPane.showInputDialog("Medicine given to " + p.getName() + ":");
            if (med != null && !med.trim().isEmpty()) {
                List<Patient> all = DataStore.loadPatients();
                for (Patient x : all) if (x.getId().equals(p.getId())) x.addMedicine(nurse.getFullName(), med.trim());
                DataStore.savePatients(all);
                refresh[0].run();
            }
        });

        JButton notesBtn = Theme.darkButton("Doctor's Notes");
        notesBtn.addActionListener(e -> showDoctorNotes(p));

        JButton logBtn = Theme.darkButton("View Care Log");
        logBtn.addActionListener(e -> showCareLog(p));

        JButton flagBtn = Theme.solidButton("Flag for Doctor");
        flagBtn.addActionListener(e -> {
            String reason = JOptionPane.showInputDialog("What change in condition are you flagging for " + p.getName() + "?");
            if (reason != null && !reason.trim().isEmpty()) {
                List<Patient> all = DataStore.loadPatients();
                for (Patient x : all) if (x.getId().equals(p.getId())) x.flagForDoctor(reason.trim());
                DataStore.savePatients(all);
                JOptionPane.showMessageDialog(null, "Doctor has been flagged.");
                refresh[0].run();
            }
        });

        Dimension actionBtnSize = new Dimension(160, Theme.BTN_HEIGHT);
        for (JButton b : new JButton[]{vitalsBtn, medBtn, notesBtn, logBtn, flagBtn}) {
            b.setPreferredSize(actionBtnSize);
            b.setMinimumSize(actionBtnSize);
            b.setMaximumSize(actionBtnSize);
        }

        controls.add(vitalsBtn);
        controls.add(medBtn);
        controls.add(notesBtn);
        controls.add(logBtn);
        controls.add(flagBtn);

        card.add(controls);
        return card;
    }

    private static void showDoctorNotes(Patient p) {
        StringBuilder sb = new StringBuilder();
        if (p.getTreatmentNotes().isEmpty()) sb.append("No notes from doctor yet.");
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
        JOptionPane.showMessageDialog(null, sp, "Doctor's Notes (read-only) - " + p.getName(), JOptionPane.PLAIN_MESSAGE);
    }

    private static void showCareLog(Patient p) {
        StringBuilder sb = new StringBuilder("--- Vitals ---\n");
        for (String v : p.getVitalsLog()) {
            String[] parts = v.split("\\|");
            if (parts.length >= 5) sb.append(parts[0]).append(" by ").append(parts[1])
                    .append(" - Temp:").append(parts[2]).append(" BP:").append(parts[3]).append(" Pulse:").append(parts[4]).append("\n");
        }
        sb.append("\n--- Medicine Given ---\n");
        for (String m : p.getMedicineLog()) {
            String[] parts = m.split("\\|", 3);
            if (parts.length == 3) sb.append(parts[0]).append(" by ").append(parts[1]).append(": ").append(parts[2]).append("\n");
        }
        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(420, 320));
        JOptionPane.showMessageDialog(null, sp, "Care Log - " + p.getName(), JOptionPane.PLAIN_MESSAGE);
    }
}