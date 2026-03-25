/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gestionpressing1;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
/**
 *
 * @author HP
 */
public class LoginForm extends JFrame {
    private JTextField     txtLogin;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbRole;
    private JButton        btnLogin;

    public LoginForm() {
        ThemeManager.loadSavedTheme();
        initUI();
    }

    private void initUI() {
        setTitle("PressManager Pro");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 640);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);

        // Root panel with gradient background
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient diagonal
                GradientPaint gp = new GradientPaint(
                    0, 0, Theme.SIDEBAR_BG,
                    getWidth(), getHeight(), Theme.PRIMARY_DARK.darker());
                g2.setPaint(gp);
                g2.fillRect(0,0,getWidth(),getHeight());
                // Cercles décoratifs
                g2.setColor(new Color(255,255,255,8));
                g2.fillOval(-60, -60, 250, 250);
                g2.fillOval(getWidth()-120, getHeight()-150, 220, 220);
                g2.setColor(new Color(255,255,255,5));
                g2.fillOval(getWidth()-80, -40, 180, 180);
            }
        };
        setContentPane(root);

        // Barre de titre draggable
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        topBar.setOpaque(false);
        JButton btnX = makeCloseBtn();
        topBar.add(btnX);

        // Header
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBorder(new EmptyBorder(10, 30, 30, 30));

        JLabel logoLbl = new JLabel("👔");
        logoLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        logoLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel appLbl = new JLabel("PressManager Pro");
        appLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        appLbl.setForeground(Color.WHITE);
        appLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel tagLbl = new JLabel("Système de gestion intelligent");
        tagLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagLbl.setForeground(new Color(255,255,255,160));
        tagLbl.setAlignmentX(CENTER_ALIGNMENT);

        header.add(logoLbl);
        header.add(Box.createVerticalStrut(8));
        header.add(appLbl);
        header.add(Box.createVerticalStrut(4));
        header.add(tagLbl);

        // Carte formulaire
        JPanel cardWrapper = new JPanel(new BorderLayout());
        cardWrapper.setOpaque(false);
        cardWrapper.setBorder(new EmptyBorder(0, 26, 20, 26));

        JPanel card = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Ombre
                g2.setColor(new Color(0,0,0,35));
                g2.fillRoundRect(4, 6, getWidth()-4, getHeight()-4, 20, 20);
                // Fond
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth()-2, getHeight()-5, 20, 20);
                g2.dispose();
            }
        };
        card.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx=1.0;

        // Titre carte
        addToCard(card, g, 0, makeCardTitle("Connexion"), new Insets(24,28,0,28));
        addToCard(card, g, 1, makeDivider(), new Insets(8,28,16,28));

        // Rôle
        addToCard(card, g, 2, makeFieldLabel("👤  Vous êtes"), new Insets(0,28,4,28));
        cmbRole = new JComboBox<>(new String[]{"  👷  Employé", "  ⚙️  Administrateur"});
        styleCombo(cmbRole);
        addToCard(card, g, 3, cmbRole, new Insets(0,28,14,28));

        // Login
        addToCard(card, g, 4, makeFieldLabel("🔑  Identifiant"), new Insets(0,28,4,28));
        txtLogin = UI.field(400);
        addToCard(card, g, 5, txtLogin, new Insets(0,28,14,28));

        // Mot de passe
        addToCard(card, g, 6, makeFieldLabel("🔒  Mot de passe"), new Insets(0,28,4,28));
        txtPassword = UI.password(400);
        addToCard(card, g, 7, txtPassword, new Insets(0,28,6,28));

        // Lien oublié
        JLabel forgotLbl = new JLabel(
            "<html><a style='color:#14b8a6;text-decoration:none;cursor:pointer'>Mot de passe oublié ?</a></html>");
        forgotLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        forgotLbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        forgotLbl.setHorizontalAlignment(SwingConstants.RIGHT);
        forgotLbl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) { showForgot(); }
        });
        addToCard(card, g, 8, forgotLbl, new Insets(0,28,16,28));

        // Bouton connexion
        btnLogin = UI.btn("  🔐   Se connecter", Theme.ACCENT, Color.WHITE);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setPreferredSize(new Dimension(400, 48));
        addToCard(card, g, 9, btnLogin, new Insets(0,28,28,28));

        cardWrapper.add(card, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(0,0,12,0));
        JLabel fLbl = new JLabel("© 2025 PressManager Pro — v2.0");
        fLbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        fLbl.setForeground(new Color(255,255,255,100));
        footer.add(fLbl);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(topBar, BorderLayout.NORTH);
        north.add(header, BorderLayout.CENTER);

        root.add(north, BorderLayout.NORTH);
        root.add(cardWrapper, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        // Draggable
        Point[] offset = {new Point()};
        root.addMouseListener(new MouseAdapter(){
            @Override
            public void mousePressed(MouseEvent e){ offset[0]=e.getPoint(); }
        });
        root.addMouseMotionListener(new MouseMotionAdapter(){
            @Override
            public void mouseDragged(MouseEvent e){
                setLocation(e.getXOnScreen()-offset[0].x, e.getYOnScreen()-offset[0].y);
            }
        });
        addComponentListener(new ComponentAdapter(){
            @Override
            public void componentResized(ComponentEvent e){
                setShape(new RoundRectangle2D.Double(0,0,getWidth(),getHeight(),20,20));
            }
        });

        btnLogin.addActionListener(e -> doLogin());
        txtPassword.addActionListener(e -> doLogin());
    }

    private void addToCard(JPanel card, GridBagConstraints g, int row, Component c, Insets ins) {
        g.gridx=0; g.gridy=row; g.insets=ins; card.add(c,g);
    }

    private JLabel makeCardTitle(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 18));
        l.setForeground(Theme.PRIMARY);
        return l;
    }

    private JLabel makeFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UI.F_LABEL);
        l.setForeground(Theme.TEXT);
        return l;
    }

    private JSeparator makeDivider() {
        JSeparator s = new JSeparator();
        s.setForeground(Theme.BORDER); return s;
    }

    private void styleCombo(JComboBox<String> cb) {
        cb.setFont(UI.F_BODY);
        cb.setBackground(Theme.BG_INPUT);
        cb.setForeground(Theme.TEXT);
        cb.setPreferredSize(new Dimension(400,42));
        cb.setBorder(new UI.RoundBorder(Theme.BORDER,8,1));
    }

    private JButton makeCloseBtn() {
        JButton b = new JButton("✕");
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(new Color(200,200,200));
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter(){
            @Override
            public void mouseEntered(MouseEvent e){ b.setForeground(Color.WHITE); }
            @Override
            public void mouseExited(MouseEvent e) { b.setForeground(new Color(200,200,200)); }
        });
        b.addActionListener(e -> System.exit(0));
        return b;
    }

    private void doLogin() {
        String login = txtLogin.getText().trim();
        String pass  = new String(txtPassword.getPassword());
        boolean wantAdmin = cmbRole.getSelectedIndex()==1;

        if (login.isEmpty() || pass.isEmpty()) {
            showWarn("Veuillez saisir votre identifiant et mot de passe."); return;
        }
        btnLogin.setEnabled(false);
        btnLogin.setText("  ⏳   Connexion...");

        String[] result = DatabaseConnection.authentifier(login, pass);
        if (result==null) {
            btnLogin.setEnabled(true); btnLogin.setText("  🔐   Se connecter");
            showError("Identifiant ou mot de passe incorrect."); return;
        }
        boolean roleOk = (wantAdmin && "admin".equals(result[0]))
                      || (!wantAdmin && "employe".equals(result[0]));
        if (!roleOk) {
            btnLogin.setEnabled(true); btnLogin.setText("  🔐   Se connecter");
            showError("Le rôle sélectionné ne correspond pas à ce compte."); return;
        }

        Session.role = result[0]; Session.idEmploye = Integer.parseInt(result[1]);
        Session.nomComplet = result[2]; Session.login = login;

        dispose();
        if (Session.isAdmin()) {
            DashboardAdmin da = new DashboardAdmin();
            ThemeManager.register(da);
            da.setVisible(true);
        } else {
            DashboardEmploye de = new DashboardEmploye();
            ThemeManager.register(de);
            de.setVisible(true);
        }
    }

    private void showForgot() {
        JOptionPane.showMessageDialog(this,
            "Contactez votre administrateur pour réinitialiser\nvotre mot de passe.",
            "Mot de passe oublié", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarn(String m)  { JOptionPane.showMessageDialog(this,m,"Attention",JOptionPane.WARNING_MESSAGE); }
    private void showError(String m) { JOptionPane.showMessageDialog(this,m,"Erreur",JOptionPane.ERROR_MESSAGE); }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }

   
}


