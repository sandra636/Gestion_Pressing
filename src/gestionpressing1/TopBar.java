package gestionpressing1;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;

/** Barre du haut réutilisable */
public class TopBar extends JPanel {

    private JLabel timeLbl;
    private Timer  clock;

    public TopBar(String pageTitle, boolean isAdmin, Runnable onNotifClick) {
        setPreferredSize(new Dimension(0, 60));
        setOpaque(false);
        setBorder(new EmptyBorder(0, 22, 0, 18));
        setLayout(new BorderLayout());

        // Titre page
        JLabel title = new JLabel(pageTitle);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.WEST);

        // Droite
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        right.setOpaque(false);

        // Horloge live
        timeLbl = new JLabel(getTimeStr());
        timeLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        timeLbl.setForeground(new Color(255,255,255,180));

        clock = new Timer(true);
        clock.scheduleAtFixedRate(new TimerTask(){
            public void run() {
                SwingUtilities.invokeLater(()->timeLbl.setText(getTimeStr()));
            }
        }, 1000, 1000);

        // Bouton notif
        JButton btnNotif = UI.btn("🔔", Theme.HEADER_BG, Color.WHITE);
        btnNotif.setFont(new Font("Segoe UI Emoji",Font.PLAIN,19));
        btnNotif.setPreferredSize(new Dimension(44,44));
        btnNotif.addActionListener(e -> { if (onNotifClick!=null) onNotifClick.run(); });
        JPanel badgeW = UI.badgeWrapper(btnNotif);

        // Utilisateur
        String userIcon = isAdmin ? "⚙️" : "👷";
        JLabel userLbl = new JLabel(userIcon + "  " + Session.nomComplet);
        userLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLbl.setForeground(Color.WHITE);

        right.add(timeLbl);
        right.add(badgeW);
        right.add(userLbl);
        add(right, BorderLayout.EAST);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D)g.create();
        g2.setColor(Theme.HEADER_BG);
        g2.fillRect(0,0,getWidth(),getHeight());
        // Ligne en bas
        g2.setColor(new Color(255,255,255,15));
        g2.drawLine(0,getHeight()-1,getWidth(),getHeight()-1);
        g2.dispose();
    }

    private String getTimeStr() {
        return new java.text.SimpleDateFormat("EEEE dd MMMM  •  HH:mm:ss",
            java.util.Locale.FRENCH).format(new java.util.Date());
    }

    public void stopClock() { if (clock!=null) clock.cancel(); }
}
