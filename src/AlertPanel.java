import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.*;
public class AlertPanel {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss");
    private static final int ESCALATE_AFTER_SECONDS = 60;

    public static JPanel build(User user, boolean showOnSiteButton) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(10, 0, 0, 0));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        JLabel heading = Theme.sectionLabel("\uD83D\uDEA8  Live Emergency Alerts");
        JButton sendAlertBtn = Theme.dangerButton("+ Send Alert");
        sendAlertBtn.setPreferredSize(new Dimension(140, 36));
        topRow.add(heading, BorderLayout.WEST);
        topRow.add(sendAlertBtn, BorderLayout.EAST);
        wrapper.add(topRow, BorderLayout.NORTH);

        JPanel feedList = new JPanel();
        feedList.setLayout(new BoxLayout(feedList, BoxLayout.Y_AXIS));
        feedList.setOpaque(false);

        JScrollPane scroll = new JScrollPane(feedList);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        wrapper.add(scroll, BorderLayout.CENTER);

        Runnable[] refresh = new Runnable[1];

        sendAlertBtn.addActionListener(e -> {
            showSendAlertDialog(user);
            refresh[0].run();
        });

        refresh[0] = () -> {
            feedList.removeAll();

            List<Alert> alerts = DataStore.loadAlerts();
            checkEscalations(alerts);

            Set<String> relevant = new HashSet<>(Arrays.asList(user.getRelevantAlertTypes()));

            alerts.sort((a, b) -> {
                boolean aRel = relevant.contains(a.getType());
                boolean bRel = relevant.contains(b.getType());
                if (aRel != bRel) return aRel ? -1 : 1;
                int pr = a.getPriority().ordinal() - b.getPriority().ordinal();
                if (pr != 0) return pr;
                return b.getTimestamp().compareTo(a.getTimestamp());
            });

            if (alerts.isEmpty()) {
                JLabel empty = new JLabel("No alerts yet.");
                empty.setForeground(Theme.SUBTLE_GRAY);
                empty.setBorder(new EmptyBorder(10, 5, 10, 5));
                feedList.add(empty);
            }

            for (Alert a : alerts) {
                feedList.add(buildAlertCard(a, user, relevant.contains(a.getType()), showOnSiteButton, refresh));
                feedList.add(Box.createRigidArea(new Dimension(0, 8)));
            }

            feedList.revalidate();
            feedList.repaint();
        };

        refresh[0].run();

        javax.swing.Timer timer = new javax.swing.Timer(4000, e -> refresh[0].run());
        timer.start();

        return wrapper;
    }

    private static void checkEscalations(List<Alert> alerts) {
        boolean changed = false;
        for (Alert a : alerts) {
            if (a.getStatus() == AlertStatus.PENDING && a.getPriority() == Priority.CRITICAL) {
                try {
                    LocalDateTime sent = LocalDateTime.parse(a.getTimestamp(), FMT);
                    long secs = ChronoUnit.SECONDS.between(sent, LocalDateTime.now());
                    if (secs > ESCALATE_AFTER_SECONDS) {
                        a.escalate();
                        changed = true;
                    }
                } catch (Exception ignored) { }
            }
        }
        if (changed) DataStore.saveAlerts(alerts);
    }

    private static JPanel buildAlertCard(Alert a, User user, boolean relevant, boolean showOnSiteButton, Runnable[] refresh) {
        Color accent = priorityAccentColor(a.getPriority());
        Theme.AccentCard card = Theme.accentCard(accent);
        card.setLayout(new BorderLayout(Theme.SPACE_MD, Theme.SPACE_XS));
        card.setMaximumSize(new Dimension(2000, 150));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (a.getStatus() == AlertStatus.ESCALATED) card.setCardFill(Theme.ESCALATED_BG);
        else if (a.getPriority() == Priority.CRITICAL && a.getStatus() == AlertStatus.PENDING) card.setCardFill(Theme.CRITICAL_BG);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        String tag = relevant ? "  [Priority for you]" : "";
        JLabel title = new JLabel(priorityIcon(a.getPriority()) + " " + a.getType() + " - Room " + a.getRoom() + tag);
        title.setFont(new Font("SansSerif", Font.BOLD, 15));
        title.setForeground(a.getPriority() == Priority.CRITICAL ? Theme.DANGER : Theme.LABEL_GRAY);
        titleRow.add(title, BorderLayout.WEST);
        titleRow.add(Theme.badge(a.getStatus().toString(), statusBadgeColor(a.getStatus())), BorderLayout.EAST);
        left.add(titleRow);

        JLabel meta = new JLabel("Sent by " + a.getSentBy() + " at " + a.getTimestamp());
        meta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        meta.setForeground(Theme.SUBTLE_GRAY);
        meta.setAlignmentX(Component.LEFT_ALIGNMENT);
        left.add(Box.createRigidArea(new Dimension(0, 4)));
        left.add(meta);

        if (a.getAcknowledgedBy() != null) {
            JLabel ack = new JLabel("Responding: " + a.getAcknowledgedBy() + " (since " + a.getAcknowledgedAt() + ")");
            ack.setFont(new Font("SansSerif", Font.PLAIN, 12));
            ack.setForeground(Theme.WARNING);
            left.add(ack);
        }
        if (a.getOnSiteNurse() != null) {
            JLabel onSite = new JLabel("On-site: Nurse " + a.getOnSiteNurse());
            onSite.setFont(new Font("SansSerif", Font.PLAIN, 12));
            onSite.setForeground(Theme.PRIMARY);
            left.add(onSite);
        }
        if (a.getResolvedBy() != null) {
            JLabel res = new JLabel("Resolved by " + a.getResolvedBy() + " at " + a.getResolvedAt());
            res.setFont(new Font("SansSerif", Font.PLAIN, 12));
            res.setForeground(Theme.SUCCESS);
            left.add(res);
        }

        card.add(left, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.SPACE_SM, 0));
        actions.setOpaque(false);

        if (a.getStatus() == AlertStatus.PENDING || a.getStatus() == AlertStatus.ESCALATED) {
            JButton ackBtn = Theme.darkButton("Acknowledge");
            ackBtn.addActionListener(e -> {
                List<Alert> all = DataStore.loadAlerts();
                for (Alert x : all) if (x.getId().equals(a.getId())) x.acknowledge(user.getFullName());
                DataStore.saveAlerts(all);
                refresh[0].run();
            });
            actions.add(ackBtn);
        }
        if (a.getStatus() == AlertStatus.ACKNOWLEDGED || a.getStatus() == AlertStatus.ESCALATED) {
            JButton resolveBtn = Theme.successButton("Resolve");
            resolveBtn.addActionListener(e -> {
                List<Alert> all = DataStore.loadAlerts();
                for (Alert x : all) if (x.getId().equals(a.getId())) x.resolve(user.getFullName());
                DataStore.saveAlerts(all);
                refresh[0].run();
            });
            actions.add(resolveBtn);
        }
        if (showOnSiteButton && a.getOnSiteNurse() == null && a.getStatus() != AlertStatus.RESOLVED) {
            JButton onSiteBtn = Theme.darkButton("I'm at the scene");
            onSiteBtn.addActionListener(e -> {
                List<Alert> all = DataStore.loadAlerts();
                for (Alert x : all) if (x.getId().equals(a.getId())) x.setOnSiteNurse(user.getFullName());
                DataStore.saveAlerts(all);
                refresh[0].run();
            });
            actions.add(onSiteBtn);
        }

        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private static Color priorityAccentColor(Priority p) {
        switch (p) {
            case CRITICAL: return Theme.DANGER;
            case HIGH: return Theme.WARNING;
            case MEDIUM: return Theme.CYAN_ACCENT;
            default: return Theme.SUBTLE_GRAY;
        }
    }

    private static Color statusBadgeColor(AlertStatus s) {
        switch (s) {
            case PENDING: return Theme.DANGER;
            case ESCALATED: return Theme.DANGER;
            case ACKNOWLEDGED: return Theme.WARNING;
            case RESOLVED: return Theme.SUCCESS;
            default: return Theme.SUBTLE_GRAY;
        }
    }

    private static String priorityIcon(Priority p) {
        switch (p) {
            case CRITICAL: return "\uD83D\uDD34";
            case HIGH: return "\uD83D\uDFE0";
            case MEDIUM: return "\uD83D\uDFE1";
            default: return "\u26AA";
        }
    }

    private static void showSendAlertDialog(User user) {
        JComboBox<String> typeBox = new JComboBox<>(DataStore.ALERT_TYPES);
        JTextField roomField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Alert Type:"));
        panel.add(typeBox);
        panel.add(new JLabel("Room Number:"));
        panel.add(roomField);

        int result = JOptionPane.showConfirmDialog(null, panel, "Send Emergency Alert",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String room = roomField.getText().trim();
            if (room.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Please enter a room number.");
                return;
            }
            String type = (String) typeBox.getSelectedItem();
            List<Alert> alerts = DataStore.loadAlerts();
            Alert alert = new Alert(DataStore.nextAlertId(alerts), type, room, Alert.priorityFor(type),
                    AlertStatus.PENDING, DataStore.timestamp(), user.getFullName(), null, null, null, null, null);
            alerts.add(alert);
            DataStore.saveAlerts(alerts);
            JOptionPane.showMessageDialog(null, "Alert sent successfully.");
        }
    }
}
