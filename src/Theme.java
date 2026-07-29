import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.*;
public class Theme {

    public static final Color PRIMARY      = new Color(0x25, 0x63, 0xEB);
    public static final Color PRIMARY_DARK = new Color(0x1D, 0x4E, 0xD8);
    public static final Color CYAN_ACCENT  = new Color(0x06, 0xB6, 0xD4);
    public static final Color NAVY         = new Color(0x0F, 0x1B, 0x2E);
    public static final Color NAVY_HOVER   = new Color(0x1A, 0x2A, 0x42);
    public static final Color BG           = new Color(0xF4, 0xF6, 0xF9);
    public static final Color WHITE        = Color.WHITE;
    public static final Color SUBTLE_GRAY  = new Color(0x83, 0x8D, 0x96);
    public static final Color LABEL_GRAY   = new Color(0x40, 0x48, 0x52);
    public static final Color BORDER_GRAY  = new Color(0xE1, 0xE5, 0xEA);

    public static final Color DANGER  = new Color(0xE1, 0x1D, 0x48);
    public static final Color WARNING = new Color(0xF5, 0x9E, 0x0B);
    public static final Color SUCCESS = new Color(0x16, 0xA3, 0x4A);

    public static final Color RED = DANGER;
    public static final Color DARK = NAVY;
    public static final Color LIGHT_GRAY = BG;
    public static final Color GREEN = SUCCESS;
    public static final Color ORANGE = WARNING;

    public static final Color CRITICAL_BG  = new Color(0xFC, 0xE4, 0xE9);
    public static final Color ESCALATED_BG = new Color(0xF7, 0xAE, 0xBE);

    public static final int SPACE_XS = 4;
    public static final int SPACE_SM = 8;
    public static final int SPACE_MD = 16;
    public static final int SPACE_LG = 24;
    public static final int SPACE_XL = 32;

    public static final int BTN_HEIGHT    = 38;
    public static final int BTN_MIN_WIDTH = 108;

    public static final Font FONT_HEADING   = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_BODY      = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_LABEL     = new Font("SansSerif", Font.BOLD, 12);

    public static JButton solidButton(String text) {
        return styledButton(text, PRIMARY, PRIMARY_DARK, WHITE);
    }

