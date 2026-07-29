import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class ReceptionistDashboard {

    public static JPanel build(Receptionist receptionist, JFrame frame) {
        JPanel root = new JPanel(new BorderLayout());
        root.add(receptionist.buildHeader(frame), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.62);
        split.setBorder(null);
        split.setDividerSize(6);

        split.setLeftComponent(buildLeftPanel(receptionist));

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.LIGHT_GRAY);
        right.setBorder(new EmptyBorder(Theme.SPACE_LG, Theme.SPACE_MD, Theme.SPACE_LG, Theme.SPACE_LG));
        right.add(AlertPanel.build(receptionist, false), BorderLayout.CENTER);
        split.setRightComponent(right);

        root.add(split, BorderLayout.CENTER);
        return root;
    }

    private static JPanel buildLeftPanel(Receptionist receptionist) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.WHITE);
        wrapper.setBorder(new EmptyBorder(Theme.SPACE_LG, Theme.SPACE_LG, Theme.SPACE_LG, Theme.SPACE_MD));
        JPanel nav = Theme.sidebarNav(
                new String[]{"\uD83D\uDCDD", "\uD83D\uDC65", "\uD83D\uDECF"},
                new String[]{"Register", "Patients", "Rooms"},
                new JPanel[]{buildRegisterPanel(receptionist), buildPatientsPanel(), buildRoomsPanel()}
        );

        wrapper.add(Theme.sectionLabel("\uD83C\uDFE5  Front Desk"), BorderLayout.NORTH);
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.setBorder(new EmptyBorder(Theme.SPACE_MD, 0, 0, 0));
        holder.add(nav, BorderLayout.CENTER);
        wrapper.add(holder, BorderLayout.CENTER);
        return wrapper;
    }
    private static JPanel buildRegisterPanel(Receptionist receptionist) {
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false);
        root.setBorder(new EmptyBorder(Theme.SPACE_MD, Theme.SPACE_SM, Theme.SPACE_MD, Theme.SPACE_SM));

        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setOpaque(false);

        JLabel formTitle = new JLabel("Admit New Patient");
        formTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        formTitle.setForeground(Theme.NAVY);
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(formTitle);
        formCard.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));

        JTextField nameField = new JTextField();
        JTextField ageField = new JTextField();
        JTextField complaintField = new JTextField();
        JComboBox<String> roomBox = new JComboBox<>();
        JComboBox<String> doctorBox = new JComboBox<>();
        JComboBox<String> nurseBox = new JComboBox<>();

        Runnable reloadDropdowns = () -> {
            String selRoom = (String) roomBox.getSelectedItem();
            roomBox.removeAllItems();
            for (Room r : DataStore.loadRooms()) if (!r.isOccupied()) roomBox.addItem(r.getRoomNumber());
            if (selRoom != null) roomBox.setSelectedItem(selRoom);

            String selDoctor = (String) doctorBox.getSelectedItem();
            doctorBox.removeAllItems();
            for (User u : DataStore.loadUsersByRole("Doctor")) doctorBox.addItem(u.getFullName() + " (" + u.getUsername() + ")");
            if (selDoctor != null) doctorBox.setSelectedItem(selDoctor);

            String selNurse = (String) nurseBox.getSelectedItem();
            nurseBox.removeAllItems();
            for (User u : DataStore.loadUsersByRole("Nurse")) nurseBox.addItem(u.getFullName() + " (" + u.getUsername() + ")");
            if (selNurse != null) nurseBox.setSelectedItem(selNurse);
        };
        reloadDropdowns.run();
        Timer dropdownTimer = new Timer(4000, e -> reloadDropdowns.run());
        dropdownTimer.start();

        formCard.add(field("Patient Name", nameField));
        formCard.add(field("Age", ageField));
        formCard.add(field("Complaint / Reason for Admission", complaintField));
        formCard.add(comboField("Assign Room (vacant only)", roomBox));
        formCard.add(comboField("Assign Doctor", doctorBox));
        formCard.add(comboField("Assign Nurse", nurseBox));

        JButton refreshBtn = Theme.darkButton("Refresh Lists");
        refreshBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        refreshBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension refreshSize = new Dimension(150, 28);
        refreshBtn.setPreferredSize(refreshSize);
        refreshBtn.setMaximumSize(refreshSize);
        refreshBtn.setMinimumSize(refreshSize);
        refreshBtn.addActionListener(e -> reloadDropdowns.run());

        JButton registerBtn = Theme.solidButton("Admit Patient");
        registerBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        registerBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension admitSize = new Dimension(FIELD_WIDTH, 42);
        registerBtn.setPreferredSize(admitSize);
        registerBtn.setMaximumSize(admitSize);
        registerBtn.setMinimumSize(admitSize);
        registerBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String ageStr = ageField.getText().trim();
            String complaint = complaintField.getText().trim();
            String room = (String) roomBox.getSelectedItem();
            String doctorSel = (String) doctorBox.getSelectedItem();
            String nurseSel = (String) nurseBox.getSelectedItem();

            if (name.isEmpty() || ageStr.isEmpty() || complaint.isEmpty() || room == null
                    || doctorSel == null || nurseSel == null) {
                JOptionPane.showMessageDialog(null, "Please fill all fields. (Make sure at least one Doctor and Nurse are registered, and a room is free.)");
                return;
            }
            int age;
            try { age = Integer.parseInt(ageStr); } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Age must be a number.");
                return;
            }
            String doctorUsername = doctorSel.substring(doctorSel.indexOf('(') + 1, doctorSel.indexOf(')'));
            String nurseUsername = nurseSel.substring(nurseSel.indexOf('(') + 1, nurseSel.indexOf(')'));

            List<Patient> patients = DataStore.loadPatients();
            String id = DataStore.nextPatientId(patients);
            Patient patient = new Patient(id, name, age, complaint, room, doctorUsername, nurseUsername, "Critical", false);
            patients.add(patient);
            DataStore.savePatients(patients);

            List<Room> rooms = DataStore.loadRooms();
            for (Room r : rooms) if (r.getRoomNumber().equals(room)) { r.setOccupied(true); r.setPatientId(id); }
            DataStore.saveRooms(rooms);

            JOptionPane.showMessageDialog(null, "Patient " + name + " admitted to Room " + room + " (ID: " + id + ").");
            nameField.setText("");
            ageField.setText("");
            complaintField.setText("");
            reloadDropdowns.run();
        });

        formCard.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_XS)));
        formCard.add(refreshBtn);
        formCard.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));
        formCard.add(registerBtn);

        root.add(formCard, BorderLayout.NORTH);
        return root;
    }

    private static JPanel buildPatientsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(0, Theme.SPACE_MD));
        wrapper.setOpaque(false);

        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_MD, 0));
        statsRow.setOpaque(false);
        wrapper.add(statsRow, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        wrapper.add(scroll, BorderLayout.CENTER);

        Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            list.removeAll();
            List<Patient> patients = DataStore.loadPatients();
            List<Room> rooms = DataStore.loadRooms();
            boolean any = false;
            int active = 0, readyForDischarge = 0;
            for (Patient p : patients) {
                if (p.getStatus().equals("Discharged")) continue;
                any = true;
                active++;
                if (p.isDischargeApprovedByDoctor()) readyForDischarge++;
                list.add(buildPatientRow(p, rooms, refresh));
                list.add(Box.createRigidArea(new Dimension(0, 8)));
            }
            if (!any) {
                JLabel empty = new JLabel("No active patients.");
                empty.setForeground(Theme.SUBTLE_GRAY);
                list.add(empty);
            }
            statsRow.removeAll();
            statsRow.add(Theme.statCard("Active Patients", String.valueOf(active), Theme.PRIMARY));
            statsRow.add(Theme.statCard("Ready to Discharge", String.valueOf(readyForDischarge), Theme.SUCCESS));
            statsRow.revalidate();
            statsRow.repaint();
            list.revalidate();
            list.repaint();
        };
        refresh[0].run();
        Timer timer = new Timer(6000, e -> refresh[0].run());
        timer.start();

        return wrapper;
    }

    private static JPanel buildPatientRow(Patient p, List<Room> rooms, Runnable[] refresh) {
        Color accent = p.isDischargeApprovedByDoctor() ? Theme.SUCCESS : DoctorDashboard.statusColor(p.getStatus());
        Theme.AccentCard card = Theme.accentCard(accent);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(2000, 140));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel info = new JLabel(p.getName() + "  (" + p.getId() + ")  -  Room " + p.getRoom());
        info.setFont(new Font("SansSerif", Font.BOLD, 14));
        titleRow.add(info, BorderLayout.WEST);
        if (p.isDischargeApprovedByDoctor()) {
            titleRow.add(Theme.badge("DISCHARGE APPROVED", Theme.SUCCESS), BorderLayout.EAST);
        } else {
            titleRow.add(Theme.badge(p.getStatus().toUpperCase(), DoctorDashboard.statusColor(p.getStatus())), BorderLayout.EAST);
        }
        card.add(titleRow);
        card.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        controls.setOpaque(false);

        JComboBox<String> roomBox = new JComboBox<>();
        for (Room r : rooms) if (!r.isOccupied() || r.getRoomNumber().equals(p.getRoom())) roomBox.addItem(r.getRoomNumber());
        roomBox.setSelectedItem(p.getRoom());
        JButton moveBtn = Theme.darkButton("Move Room");
        moveBtn.addActionListener(e -> {
            String newRoom = (String) roomBox.getSelectedItem();
            if (newRoom == null || newRoom.equals(p.getRoom())) return;
            List<Patient> all = DataStore.loadPatients();
            List<Room> allRooms = DataStore.loadRooms();
            for (Patient x : all) if (x.getId().equals(p.getId())) x.setRoom(newRoom);
            for (Room r : allRooms) {
                if (r.getRoomNumber().equals(p.getRoom())) { r.setOccupied(false); r.setPatientId(""); }
                if (r.getRoomNumber().equals(newRoom)) { r.setOccupied(true); r.setPatientId(p.getId()); }
            }
            DataStore.savePatients(all);
            DataStore.saveRooms(allRooms);
            refresh[0].run();
        });

        JButton dischargeBtn = Theme.solidButton("Complete Discharge");
        dischargeBtn.setEnabled(p.isDischargeApprovedByDoctor());
        dischargeBtn.addActionListener(e -> {
            List<Patient> all = DataStore.loadPatients();
            List<Room> allRooms = DataStore.loadRooms();
            for (Patient x : all) if (x.getId().equals(p.getId())) x.setStatus("Discharged");
            for (Room r : allRooms) if (r.getRoomNumber().equals(p.getRoom())) { r.setOccupied(false); r.setPatientId(""); }
            DataStore.savePatients(all);
            DataStore.saveRooms(allRooms);
            refresh[0].run();
        });

        controls.add(new JLabel("Room:"));
        controls.add(roomBox);
        controls.add(moveBtn);
        controls.add(dischargeBtn);

        card.add(controls);
        return card;
    }

    private static JPanel buildRoomsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel grid = new JPanel(new GridLayout(0, 3, 10, 10));
        grid.setOpaque(false);
        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        panel.add(scroll, BorderLayout.CENTER);

        Runnable refresh = () -> {
            grid.removeAll();
            for (Room r : DataStore.loadRooms()) {
                JPanel cell = new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(getBackground());
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                        g2.setColor(Theme.BORDER_GRAY);
                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                cell.setOpaque(false);
                cell.setBackground(r.isOccupied() ? Theme.CRITICAL_BG : new Color(0xE3, 0xF6, 0xE6));
                cell.setPreferredSize(new Dimension(130, 68));
                String icon = r.isOccupied() ? "\uD83D\uDECF\uFE0F" : "\u2705";
                JLabel lbl = new JLabel("<html><center>" + icon + " <b>Room " + r.getRoomNumber() + "</b><br>" +
                        (r.isOccupied() ? "Occupied" : "Vacant") + (r.isSecured() ? "<br>\uD83D\uDD12 Locked" : "") + "</center></html>",
                        SwingConstants.CENTER);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                cell.add(lbl, BorderLayout.CENTER);
                grid.add(cell);
            }
            grid.revalidate();
            grid.repaint();
        };
        refresh.run();
        Timer timer = new Timer(6000, e -> refresh.run());
        timer.start();

        return panel;
    }

    private static final int FIELD_WIDTH = 380;
    private static final int FIELD_HEIGHT = 32;

    private static JPanel field(String label, JTextField f) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension wrapSize = new Dimension(FIELD_WIDTH, 60);
        wrapper.setMaximumSize(wrapSize);
        wrapper.setPreferredSize(wrapSize);

        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(Theme.LABEL_GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);

        Dimension fSize = new Dimension(FIELD_WIDTH, FIELD_HEIGHT);
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setPreferredSize(fSize);
        f.setMaximumSize(fSize);
        f.setMinimumSize(fSize);
        f.setBorder(BorderFactory.createCompoundBorder(Theme.roundedLine(), new EmptyBorder(4, 8, 4, 8)));

        wrapper.add(l);
        wrapper.add(Box.createRigidArea(new Dimension(0, 4)));
        wrapper.add(f);
        wrapper.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));
        return wrapper;
    }

    private static JPanel comboField(String label, JComboBox<String> box) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);
        Dimension wrapSize = new Dimension(FIELD_WIDTH, 60);
        wrapper.setMaximumSize(wrapSize);
        wrapper.setPreferredSize(wrapSize);

        JLabel l = new JLabel(label);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(Theme.LABEL_GRAY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);

        Dimension bSize = new Dimension(FIELD_WIDTH, FIELD_HEIGHT);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.setPreferredSize(bSize);
        box.setMaximumSize(bSize);
        box.setMinimumSize(bSize);

        wrapper.add(l);
        wrapper.add(Box.createRigidArea(new Dimension(0, 4)));
        wrapper.add(box);
        wrapper.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));
        return wrapper;
    }
}
