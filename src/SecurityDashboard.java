import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;

public class SecurityDashboard {

    public static JPanel build(SecurityStaff security, JFrame frame) {
        JPanel root = new JPanel(new BorderLayout());
        root.add(security.buildHeader(frame), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        split.setDividerSize(6);

        split.setLeftComponent(buildLeftPanel(security));

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(Theme.LIGHT_GRAY);
        right.setBorder(new EmptyBorder(Theme.SPACE_LG, Theme.SPACE_MD, Theme.SPACE_LG, Theme.SPACE_LG));
        right.add(AlertPanel.build(security, false), BorderLayout.CENTER);
        split.setRightComponent(right);

        root.add(split, BorderLayout.CENTER);
        return root;
    }

    private static JPanel buildLeftPanel(SecurityStaff security) {
        JPanel wrapper = new JPanel();
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setBackground(Theme.WHITE);
        wrapper.setBorder(new EmptyBorder(Theme.SPACE_LG, Theme.SPACE_LG, Theme.SPACE_LG, Theme.SPACE_MD));

        JPanel nav = Theme.sidebarNav(
                new String[]{"\uD83D\uDD10", "\uD83D\uDCCB", "\uD83D\uDEAA"},
                new String[]{"Lockdown", "Incidents", "Entry Log"},
                new JPanel[]{buildRoomPanel(security), buildIncidentPanel(), buildVisitorPanel(security)}
        );

        wrapper.add(Theme.sectionLabel("\uD83D\uDEE1  Security Operations"));
        wrapper.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_MD)));
        nav.setAlignmentX(Component.LEFT_ALIGNMENT);
        nav.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        wrapper.add(nav);
        return wrapper;
    }

    private static JPanel buildRoomPanel(SecurityStaff security) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        panel.add(scroll, BorderLayout.CENTER);

        Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            list.removeAll();
            List<Room> rooms = DataStore.loadRooms();
            for (Room r : rooms) {
                Color accent = r.isSecured() ? Theme.DANGER : (r.isOccupied() ? Theme.WARNING : Theme.SUCCESS);
                Theme.AccentCard row = Theme.accentCard(accent);
                row.setLayout(new BorderLayout(Theme.SPACE_MD, 0));
                row.setMaximumSize(new Dimension(2000, 64));
                row.setAlignmentX(Component.LEFT_ALIGNMENT);

                String occ = r.isOccupied() ? "Occupied" : "Vacant";
                JLabel lbl = new JLabel("Room " + r.getRoomNumber() + "   \u2022   " + occ);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 13));
                lbl.setForeground(Theme.LABEL_GRAY);

                JPanel leftSide = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SPACE_SM, 0));
                leftSide.setOpaque(false);
                leftSide.add(lbl);
                if (r.isSecured()) leftSide.add(Theme.badge("LOCKED", Theme.DANGER));

                JButton toggle = r.isSecured() ? Theme.darkButton("Unlock") : Theme.dangerButton("Lockdown");
                toggle.addActionListener(e -> {
                    List<Room> all = DataStore.loadRooms();
                    for (Room x : all) if (x.getRoomNumber().equals(r.getRoomNumber())) x.setSecured(!x.isSecured());
                    DataStore.saveRooms(all);
                    DataStore.appendIncident(security.getFullName(),
                            "Room " + r.getRoomNumber() + (r.isSecured() ? " unlocked" : " placed under lockdown"));
                    refresh[0].run();
                });

                row.add(leftSide, BorderLayout.CENTER);
                row.add(toggle, BorderLayout.EAST);
                list.add(row);
                list.add(Box.createRigidArea(new Dimension(0, Theme.SPACE_SM)));
            }
            list.revalidate();
            list.repaint();
        };
        refresh[0].run();
        Timer timer = new Timer(6000, e -> refresh[0].run());
        timer.start();

        return panel;
    }

    private static JPanel buildIncidentPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setBorder(new EmptyBorder(Theme.SPACE_SM, Theme.SPACE_SM, Theme.SPACE_SM, Theme.SPACE_SM));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(Theme.roundedLine());
        panel.add(scroll, BorderLayout.CENTER);

        Runnable refresh = () -> {
            StringBuilder sb = new StringBuilder();
            List<String> lines = DataStore.loadIncidents();
            if (lines.isEmpty()) sb.append("No incidents logged yet.");
            for (int i = lines.size() - 1; i >= 0; i--) {
                String[] p = lines.get(i).split(",", 3);
                if (p.length == 3) sb.append(p[0]).append(" - ").append(p[1]).append(": ").append(p[2]).append("\n");
            }
            area.setText(sb.toString());
        };
        refresh.run();
        Timer timer = new Timer(6000, e -> refresh.run());
        timer.start();

        return panel;
    }

    private static JPanel buildVisitorPanel(SecurityStaff security) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setOpaque(false);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setBorder(new EmptyBorder(Theme.SPACE_SM, Theme.SPACE_SM, Theme.SPACE_SM, Theme.SPACE_SM));
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(Theme.roundedLine());
        panel.add(scroll, BorderLayout.CENTER);

        JPanel addRow = new JPanel(new BorderLayout(Theme.SPACE_SM, 0));
        addRow.setOpaque(false);
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(Theme.roundedLine(), new EmptyBorder(8, 10, 8, 10)));
        JButton addBtn = Theme.solidButton("Log Entry");
        addRow.add(field, BorderLayout.CENTER);
        addRow.add(addBtn, BorderLayout.EAST);
        addRow.setBorder(new EmptyBorder(Theme.SPACE_SM, 0, 0, 0));
        panel.add(addRow, BorderLayout.SOUTH);

        Runnable[] refresh = new Runnable[1];
        refresh[0] = () -> {
            StringBuilder sb = new StringBuilder();
            List<String> lines = DataStore.loadVisitorLog();
            if (lines.isEmpty()) sb.append("No entries logged yet.");
            for (int i = lines.size() - 1; i >= 0; i--) {
                String[] p = lines.get(i).split(",", 3);
                if (p.length == 3) sb.append(p[0]).append(" - ").append(p[1]).append(": ").append(p[2]).append("\n");
            }
            area.setText(sb.toString());
        };
        refresh[0].run();

        addBtn.addActionListener(e -> {
            String text = field.getText().trim();
            if (!text.isEmpty()) {
                DataStore.appendVisitorLog(security.getFullName(), text);
                field.setText("");
                refresh[0].run();
            }
        });

        return panel;
    }
}
