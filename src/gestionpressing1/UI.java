package gestionpressing1;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

/** Système de design unifié — PressManager Pro */
public class UI {

    // ── Fontes ────────────────────────────────────────────────────
    public static final Font F_HUGE    = new Font("Segoe UI", Font.BOLD,  28);
    public static final Font F_TITLE   = new Font("Segoe UI", Font.BOLD,  20);
    public static final Font F_SECTION = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font F_LABEL   = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font F_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font F_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font F_TABLE   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font F_MONO    = new Font("Consolas",  Font.PLAIN, 12);
    public static final Font F_EMOJI   = new Font("Segoe UI Emoji", Font.PLAIN, 16);

    // ── Input ─────────────────────────────────────────────────────
    public static JTextField field(int w) {
        JTextField tf = new JTextField();
        tf.setFont(F_BODY); tf.setForeground(Theme.TEXT); tf.setBackground(Theme.BG_INPUT);
        tf.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(Theme.BORDER, 8, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        tf.setPreferredSize(new Dimension(w, 40));
        addFocusGlow(tf);
        return tf;
    }

    public static JPasswordField password(int w) {
        JPasswordField pf = new JPasswordField();
        pf.setFont(F_BODY); pf.setForeground(Theme.TEXT); pf.setBackground(Theme.BG_INPUT);
        pf.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(Theme.BORDER, 8, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        pf.setPreferredSize(new Dimension(w, 40));
        addFocusGlow(pf);
        return pf;
    }

    public static JComboBox<String> combo(String[] items, int w) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(F_BODY); cb.setBackground(Theme.BG_INPUT); cb.setForeground(Theme.TEXT);
        cb.setPreferredSize(new Dimension(w, 40));
        cb.setBorder(new RoundBorder(Theme.BORDER, 8, 1));
        return cb;
    }

    private static void addFocusGlow(JComponent c) {
        c.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                c.setBorder(BorderFactory.createCompoundBorder(
                    new RoundBorder(Theme.PRIMARY, 8, 2),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            }
            public void focusLost(FocusEvent e) {
                c.setBorder(BorderFactory.createCompoundBorder(
                    new RoundBorder(Theme.BORDER, 8, 1),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)));
            }
        });
    }

    // ── Boutons ───────────────────────────────────────────────────
    public static JButton btn(String text, Color bg, Color fg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getModel().isPressed()  ? bg.darker().darker()
                        : getModel().isRollover() ? bg.darker() : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(fg); b.setFont(F_LABEL);
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(false);
        return b;
    }

    public static JButton btnIcon(String emoji, Color bg, Color fg, int size) {
        JButton b = btn(emoji, bg, fg);
        b.setFont(new Font("Segoe UI Emoji", Font.PLAIN, size));
        b.setPreferredSize(new Dimension(size+20, size+20));
        return b;
    }

    public static void btnSize(JButton b, int w, int h) {
        b.setPreferredSize(new Dimension(w, h));
    }

    // ── Labels ────────────────────────────────────────────────────
    public static JLabel label(String t, Font f, Color c) {
        JLabel l = new JLabel(t); l.setFont(f); l.setForeground(c); return l;
    }

    // ── Cartes ───────────────────────────────────────────────────
    /** Carte avec titre et layout BorderLayout */
    public static JPanel card(String title) {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Ombre douce
                g2.setColor(new Color(0,0,0,12));
                g2.fillRoundRect(2, 3, getWidth()-2, getHeight()-2, 14, 14);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth()-2, getHeight()-3, 14, 14);
                g2.setColor(Theme.BORDER_LIGHT);
                g2.drawRoundRect(0, 0, getWidth()-3, getHeight()-4, 14, 14);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        if (title != null && !title.isEmpty()) {
            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(13,16,13,16)));
            JLabel lbl = label(title, F_SECTION, Theme.PRIMARY);
            header.add(lbl, BorderLayout.WEST);
            p.add(header, BorderLayout.NORTH);
        }
        return p;
    }

    /** Carte formulaire avec GridBagLayout */
    public static JPanel formCard(String title) {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0,0,0,10));
                g2.fillRoundRect(2,3,getWidth()-2,getHeight()-2,14,14);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0,0,getWidth()-2,getHeight()-3,14,14);
                g2.setColor(Theme.BORDER_LIGHT);
                g2.drawRoundRect(0,0,getWidth()-3,getHeight()-4,14,14);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16,20,14,20));
        if (title != null) {
            GridBagConstraints g = gbc(0,0); g.gridwidth=12; g.insets=new Insets(0,0,14,0);
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0));
            row.setOpaque(false);
            JPanel bar = new JPanel(); bar.setPreferredSize(new Dimension(4,20));
            bar.setBackground(Theme.ACCENT); bar.setOpaque(true);
            row.add(bar); row.add(Box.createHorizontalStrut(10));
            row.add(label(title, F_SECTION, Theme.PRIMARY));
            p.add(row, g);
        }
        return p;
    }

    // ── Table ─────────────────────────────────────────────────────
    public static void styleTable(JTable t) {
        t.setFont(F_TABLE); t.setRowHeight(38);
        t.setGridColor(Theme.BORDER_LIGHT);
        t.setBackground(Theme.BG_CARD); t.setForeground(Theme.TEXT);
        t.setShowGrid(false); t.setShowHorizontalLines(true);
        t.setIntercellSpacing(new Dimension(0,0));
        t.setSelectionBackground(new Color(Theme.PRIMARY.getRed(),
            Theme.PRIMARY.getGreen(), Theme.PRIMARY.getBlue(), 50));
        t.setSelectionForeground(Theme.TEXT);
        t.setFocusable(false);

        JTableHeader h = t.getTableHeader();
        h.setFont(F_LABEL); h.setBackground(Theme.PRIMARY);
        h.setForeground(Color.WHITE); h.setPreferredSize(new Dimension(0,44));
        h.setReorderingAllowed(false); h.setOpaque(true);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable tbl, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl,v,sel,foc,r,c);
                l.setBackground(Theme.PRIMARY); l.setForeground(Color.WHITE);
                l.setFont(F_LABEL); l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,0,0,1,new Color(255,255,255,20)),
                    BorderFactory.createEmptyBorder(0,12,0,8)));
                l.setOpaque(true); return l;
            }
        });
    }

    public static TableCellRenderer etatRenderer(int etatCol) {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                Color bg = sel ? new Color(Theme.PRIMARY.getRed(),Theme.PRIMARY.getGreen(),
                                           Theme.PRIMARY.getBlue(),50)
                               : (row%2==0 ? Theme.ROW_ODD : Theme.ROW_EVEN);
                setBackground(bg); setForeground(Theme.TEXT);
                setFont(F_TABLE);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER_LIGHT),
                    BorderFactory.createEmptyBorder(0,12,0,8)));
                if (col == etatCol && v != null) {
                    String etat = v.toString();
                    Color ec = Theme.etatColor(etat);
                    setForeground(ec); setFont(F_LABEL);
                    setText("  " + Theme.etatIcon(etat) + "  " + etat);
                }
                return this;
            }
        };
    }

    // ── Scroll ────────────────────────────────────────────────────
    public static JScrollPane scroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.BG_CARD);
        sp.setBackground(Theme.BG_CARD);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    // ── GridBagConstraints helpers ────────────────────────────────
    public static GridBagConstraints gbc(int x, int y) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx=x; g.gridy=y; g.anchor=GridBagConstraints.WEST;
        g.insets=new Insets(5,8,5,8); return g;
    }
    public static GridBagConstraints gbcFill(int x, int y, int w) {
        GridBagConstraints g = gbc(x,y); g.gridwidth=w;
        g.fill=GridBagConstraints.HORIZONTAL; g.weightx=1.0; return g;
    }

    // ── Stat card (dashboard) ─────────────────────────────────────
    public static JLabel statCard(JPanel parent, String emoji, String title, String sub, Color accent) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0,0,0,8));
                g2.fillRoundRect(2,3,getWidth()-2,getHeight()-2,14,14);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0,0,getWidth()-2,getHeight()-3,14,14);
                // Accent bar top
                g2.setColor(accent);
                g2.fillRoundRect(0,0,getWidth()-2,5,4,4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(16,14,14,14));

        JLabel ico = new JLabel(emoji);
        ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));

        JLabel val = new JLabel("—");
        val.setFont(new Font("Segoe UI", Font.BOLD, 26));
        val.setForeground(accent);

        JLabel nam = label(title, F_LABEL, Theme.TEXT);
        JLabel sub2 = label(sub, F_SMALL, Theme.TEXT2);

        card.add(ico);
        card.add(Box.createVerticalStrut(6));
        card.add(val);
        card.add(nam);
        card.add(sub2);
        parent.add(card);
        return val;
    }

    // ── Séparateur ────────────────────────────────────────────────
    public static JSeparator sep() {
        JSeparator s = new JSeparator();
        s.setForeground(Theme.BORDER); s.setBackground(Theme.BORDER); return s;
    }

    // ── Badge notification ────────────────────────────────────────
    public static JPanel badgeWrapper(JButton btn) {
        JPanel w = new JPanel(null);
        w.setOpaque(false);
        w.setPreferredSize(new Dimension(50,50));
        btn.setBounds(0,4,44,44);
        w.add(btn);
        JLabel badge = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                int n = NotificationManager.getNonLues();
                if (n<=0) return;
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.NOTIF_RED);
                g2.fillOval(0,0,getWidth(),getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI",Font.BOLD,9));
                String txt = n>99?"99+":String.valueOf(n);
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(txt,(getWidth()-fm.stringWidth(txt))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
        };
        badge.setBounds(28,0,20,20);
        w.add(badge);
        NotificationManager.addListener(()-> badge.repaint());
        return w;
    }

    // ── RoundBorder (inner class) ─────────────────────────────────
    public static class RoundBorder extends AbstractBorder {
        private final Color color;
        private final int   radius, thickness;
        public RoundBorder(Color color, int radius, int thickness) {
            this.color=color; this.radius=radius; this.thickness=thickness;
        }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x,y,w-1,h-1,radius,radius);
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(thickness,thickness,thickness,thickness); }
    }
}
