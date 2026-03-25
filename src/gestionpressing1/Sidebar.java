package gestionpressing1;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

/** Sidebar de navigation réutilisable */
public class Sidebar extends JPanel {

    public static class NavItem {
        public final String emoji, label, card;
        public NavItem(String emoji, String label, String card) {
            this.emoji=emoji; this.label=label; this.card=card;
        }
    }

    private JButton activeBtn = null;
    private final Map<String, JButton> buttons = new LinkedHashMap<>();
    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private final boolean isAdmin;

    public Sidebar(CardLayout cl, JPanel content, NavItem[] items, boolean admin,
                   Runnable onLogout, Runnable onTheme) {
        this.cardLayout = cl; this.contentPanel = content; this.isAdmin = admin;
        setPreferredSize(new Dimension(240, 0));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);

        // Logo
        add(buildLogo());
        add(buildDivider());
        add(Box.createVerticalStrut(8));

        // Boutons de navigation
        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(new EmptyBorder(0,6,0,6));
        for (NavItem item : items) {
            JButton b = makeNavBtn(item.emoji, item.label, item.card);
            buttons.put(item.card, b);
            nav.add(b); nav.add(Box.createVerticalStrut(2));
        }
        add(nav);

        // Premier actif par défaut
        if (!buttons.isEmpty()) setActive(buttons.values().iterator().next());

        add(Box.createVerticalGlue());
        add(buildDivider());
        add(Box.createVerticalStrut(6));

        // Bas de sidebar
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBorder(new EmptyBorder(0,6,10,6));

        JButton btnTheme = makeNavBtn("🎨","Thème",null);
        JButton btnLogout= makeNavBtn("🚪","Déconnexion",null);
        btnLogout.putClientProperty("danger", Boolean.TRUE);

        btnTheme.addActionListener(e -> onTheme.run());
        btnLogout.addActionListener(e -> onLogout.run());

        bottom.add(btnTheme); bottom.add(Box.createVerticalStrut(2));
        bottom.add(btnLogout);
        add(bottom);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0,0,Theme.SIDEBAR_BG, 0,getHeight(),
            Theme.SIDEBAR_BG.darker()));
        g2.fillRect(0,0,getWidth(),getHeight());
        // Bordure droite subtile
        g2.setColor(new Color(255,255,255,12));
        g2.drawLine(getWidth()-1,0,getWidth()-1,getHeight());
        g2.dispose();
    }

    private JPanel buildLogo() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20,12,18,12));
        p.setMaximumSize(new Dimension(240,110));

        JLabel ico = new JLabel("👔");
        ico.setFont(new Font("Segoe UI Emoji",Font.PLAIN,30));
        ico.setAlignmentX(CENTER_ALIGNMENT);

        JLabel name = new JLabel("PressManager Pro");
        name.setFont(new Font("Segoe UI",Font.BOLD,14));
        name.setForeground(Color.WHITE);
        name.setAlignmentX(CENTER_ALIGNMENT);

        String roleText = isAdmin ? "⚙  ADMINISTRATEUR" : "👷  EMPLOYÉ";
        Color roleColor = isAdmin ? Theme.ADMIN_ACC : Theme.ACCENT;
        JLabel role = new JLabel(roleText);
        role.setFont(new Font("Segoe UI",Font.BOLD,11));
        role.setForeground(roleColor);
        role.setAlignmentX(CENTER_ALIGNMENT);

        JLabel user = new JLabel(Session.nomComplet);
        user.setFont(new Font("Segoe UI",Font.PLAIN,11));
        user.setForeground(new Color(255,255,255,140));
        user.setAlignmentX(CENTER_ALIGNMENT);

        p.add(ico); p.add(Box.createVerticalStrut(4));
        p.add(name); p.add(Box.createVerticalStrut(3));
        p.add(role); p.add(Box.createVerticalStrut(2));
        p.add(user);
        return p;
    }

    private JSeparator buildDivider() {
        JSeparator s = new JSeparator();
        s.setForeground(new Color(255,255,255,18));
        s.setMaximumSize(new Dimension(240,1));
        return s;
    }

    private JButton makeNavBtn(String emoji, String label, String card) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active  = Boolean.TRUE.equals(getClientProperty("active"));
                boolean danger  = Boolean.TRUE.equals(getClientProperty("danger"));
                boolean hover   = getModel().isRollover();

                if (active) {
                    g2.setColor(new Color(255,255,255,22));
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                    // Indicateur gauche
                    g2.setColor(isAdmin ? Theme.ADMIN_ACC : Theme.ACCENT);
                    g2.fillRoundRect(0,6,4,getHeight()-12,4,4);
                } else if (hover) {
                    Color hc = danger
                        ? new Color(Theme.DANGER.getRed(),Theme.DANGER.getGreen(),Theme.DANGER.getBlue(),40)
                        : new Color(255,255,255,14);
                    g2.setColor(hc);
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                }

                // Emoji
                g2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,16));
                Color tc = danger ? new Color(Theme.DANGER.getRed(),Theme.DANGER.getGreen(),
                                              Theme.DANGER.getBlue(),200)
                                  : (active ? Color.WHITE : Theme.SIDEBAR_TEXT);
                g2.setColor(tc);
                g2.drawString(emoji, 14, getHeight()/2+7);

                // Label
                g2.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
                g2.drawString(label, 42, getHeight()/2+5);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(228,48)); btn.setMaximumSize(new Dimension(228,48));
        btn.setAlignmentX(CENTER_ALIGNMENT);

        if (card != null) {
            btn.addActionListener(e -> {
                cardLayout.show(contentPanel, card);
                setActive(btn);
                if ("rappels".equals(card)) {
                    NotificationManager.marquerToutesLues();
                }
            });
        }
        return btn;
    }

    public void setActive(JButton btn) {
        if (activeBtn!=null) { activeBtn.putClientProperty("active",null); activeBtn.repaint(); }
        activeBtn=btn; btn.putClientProperty("active",Boolean.TRUE); btn.repaint();
    }

    public void navigateTo(String card) {
        JButton b = buttons.get(card);
        if (b!=null) { b.doClick(); }
    }
}