    public static JButton darkButton(String text) {
        return styledButton(text, NAVY, NAVY_HOVER, WHITE);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, DANGER, DANGER.darker(), WHITE);
    }

    public static JButton successButton(String text) {
        return styledButton(text, SUCCESS, SUCCESS.darker(), WHITE);
    }

    public static JButton ghostButton(String text) {
        JButton btn = styledButton(text, WHITE, BG, PRIMARY);
        btn.setContentAreaFilled(false);
        return btn;
    }

    private static JButton styledButton(String text, Color bg, Color hoverBg, Color fg) {
        JButton btn = new JButton(text) {
            private boolean hover = false;
            {
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
                    @Override public void mouseExited(java.awt.event.MouseEvent e) { hover = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(!isEnabled() ? new Color(0xC2, 0xC8, 0xCE) : (hover ? hoverBg : getBackground()));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                if (bg == WHITE) { // outline style needs a visible border
                    g2.setColor(BORDER_GRAY);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
            @Override protected void paintBorder(Graphics g) { /* handled in paintComponent */ }
        };
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_BODY_BOLD);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setBorder(new EmptyBorder(0, SPACE_MD, 0, SPACE_MD));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        FontMetrics fm = btn.getFontMetrics(FONT_BODY_BOLD);
        int width = Math.max(BTN_MIN_WIDTH, fm.stringWidth(text) + 2 * SPACE_LG);
        Dimension size = new Dimension(width, BTN_HEIGHT);
        btn.setPreferredSize(size);
        btn.setMinimumSize(size);
        return btn;
    }

    public static Color statusColorFor(String status) {
        if (status == null) return SUBTLE_GRAY;
        switch (status) {
            case "Critical": return DANGER;
            case "Stable": return SUCCESS;
            case "Recovering": return WARNING;
            default: return SUBTLE_GRAY;
        }
    }

    public static JLabel badge(String text, Color bg) {
        JLabel l = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setOpaque(false);
        l.setBackground(bg);
        l.setForeground(WHITE);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setBorder(new EmptyBorder(4, 12, 4, 12));
        return l;
    }

    public static Border roundedLine() { return roundedLine(BORDER_GRAY, 1, 12); }

    public static Border roundedLine(Color color, int thickness, int radius) {
        return new RoundedLineBorder(color, thickness, radius);
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(roundedLine(),
                new EmptyBorder(SPACE_MD, SPACE_LG, SPACE_MD, SPACE_LG));
    }

    public static Border cardBorder(int pad) {
        return BorderFactory.createCompoundBorder(roundedLine(), new EmptyBorder(pad, pad, pad, pad));
    }

    public static TitledBorder titledCardBorder(String title) {
        TitledBorder b = BorderFactory.createTitledBorder(roundedLine(), title);
        b.setTitleFont(FONT_BODY_BOLD);
        b.setTitleColor(LABEL_GRAY);
        return b;
    }

    public static TitledBorder cardBorder(String title) { return titledCardBorder(title); }

    public static JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("SansSerif", Font.BOLD, 18));
        l.setForeground(NAVY);
        return l;
    }

    public static class AccentCard extends JPanel {
        private final Color accent;
        private Color fill = WHITE;

        public AccentCard(Color accent) {
            this.accent = accent;
            setOpaque(false);
            setBorder(new EmptyBorder(SPACE_MD, SPACE_MD + 6, SPACE_MD, SPACE_MD));
        }

        public void setCardFill(Color fill) { this.fill = fill; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int arc = 12;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            g2.setColor(BORDER_GRAY);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);

            Shape oldClip = g2.getClip();
            g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
            g2.setColor(accent);
            g2.fillRect(0, 0, 5, getHeight());
            g2.setClip(oldClip);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static AccentCard accentCard(Color accent) { return new AccentCard(accent); }

    public static JPanel statCard(String label, String value, Color accent) {
        AccentCard card = accentCard(accent);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("SansSerif", Font.BOLD, 26));
        valLbl.setForeground(NAVY);
        valLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLbl = new JLabel(label.toUpperCase());
        lblLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblLbl.setForeground(SUBTLE_GRAY);
        lblLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(valLbl);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(lblLbl);
        card.setPreferredSize(new Dimension(170, 84));
        card.setMinimumSize(new Dimension(140, 84));
        return card;
    }

    public static JPanel sidebarNav(String[] icons, String[] labels, JPanel[] panels) {
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false);

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(180, 0));
        sidebar.setBorder(new EmptyBorder(SPACE_LG, SPACE_SM, SPACE_LG, SPACE_SM));

        CardLayout cl = new CardLayout();
        JPanel content = new JPanel(cl);
        content.setOpaque(false);

        JButton[] navButtons = new JButton[labels.length];
        for (int i = 0; i < labels.length; i++) {
            content.add(panels[i], String.valueOf(i));

            JButton nb = new JButton("  " + icons[i] + "   " + labels[i]) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(getBackground());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            nb.setHorizontalAlignment(SwingConstants.LEFT);
            nb.setFont(FONT_BODY_BOLD);
            nb.setFocusPainted(false);
            nb.setBorderPainted(false);
            nb.setContentAreaFilled(false);
            nb.setOpaque(false);
            nb.setCursor(new Cursor(Cursor.HAND_CURSOR));
            nb.setAlignmentX(Component.LEFT_ALIGNMENT);
            nb.setMaximumSize(new Dimension(2000, 44));
            nb.setPreferredSize(new Dimension(160, 44));

            final int idx = i;
            navButtons[i] = nb;
            nb.addActionListener(e -> {
                cl.show(content, String.valueOf(idx));
                setActiveNavButton(navButtons, idx);
            });

            sidebar.add(nb);
            sidebar.add(Box.createRigidArea(new Dimension(0, SPACE_SM)));
        }
        setActiveNavButton(navButtons, 0);

        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        return root;
    }

    private static void setActiveNavButton(JButton[] buttons, int activeIdx) {
        for (int i = 0; i < buttons.length; i++) {
            boolean active = (i == activeIdx);
            buttons[i].setBackground(active ? PRIMARY : NAVY);
            buttons[i].setForeground(active ? WHITE : new Color(0xB8, 0xC2, 0xCA));
            buttons[i].repaint();
        }
    }

    private static class RoundedLineBorder extends AbstractBorder {
        private final Color color;
        private final int thickness;
        private final int radius;

        RoundedLineBorder(Color color, int thickness, int radius) {
            this.color = color;
            this.thickness = thickness;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x + thickness / 2, y + thickness / 2,
                    width - thickness - 1, height - thickness - 1, radius, radius);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            int i = thickness + 3;
            return new Insets(i, i, i, i);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            int i = thickness + 3;
            insets.set(i, i, i, i);
            return insets;
        }
    }
}
