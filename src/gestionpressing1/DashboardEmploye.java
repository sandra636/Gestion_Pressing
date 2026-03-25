package gestionpressing1;

import static gestionpressing1.Session.TARIFS;
import gestionpressing1.RecuPDF;
import gestionpressing1.WhatsAppService;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Timer;
import java.util.TimerTask;

// ↓ AJOUTE CES 2 LIGNES ICI


public class DashboardEmploye extends JFrame {
 // Tables
    private DefaultTableModel modelClients, modelHabits, modelListe, modelRappels, modelFactures;
    private JTable tableClients, tableHabits, tableListe, tableRappels, tableFactures;

    // Formulaire client
    private JTextField txtNomClient, txtTelClient, txtSearchClient;
    private int selClientId = -1;

    // Formulaire habit
    private JTextField txtLibelle, txtDateDepot, txtSearchHabit;
    private JLabel     lblPrixAffiche;   // prix affiché automatiquement (non modifiable)
    private JComboBox<String> cmbType, cmbEtat, cmbClientHabit;

    // ── Tarif fixe par type de vêtement — centralisé dans Session.TARIFS

    private double getPrixType() {
        Object sel = cmbType != null ? cmbType.getSelectedItem() : null;
        if (sel == null) return 0;
        return Session.TARIFS.getOrDefault(sel.toString(), 1000.0);
    }
    private int[] clientIdsCombo = {};
    private int selHabitId = -1;

    // Stats
    private JLabel lblDepots, lblSorties, lblRecettes, lblEnCours, lblPrets, lblClients;

    // Nav
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Sidebar sidebar;
    private TopBar topBar;

    private Timer autoCheckTimer;
    
    private DefaultTableModel modelFinance;
    private JTable tableFinance;
    private JLabel lblDepJour, lblDepMois, lblDepAnnee;

    public DashboardEmploye() {
        initUI();
        ThemeManager.register(this);
        addWindowListener(new WindowAdapter(){
            public void windowClosed(WindowEvent e) {
                ThemeManager.unregister(DashboardEmploye.this);
                if(autoCheckTimer!=null) autoCheckTimer.cancel();
                if(topBar!=null) topBar.stopClock();
            }
        });
        chargerTout();
        startAutoCheck();
    }

    private void initUI() {
        setTitle("PressManager Pro — " + Session.nomComplet);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 800);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1100, 680));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        setContentPane(root);

        // Contenu principal
        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BG);
        contentPanel.add(buildDashboard(), "dashboard");
        contentPanel.add(buildClients(),   "clients");
        contentPanel.add(buildHabits(),    "habits");
        contentPanel.add(buildListe(),     "liste");
        contentPanel.add(buildFactures(),  "factures");
        contentPanel.add(buildRappels(),   "rappels");
        contentPanel.add(buildFinance(), "finances");

        // Sidebar
        Sidebar.NavItem[] items = {
            new Sidebar.NavItem("🏠","Tableau de bord","dashboard"),
            new Sidebar.NavItem("👥","Clients",        "clients"),
            new Sidebar.NavItem("👔","Enreg. Habit",   "habits"),
            new Sidebar.NavItem("📋","Liste Habits",   "liste"),
            new Sidebar.NavItem("🧾","Factures",       "factures"),
            new Sidebar.NavItem("🔔","Rappels",        "rappels"),
            new Sidebar.NavItem("💳","Finances", "finances"),
        };
        sidebar = new Sidebar(cardLayout, contentPanel, items, false,
            this::doLogout,
            this::showThemeDialog);

        // TopBar
        topBar = new TopBar("Espace Employé", false, () -> {
            sidebar.navigateTo("rappels");
            NotificationManager.marquerToutesLues();
        });

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG);
        main.add(topBar, BorderLayout.NORTH);
        main.add(contentPanel, BorderLayout.CENTER);

        root.add(sidebar, BorderLayout.WEST);
        root.add(main, BorderLayout.CENTER);
    }

    // ─── DASHBOARD ───────────────────────────────────────────────
    private JPanel buildDashboard() {
        JPanel p = new JPanel(new BorderLayout(12,12));
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(20,20,20,20));

        // Stats cards
        JPanel cards = new JPanel(new GridLayout(1,6,10,0));
        cards.setOpaque(false);
        lblDepots   = UI.statCard(cards,"📥","Dépôts",   "aujourd'hui", new Color(59,130,246));
        lblSorties  = UI.statCard(cards,"📤","Sorties",  "aujourd'hui", Theme.ACCENT);
        lblRecettes = UI.statCard(cards,"💰","Recettes", "FCFA auj.",   new Color(139,92,246));
        lblEnCours  = UI.statCard(cards,"⏳","En cours", "habits",      Theme.WARNING);
        lblPrets    = UI.statCard(cards,"✅","Prêts",    "à retirer",   Theme.SUCCESS);
        lblClients  = UI.statCard(cards,"👥","Clients",  "enregistrés", new Color(14,165,233));

        // Activité récente
        JPanel recent = UI.card("📋  Activité récente — 10 derniers habits");
        String[] cols = {"ID","Client","Type","Libellé","Dépôt","Prix (FCFA)","État","Sortie"};
        DefaultTableModel m = new DefaultTableModel(cols,0){ public boolean isCellEditable(int r,int c){return false;} };
        JTable t = new JTable(m); UI.styleTable(t);
        t.setDefaultRenderer(Object.class, UI.etatRenderer(6));
        try {
            ResultSet rs = DatabaseConnection.getAllHabits(); int i=0;
            while(rs.next()&&i<10){
                m.addRow(new Object[]{rs.getInt("IdHabits"),rs.getString("NomClient"),
                    rs.getString("Type"),rs.getString("Libelle"),rs.getString("DateDepot"),
                    String.format("%,.0f",rs.getDouble("Prix")),rs.getString("Etat"),
                    rs.getString("DateSortie")!=null?rs.getString("DateSortie"):"—"});
                i++;
            }
        } catch(SQLException ignored){}
        recent.add(UI.scroll(t), BorderLayout.CENTER);
        recent.setBorder(new EmptyBorder(0,0,0,0));

        // Bouton rafraîchir
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,8));
        footer.setOpaque(false);
        JButton bRef = UI.btn("🔄 Rafraîchir", Theme.PRIMARY, Color.WHITE);
        UI.btnSize(bRef, 140, 36);
        bRef.addActionListener(e -> chargerTout());
        footer.add(bRef);
        recent.add(footer, BorderLayout.SOUTH);

        p.add(cards, BorderLayout.NORTH);
        p.add(recent, BorderLayout.CENTER);
        return p;
    }

    // ─── CLIENTS ─────────────────────────────────────────────────
    private JPanel buildClients() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

        JPanel form = UI.formCard("➕  Gestion des clients");
        form.add(UI.label("Nom complet *", UI.F_LABEL, Theme.TEXT), UI.gbc(0,1));
        txtNomClient = UI.field(220); form.add(txtNomClient, UI.gbc(1,1));
        form.add(UI.label("Téléphone *", UI.F_LABEL, Theme.TEXT), UI.gbc(2,1));
        txtTelClient = UI.field(180); form.add(txtTelClient, UI.gbc(3,1));

        GridBagConstraints gb = UI.gbc(0,2); gb.gridwidth=4;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,8,6));
        btnRow.setOpaque(false);
        JButton bAj  = UI.btn("💾  Enregistrer", Theme.ACCENT,   Color.WHITE);
        JButton bMod = UI.btn("✏️  Modifier",    Theme.PRIMARY,  Color.WHITE);
        JButton bSup = UI.btn("🗑️  Supprimer",  Theme.DANGER,   Color.WHITE);
        JButton bClr = UI.btn("↺  Effacer",      new Color(160,160,160), Theme.TEXT);
        sz(bAj,155); sz(bMod,125); sz(bSup,125); sz(bClr,110);
        btnRow.add(bAj); btnRow.add(bMod); btnRow.add(bSup); btnRow.add(bClr);
        form.add(btnRow, gb);

        // Barre de recherche
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        searchBar.setOpaque(false);
        searchBar.add(UI.label("🔍 Recherche :", UI.F_LABEL, Theme.TEXT));
        txtSearchClient = UI.field(240);
        searchBar.add(txtSearchClient);
        JButton bSearch = UI.btn("Chercher", Theme.PRIMARY, Color.WHITE); sz(bSearch,100,36);
        JButton bAll    = UI.btn("Tout",     new Color(160,160,160), Theme.TEXT); sz(bAll,70,36);
        searchBar.add(bSearch); searchBar.add(bAll);

        // Table
        String[] cols = {"ID","Nom complet","Téléphone","Nb habits","Total (FCFA)"};
        modelClients = new DefaultTableModel(cols,0){ public boolean isCellEditable(int r,int c){return false;} };
        tableClients = new JTable(modelClients); UI.styleTable(tableClients);
        tableClients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableClients.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&tableClients.getSelectedRow()>=0){
                int row=tableClients.getSelectedRow();
                selClientId=(int)modelClients.getValueAt(row,0);
                txtNomClient.setText(modelClients.getValueAt(row,1).toString());
                txtTelClient.setText(modelClients.getValueAt(row,2).toString());
            }
        });
        // Double-clic → fiche
        tableClients.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                if(e.getClickCount()==2&&tableClients.getSelectedRow()>=0)
                    ouvrirFicheClient(selClientId,
                        modelClients.getValueAt(tableClients.getSelectedRow(),1).toString(),
                        modelClients.getValueAt(tableClients.getSelectedRow(),2).toString());
            }
        });

        JPanel card = UI.card("👥  Liste des clients  (double-clic pour la fiche)");
        card.add(searchBar, BorderLayout.NORTH);
        card.add(UI.scroll(tableClients), BorderLayout.CENTER);

        // Actions
        bAj.addActionListener(e->{
            if(txtNomClient.getText().trim().isEmpty()||txtTelClient.getText().trim().isEmpty()){
                warn("Remplissez tous les champs (*)."); return;
            }
            try{ DatabaseConnection.ajouterClient(txtNomClient.getText().trim(),txtTelClient.getText().trim());
                 info("✅ Client enregistré !"); clearClient(); chargerClients(); chargerCombo();
            } catch(SQLException ex){ err(ex.getMessage()); }
        });
        bMod.addActionListener(e->{
            if(selClientId<0){warn("Sélectionnez un client."); return;}
            try{ DatabaseConnection.modifierClient(selClientId,txtNomClient.getText().trim(),txtTelClient.getText().trim());
                 info("✅ Client modifié."); clearClient(); chargerClients(); chargerCombo();
            } catch(SQLException ex){ err(ex.getMessage()); }
        });
        bSup.addActionListener(e->{
            if(selClientId<0){warn("Sélectionnez un client."); return;}
            if(JOptionPane.showConfirmDialog(this,"Supprimer ce client et tous ses habits ?","Confirmation",
                JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION){
                try{ DatabaseConnection.supprimerClient(selClientId);
                     info("Client supprimé."); clearClient(); chargerClients(); chargerCombo();
                } catch(SQLException ex){ err(ex.getMessage()); }
            }
        });
        bClr.addActionListener(e->clearClient());
        bSearch.addActionListener(e->{
            String t=txtSearchClient.getText().trim();
            if(t.isEmpty()){ chargerClients(); return; }
            try{ modelClients.setRowCount(0);
                 ResultSet rs=DatabaseConnection.rechercherClients(t);
                 while(rs.next()) modelClients.addRow(new Object[]{
                     rs.getInt("IdClient"),rs.getString("NomClient"),
                     rs.getString("TelephoneClient"),rs.getInt("NbHabits"),
                     String.format("%,.0f",rs.getDouble("TotalPrix"))});
            } catch(SQLException ex){ err(ex.getMessage()); }
        });
        bAll.addActionListener(e->{ txtSearchClient.setText(""); chargerClients(); });

        JPanel top = new JPanel(new BorderLayout(0,10));
        top.setOpaque(false);
        top.add(form, BorderLayout.NORTH);
        p.add(top, BorderLayout.NORTH);
        p.add(card, BorderLayout.CENTER);
        return p;
    }

    private void ouvrirFicheClient(int idClient, String nom, String tel) {
        JDialog dlg = new JDialog(this,"Fiche client — "+nom,true);
        dlg.setSize(940,580); dlg.setLocationRelativeTo(this);
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBackground(Theme.BG); root.setBorder(new EmptyBorder(16,16,16,16));

        JPanel hd = new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,Theme.SIDEBAR_BG,getWidth(),0,Theme.PRIMARY));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                g2.dispose();
            }
        };
        hd.setPreferredSize(new Dimension(0,72)); hd.setBorder(new EmptyBorder(12,20,12,20));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT,12,0)); left.setOpaque(false);
        JLabel ico = new JLabel("👤"); ico.setFont(new Font("Segoe UI Emoji",Font.PLAIN,32));
        JPanel txt = new JPanel(); txt.setOpaque(false); txt.setLayout(new BoxLayout(txt,BoxLayout.Y_AXIS));
        JLabel nm = new JLabel(nom); nm.setFont(new Font("Segoe UI",Font.BOLD,17)); nm.setForeground(Color.WHITE);
        JLabel tl = new JLabel("📞 "+tel+"  |  ID#"+idClient);
        tl.setFont(new Font("Segoe UI",Font.PLAIN,12)); tl.setForeground(new Color(200,230,255));
        txt.add(nm); txt.add(tl); left.add(ico); left.add(txt); hd.add(left,BorderLayout.WEST);

        String[] cols={"ID","Type","Libellé","Dépôt","Prix (FCFA)","État","Sortie","Facture"};
        DefaultTableModel m = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t = new JTable(m); UI.styleTable(t); t.setDefaultRenderer(Object.class, UI.etatRenderer(5));
        double total=0;
        try{
            ResultSet rs=DatabaseConnection.getHabitsParClient(idClient);
            while(rs.next()){
                double prix=rs.getDouble("Prix"); total+=prix;
                m.addRow(new Object[]{rs.getInt("IdHabits"),rs.getString("Type"),rs.getString("Libelle"),
                    rs.getString("DateDepot"),String.format("%,.0f",prix),rs.getString("Etat"),
                    rs.getString("DateSortie")!=null?rs.getString("DateSortie"):"—",
                    rs.getDouble("MontantTotal")>0?String.format("%,.0f",rs.getDouble("MontantTotal"))+" F":"—"});
            }
        } catch(SQLException ex){ err(ex.getMessage()); }

        JPanel card = UI.card("👔  Habits de "+nom);
        card.add(UI.scroll(t), BorderLayout.CENTER);

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT,12,8));
        foot.setBackground(Theme.BG);
        foot.setBorder(BorderFactory.createMatteBorder(1,0,0,0,Theme.BORDER));
        JLabel totLbl = new JLabel("📊 "+m.getRowCount()+" habit(s)   |   💰 Total : "+
            String.format("%,.0f",total)+" FCFA");
        totLbl.setFont(new Font("Segoe UI",Font.BOLD,13)); totLbl.setForeground(Theme.PRIMARY);
        JButton bClose = UI.btn("✕  Fermer",Theme.DANGER,Color.WHITE); sz(bClose,120,36);
        bClose.addActionListener(ev->dlg.dispose());
        foot.add(totLbl); foot.add(bClose);

        root.add(hd,BorderLayout.NORTH); root.add(card,BorderLayout.CENTER); root.add(foot,BorderLayout.SOUTH);
        dlg.setContentPane(root); dlg.setVisible(true);
    }

    // ─── HABITS ──────────────────────────────────────────────────
    private JPanel buildHabits() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

        JPanel form = UI.formCard("👔  Enregistrement d'un habit");

        form.add(UI.label("Client *",     UI.F_LABEL, Theme.TEXT), UI.gbc(0,1));
        cmbClientHabit = UI.combo(new String[]{"Chargement..."}, 200);
        form.add(cmbClientHabit, UI.gbc(1,1));

        form.add(UI.label("Type *",       UI.F_LABEL, Theme.TEXT), UI.gbc(2,1));
        cmbType = UI.combo(new String[]{"Chemise","Pantalon","Robe","Costume","Veste","Jupe","T-shirt","Manteau","Autre"},160);
        form.add(cmbType, UI.gbc(3,1));

        form.add(UI.label("Libellé",      UI.F_LABEL, Theme.TEXT), UI.gbc(4,1));
        txtLibelle = UI.field(180);
        form.add(txtLibelle, UI.gbcFill(5,1,1));

        form.add(UI.label("Date dépôt *", UI.F_LABEL, Theme.TEXT), UI.gbc(0,2));
        txtDateDepot = UI.field(130);
        txtDateDepot.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        form.add(txtDateDepot, UI.gbc(1,2));

        // ── Prix automatique (non modifiable) ───────────────────
        form.add(UI.label("💰 Prix (FCFA)", UI.F_LABEL, Theme.TEXT), UI.gbc(2,2));
        lblPrixAffiche = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(Theme.ACCENT.getRed(),Theme.ACCENT.getGreen(),Theme.ACCENT.getBlue(),22));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Theme.ACCENT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblPrixAffiche.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblPrixAffiche.setForeground(Theme.ACCENT);
        lblPrixAffiche.setHorizontalAlignment(SwingConstants.CENTER);
        lblPrixAffiche.setOpaque(false);
        lblPrixAffiche.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        lblPrixAffiche.setPreferredSize(new Dimension(160, 40));
        lblPrixAffiche.setToolTipText("Prix fixé automatiquement selon le type d'habit");

        // Mettre à jour le prix dès qu'on change le type
        cmbType.addActionListener(ev -> {
            String typeSelec = (String) cmbType.getSelectedItem();
            double prix = Session.TARIFS.getOrDefault(typeSelec, 1000.0);
            lblPrixAffiche.setText(String.format("%,.0f  FCFA", prix));
        });
        // Initialiser au type actuel
        lblPrixAffiche.setText(String.format("%,.0f  FCFA",
            Session.TARIFS.getOrDefault((String) cmbType.getSelectedItem(), 1000.0)));
        form.add(lblPrixAffiche, UI.gbc(3,2));

        form.add(UI.label("État", UI.F_LABEL, Theme.TEXT), UI.gbc(4,2));
        cmbEtat = UI.combo(new String[]{"En cours","Prêt","Sorti"},130);
        form.add(cmbEtat, UI.gbc(5,2));

        // Lien "Voir le tarif" sur la ligne suivante, sous le prix
        JLabel tarifLnk = new JLabel(
            "<html><a style='color:#14b8a6;font-size:11px'>📋 Voir le tarif complet</a></html>");
        tarifLnk.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tarifLnk.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){ afficherTarifs(); }
        });
        GridBagConstraints gTarif = UI.gbc(2,3); gTarif.gridwidth=2;
        gTarif.insets = new Insets(0,8,0,4);
        form.add(tarifLnk, gTarif);

        GridBagConstraints gb = UI.gbc(0,4); gb.gridwidth=6;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,8,6)); btnRow.setOpaque(false);
        JButton bSave = UI.btn("💾  Enregistrer",   Theme.ACCENT,   Color.WHITE);
        JButton bMod  = UI.btn("🔄  Changer état",  Theme.PRIMARY,  Color.WHITE);
        JButton bEdit = UI.btn("✏️  Modifier",      new Color(14,165,233), Color.WHITE);
        JButton bSup  = UI.btn("🗑️  Supprimer",    Theme.DANGER,   Color.WHITE);
        JButton bClr  = UI.btn("↺  Effacer",        new Color(160,160,160), Theme.TEXT);
        sz(bSave,170); sz(bMod,155); sz(bEdit,120); sz(bSup,120); sz(bClr,100);
        btnRow.add(bSave); btnRow.add(bMod); btnRow.add(bEdit); btnRow.add(bSup); btnRow.add(bClr);
        form.add(btnRow, gb);

        String[] cols = {"ID","Client","Type","Libellé","Dépôt","Prix","État","Sortie"};
        modelHabits = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        tableHabits = new JTable(modelHabits); UI.styleTable(tableHabits);
        tableHabits.setDefaultRenderer(Object.class, UI.etatRenderer(6));
        tableHabits.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableHabits.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&tableHabits.getSelectedRow()>=0)
                selHabitId=(int)modelHabits.getValueAt(tableHabits.getSelectedRow(),0);
        });

        JPanel card = UI.card("📋  Habits enregistrés");
        card.add(UI.scroll(tableHabits), BorderLayout.CENTER);

        bSave.addActionListener(e -> saveHabit());
        bMod.addActionListener(e  -> changerEtatHabit());
        bEdit.addActionListener(e -> modifierHabit());
        bSup.addActionListener(e  -> supprimerHabit());
        bClr.addActionListener(e  -> clearHabit());

        JPanel top = new JPanel(new BorderLayout(0,10)); top.setOpaque(false);
        top.add(form, BorderLayout.NORTH);
        p.add(top, BorderLayout.NORTH);
        p.add(card, BorderLayout.CENTER);
        return p;
    }

    private void saveHabit() {
        if(cmbClientHabit.getSelectedIndex()<0){
            warn("Sélectionnez un client."); return;
        }
        try{
            int idCli = clientIdsCombo[cmbClientHabit.getSelectedIndex()];
            double prix = getPrixType();
            String type = cmbType.getSelectedItem().toString();
            String libelle = txtLibelle.getText().trim();
            String dateDepot = txtDateDepot.getText().trim();
            String etat = cmbEtat.getSelectedItem().toString();
            String nomClient = cmbClientHabit.getSelectedItem().toString();

            DatabaseConnection.ajouterHabit(type, libelle, dateDepot, etat, prix, idCli);

            // Récupérer l'ID + téléphone (dans le même try/catch SQLException)
            int idHabit = DatabaseConnection.getDernierIdHabit();
            String telephone = obtenirTelephoneClient(nomClient);

            NotificationManager.add("✅  Habit enregistré",
                type+" pour "+nomClient+" — "+String.format("%,.0f",prix)+" FCFA","succes");
            info("✅ Habit enregistré !\nType : "+type+"  |  Prix : "+String.format("%,.0f",prix)+" FCFA");

            clearHabit(); chargerHabits(); chargerListe(); chargerStats();
        } catch(SQLException ex){ err(ex.getMessage()); }
    }

    private void changerEtatHabit() {
        if(selHabitId<0){warn("Sélectionnez un habit."); return;}
        String[] etats={"En cours","Prêt","Sorti","À sortir"};
        String ch=(String)JOptionPane.showInputDialog(this,"Nouvel état :","Changer l'état",
            JOptionPane.QUESTION_MESSAGE,null,etats,etats[0]);
        if(ch!=null){
            try{
                DatabaseConnection.modifierEtatHabit(selHabitId,ch);
                NotificationManager.add("📦 Habit : "+ch,"Habit #"+selHabitId+" → "+ch,"info");

                // ── WhatsApp si état = "Prêt" ─────────────────
                if("Prêt".equals(ch)){
                    int row = tableHabits.getSelectedRow();
                    String nomClient = modelHabits.getValueAt(row,1).toString();
                    String typeHabit = modelHabits.getValueAt(row,2).toString();
                    String libelle   = modelHabits.getValueAt(row,3).toString();
                    String telephone = obtenirTelephoneClient(nomClient);
                    String msgWA     = WhatsAppService.messageHabitPret(nomClient, typeHabit, libelle);

                    new Thread(() -> {
                        boolean ok = WhatsAppService.envoyer(telephone, msgWA);
                        SwingUtilities.invokeLater(() -> {
                            if(ok) NotificationManager.add("📱 WhatsApp envoyé",
                                nomClient+" — "+telephone,"succes");
                            info("✅ État mis à jour : Prêt\n"
                               + (ok ? "📱 WhatsApp envoyé à "+nomClient
                                     : "⚠️  WhatsApp non envoyé (à configurer dans WhatsAppService.java)"));
                        });
                    }).start();

                // ── Reçu PDF si état = "Sorti" ─────────────────
                } else if("Sorti".equals(ch)){
                    int row = tableHabits.getSelectedRow();
                    String nomClient = modelHabits.getValueAt(row,1).toString();
                    String typeHabit = modelHabits.getValueAt(row,2).toString();
                    String libelle   = modelHabits.getValueAt(row,3).toString();
                    String dateDepot = modelHabits.getValueAt(row,4).toString();
                    double prix = Double.parseDouble(
                        modelHabits.getValueAt(row,5).toString()
                            .replaceAll("[^0-9.]", ""));
                    String telephone = obtenirTelephoneClient(nomClient);

                    int choix = JOptionPane.showConfirmDialog(this,
                        "✅ Habit marqué Sorti !\n\nVoulez-vous imprimer le reçu de retrait ?",
                        "Imprimer le reçu", JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE);

                    if(choix == JOptionPane.YES_OPTION){
                        String fichier = RecuPDF.genererRecu(selHabitId, nomClient, telephone,
                            typeHabit, libelle, dateDepot, ch, prix, Session.nomComplet);
                        if(fichier != null) RecuPDF.ouvrirRecu(fichier);
                        else warn("Erreur lors de la génération du reçu.");
                    } else {
                        info("✅ État mis à jour : Sorti");
                    }
                } else {
                    info("✅ État mis à jour : "+ch);
                }

                chargerHabits(); chargerListe(); chargerStats();
            } catch(SQLException ex){ err(ex.getMessage()); }
        }
    }

    /** Récupère le téléphone d'un client par son nom depuis le modèle clients */
    private String obtenirTelephoneClient(String nomClient) {
        // Chercher dans la table clients déjà chargée
        for(int i = 0; i < modelClients.getRowCount(); i++){
            if(nomClient.equals(modelClients.getValueAt(i,1).toString()))
                return modelClients.getValueAt(i,2).toString();
        }
        // Sinon requête directe
        try{
            ResultSet rs = DatabaseConnection.rechercherClients(nomClient);
            if(rs.next()) return rs.getString("TelephoneClient");
        } catch(SQLException ignored){}
        return "";
    }

    private void modifierHabit() {
        if(selHabitId<0){warn("Sélectionnez un habit."); return;}
        int row = tableHabits.getSelectedRow();
        String[] etats={"En cours","Prêt","Sorti","À sortir"};

        // Formulaire simplifié : type + libellé + état (prix auto)
        JPanel dlgP = new JPanel(new GridBagLayout());
        dlgP.setBorder(new EmptyBorder(10,10,10,10));
        JComboBox<String> tType = UI.combo(
            new String[]{"Chemise","Pantalon","Robe","Costume","Veste","Jupe","T-shirt","Manteau","Autre"}, 200);
        tType.setSelectedItem(modelHabits.getValueAt(row,2).toString());
        JTextField tLib = UI.field(200);
        tLib.setText(modelHabits.getValueAt(row,3).toString());
        JComboBox<String> tEtat = UI.combo(etats, 200);
        tEtat.setSelectedItem(modelHabits.getValueAt(row,6).toString());

        // Prix automatique selon type sélectionné dans le dialog
        JLabel lPrix = new JLabel();
        lPrix.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lPrix.setForeground(Theme.ACCENT);
        Runnable updatePrix = () -> {
            double p = Session.TARIFS.getOrDefault(tType.getSelectedItem().toString(), 1000.0);
            lPrix.setText(String.format("%,.0f  FCFA", p));
        };
        tType.addActionListener(e2 -> updatePrix.run());
        updatePrix.run();

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(5,6,5,6); g.weightx=1;
        g.gridx=0; g.gridy=0; dlgP.add(UI.label("Type :", UI.F_LABEL, Theme.TEXT), g);
        g.gridx=1; dlgP.add(tType, g);
        g.gridx=0; g.gridy=1; dlgP.add(UI.label("Libellé :", UI.F_LABEL, Theme.TEXT), g);
        g.gridx=1; dlgP.add(tLib, g);
        g.gridx=0; g.gridy=2; dlgP.add(UI.label("Prix auto :", UI.F_LABEL, Theme.TEXT), g);
        g.gridx=1; dlgP.add(lPrix, g);
        g.gridx=0; g.gridy=3; dlgP.add(UI.label("État :", UI.F_LABEL, Theme.TEXT), g);
        g.gridx=1; dlgP.add(tEtat, g);

        int res = JOptionPane.showConfirmDialog(this, dlgP,
            "✏️  Modifier l'habit #"+selHabitId, JOptionPane.OK_CANCEL_OPTION);
        if(res==JOptionPane.OK_OPTION){
            try{
                String newType = tType.getSelectedItem().toString();
                double prix = Session.TARIFS.getOrDefault(newType, 1000.0);
                DatabaseConnection.modifierHabit(selHabitId, newType,
                    tLib.getText().trim(), tEtat.getSelectedItem().toString(), prix);
                info("✅ Habit modifié."); chargerHabits(); chargerListe(); chargerStats();
            } catch(Exception ex){ err("Erreur: "+ex.getMessage()); }
        }
    }

    private void supprimerHabit() {
        if(selHabitId<0){warn("Sélectionnez un habit."); return;}
        if(JOptionPane.showConfirmDialog(this,"Supprimer définitivement cet habit ?","Confirmation",
            JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION){
            try{
                DatabaseConnection.supprimerHabit(selHabitId);
                info("Habit supprimé."); clearHabit(); chargerHabits(); chargerListe(); chargerStats();
            } catch(SQLException ex){ err(ex.getMessage()); }
        }
    }

    // ─── LISTE HABITS ─────────────────────────────────────────────
    private JPanel buildListe() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        toolbar.setBackground(Theme.BG_CARD);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            new UI.RoundBorder(Theme.BORDER,8,1), BorderFactory.createEmptyBorder(2,8,2,8)));
        toolbar.add(UI.label("Filtrer :", UI.F_LABEL, Theme.TEXT));
        JComboBox<String> cmbF = UI.combo(
            new String[]{"Tous","En cours","Prêt","Sorti","À sortir"},150);
        toolbar.add(cmbF);
        toolbar.add(Box.createHorizontalStrut(12));
        toolbar.add(UI.label("🔍 Chercher :", UI.F_LABEL, Theme.TEXT));
        txtSearchHabit = UI.field(200); toolbar.add(txtSearchHabit);
        JButton bF = UI.btn("Filtrer", Theme.PRIMARY,Color.WHITE); sz(bF,90,34);
        JButton bR = UI.btn("Tout",    new Color(160,160,160),Theme.TEXT); sz(bR,70,34);
        toolbar.add(bF); toolbar.add(bR);

        String[] cols = {"ID","Client","Type","Libellé","Dépôt","Prix","État","Sortie"};
        modelListe = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        tableListe = new JTable(modelListe); UI.styleTable(tableListe);
        tableListe.setDefaultRenderer(Object.class, UI.etatRenderer(6));

        JPanel card = UI.card("📋  Tous les habits");
        card.add(toolbar, BorderLayout.NORTH);
        card.add(UI.scroll(tableListe), BorderLayout.CENTER);

        bF.addActionListener(e->{
            String s = cmbF.getSelectedItem().toString();
            String t2 = txtSearchHabit.getText().trim();
            try{
                modelListe.setRowCount(0);
                ResultSet rs;
                if(!t2.isEmpty()) rs = DatabaseConnection.rechercherHabits(t2);
                else if("Tous".equals(s)) rs = DatabaseConnection.getAllHabits();
                else rs = DatabaseConnection.getHabitsFiltre(s);
                remplirHabits(rs, modelListe);
            } catch(SQLException ex){ err(ex.getMessage()); }
        });
        bR.addActionListener(e->{ cmbF.setSelectedIndex(0); txtSearchHabit.setText(""); chargerListe(); });

        p.add(card, BorderLayout.CENTER);
        return p;
    }

    // ─── FACTURES ────────────────────────────────────────────────
    private JPanel buildFactures() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

        // Filtre par période
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        toolbar.setBackground(Theme.BG_CARD);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            new UI.RoundBorder(Theme.BORDER,8,1), BorderFactory.createEmptyBorder(2,8,2,8)));
        toolbar.add(UI.label("Du :", UI.F_LABEL, Theme.TEXT));
        JTextField tDebut = UI.field(120);
        tDebut.setText(new java.text.SimpleDateFormat("yyyy-MM-01").format(new java.util.Date()));
        toolbar.add(tDebut);
        toolbar.add(UI.label("Au :", UI.F_LABEL, Theme.TEXT));
        JTextField tFin = UI.field(120);
        tFin.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        toolbar.add(tFin);
        JButton bF2 = UI.btn("Filtrer", Theme.PRIMARY,Color.WHITE); sz(bF2,90,34);
        JButton bAll2 = UI.btn("Tout",  new Color(160,160,160),Theme.TEXT); sz(bAll2,70,34);
        toolbar.add(bF2); toolbar.add(bAll2);

        String[] cols = {"#Facture","Client","Type","Libellé","Date","Montant (FCFA)","État habit"};
        modelFactures = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        tableFactures = new JTable(modelFactures); UI.styleTable(tableFactures);
        tableFactures.setDefaultRenderer(Object.class, UI.etatRenderer(6));

        // Footer total
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT,12,8));
        foot.setOpaque(false);
        JLabel lblTotal = UI.label("Total : — FCFA", UI.F_SECTION, Theme.PRIMARY);
        foot.add(lblTotal);

        JPanel card = UI.card("🧾  Factures");
        card.add(toolbar, BorderLayout.NORTH);
        card.add(UI.scroll(tableFactures), BorderLayout.CENTER);
        card.add(foot, BorderLayout.SOUTH);

        Runnable loadFact = () -> {
            modelFactures.setRowCount(0);
            double[] total = {0};
            try{
                ResultSet rs = DatabaseConnection.getFactures();
                while(rs.next()){
                    double mt = rs.getDouble("MontantTotal"); total[0]+=mt;
                    modelFactures.addRow(new Object[]{
                        rs.getInt("IdFacture"),rs.getString("NomClient"),
                        rs.getString("Type"),rs.getString("Libelle"),
                        rs.getString("DateFacture"),String.format("%,.0f",mt),
                        rs.getString("Etat")});
                }
            } catch(SQLException ex){ err(ex.getMessage()); }
            lblTotal.setText("Total : "+String.format("%,.0f",total[0])+" FCFA");
        };
        loadFact.run();

        bF2.addActionListener(e->{
            modelFactures.setRowCount(0);
            double[] total={0};
            try{
                ResultSet rs=DatabaseConnection.getFacturesPeriode(tDebut.getText(),tFin.getText());
                while(rs.next()){
                    double mt=rs.getDouble("MontantTotal"); total[0]+=mt;
                    modelFactures.addRow(new Object[]{
                        rs.getInt("IdFacture"),rs.getString("NomClient"),
                        rs.getString("Type"),rs.getString("Libelle"),
                        rs.getString("DateFacture"),String.format("%,.0f",mt),
                        rs.getString("Etat")});
                }
            } catch(SQLException ex){ err(ex.getMessage()); }
            lblTotal.setText("Total : "+String.format("%,.0f",total[0])+" FCFA");
        });
        bAll2.addActionListener(e->loadFact.run());

        p.add(card, BorderLayout.CENTER);
        return p;
    }

    // ─── RAPPELS ─────────────────────────────────────────────────
    private JPanel buildRappels() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

        // Notifications live
        JPanel notifCard = UI.card("🔔  Notifications en temps réel");
        JPanel notifList = new JPanel();
        notifList.setLayout(new BoxLayout(notifList, BoxLayout.Y_AXIS));
        notifList.setBackground(Theme.BG_CARD);
        notifList.setBorder(new EmptyBorder(10,14,10,14));
        refreshNotifs(notifList);
        NotificationManager.addListener(()->SwingUtilities.invokeLater(()->{
            refreshNotifs(notifList); notifCard.revalidate(); notifCard.repaint();
        }));
        notifCard.add(new JScrollPane(notifList), BorderLayout.CENTER);
        notifCard.setPreferredSize(new Dimension(0,200));

        // Rappels BDD
        String[] cols = {"ID","Client","Téléphone","Type","Libellé","Message","État"};
        modelRappels = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        tableRappels = new JTable(modelRappels); UI.styleTable(tableRappels);

        JPanel rappCard = UI.card("📋  Rappels clients");
        JPanel rFoot = new JPanel(new FlowLayout(FlowLayout.LEFT,10,8)); rFoot.setOpaque(false);
        JButton bRef = UI.btn("🔄 Rafraîchir", Theme.PRIMARY,Color.WHITE); sz(bRef,140,36);
        JButton bClr = UI.btn("🗑️ Vider notifs",Theme.DANGER,Color.WHITE); sz(bClr,160,36);
        bRef.addActionListener(e->chargerRappels());
        bClr.addActionListener(e->{ NotificationManager.clear(); });
        rFoot.add(bRef); rFoot.add(bClr);
        rappCard.add(UI.scroll(tableRappels), BorderLayout.CENTER);
        rappCard.add(rFoot, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, notifCard, rappCard);
        split.setDividerLocation(210); split.setDividerSize(6); split.setBackground(Theme.BG);
        p.add(split, BorderLayout.CENTER);
        return p;
    }

    private void refreshNotifs(JPanel c) {
        c.removeAll();
        java.util.List<NotificationManager.Notif> list = NotificationManager.getAll();
        if(list.isEmpty()){
            JLabel e = UI.label("  ✅  Aucune notification.", UI.F_BODY, Theme.TEXT2);
            c.add(e);
        } else {
            for(NotificationManager.Notif n : list) {
                Color col = "urgent".equals(n.type)?Theme.DANGER
                          : "succes".equals(n.type)?Theme.SUCCESS : Theme.INFO;
                JPanel item = new JPanel(new BorderLayout(8,0)){
                    @Override protected void paintComponent(Graphics g){
                        Graphics2D g2=(Graphics2D)g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(n.lue?Theme.BG:new Color(col.getRed(),col.getGreen(),col.getBlue(),14));
                        g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                        g2.setColor(col); g2.fillRoundRect(0,3,4,getHeight()-6,4,4);
                        g2.dispose();
                    }
                };
                item.setOpaque(false); item.setBorder(new EmptyBorder(7,14,7,14));
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE,52));
                JPanel txt = new JPanel(new BorderLayout()); txt.setOpaque(false);
                JLabel ti = UI.label(n.titre, n.lue?UI.F_BODY:UI.F_LABEL, n.lue?Theme.TEXT2:Theme.TEXT);
                JLabel mg = UI.label(n.message, UI.F_SMALL, Theme.TEXT2);
                txt.add(ti,BorderLayout.NORTH); txt.add(mg,BorderLayout.CENTER);
                JLabel tm = UI.label(n.heure, UI.F_SMALL, Theme.TEXT_MUTED);
                item.add(txt,BorderLayout.CENTER); item.add(tm,BorderLayout.EAST);
                c.add(item); c.add(Box.createVerticalStrut(4));
            }
        }
        c.revalidate(); c.repaint();
    }
    
    private JPanel buildFinance() {
    JPanel p = new JPanel(new BorderLayout(12,12));
    p.setBackground(Theme.BG);
    p.setBorder(new EmptyBorder(18,18,18,18));

    // ===== STATS =====
    JPanel stats = new JPanel(new GridLayout(1,3,10,0));
    stats.setOpaque(false);

    lblDepJour   = UI.statCard(stats, "📅", "Recettes Jour", "FCFA", Theme.SUCCESS);
    lblDepMois   = UI.statCard(stats, "📆", "Recettes Mois", "FCFA", Theme.ACCENT);
    lblDepAnnee  = UI.statCard(stats, "📊", "Recettes Année", "FCFA", Theme.PRIMARY);

    // ===== TABLE =====
    String[] cols = {"Date", "Montant (FCFA)", "Client"};
    modelFinance = new DefaultTableModel(cols,0){
        public boolean isCellEditable(int r,int c){ return false; }
    };

    tableFinance = new JTable(modelFinance);
    UI.styleTable(tableFinance);

    JPanel card = UI.card("💳  Gestion des finances");
    card.add(UI.scroll(tableFinance), BorderLayout.CENTER);

    // ===== BOUTON REFRESH =====
    JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    footer.setOpaque(false);

    JButton btnRefresh = UI.btn("🔄 Rafraîchir", Theme.PRIMARY, Color.WHITE);
    UI.btnSize(btnRefresh, 140, 36);

    btnRefresh.addActionListener(e -> chargerFinance());

    footer.add(btnRefresh);

    card.add(footer, BorderLayout.SOUTH);

    // ===== ASSEMBLAGE =====
    p.add(stats, BorderLayout.NORTH);
    p.add(card, BorderLayout.CENTER);

    return p;
    
    
}
    private void chargerFinance() {
    modelFinance.setRowCount(0);

    double totalJour = 0;
    double totalMois = 0;
    double totalAnnee = 0;

    try {
        ResultSet rs = DatabaseConnection.getFactures();

        java.time.LocalDate today = java.time.LocalDate.now();

        while (rs.next()) {
            double montant = rs.getDouble("MontantTotal");
            String dateStr = rs.getString("DateFacture");

            java.time.LocalDate date = java.time.LocalDate.parse(dateStr);

            // Ajouter dans tableau
            modelFinance.addRow(new Object[]{
                dateStr,
                String.format("%,.0f", montant),
                rs.getString("NomClient")
            });

            // Calcul JOUR
            if (date.equals(today)) {
                totalJour += montant;
            }

            // Calcul MOIS
            if (date.getMonth() == today.getMonth() &&
                date.getYear() == today.getYear()) {
                totalMois += montant;
            }

            // Calcul ANNÉE
            if (date.getYear() == today.getYear()) {
                totalAnnee += montant;
            }
        }

        lblDepJour.setText(String.format("%,.0f FCFA", totalJour));
        lblDepMois.setText(String.format("%,.0f FCFA", totalMois));
        lblDepAnnee.setText(String.format("%,.0f FCFA", totalAnnee));

    } catch (Exception ex) {
        err(ex.getMessage());
    }
}

    // ─── AUTO CHECK ──────────────────────────────────────────────
    private void startAutoCheck() {
        autoCheckTimer = new Timer(true);
        autoCheckTimer.scheduleAtFixedRate(new TimerTask(){
            public void run(){
                try{
                    ResultSet rs = DatabaseConnection.getHabitsASortir();
                    while(rs.next()){
                        int id=rs.getInt("IdHabits");
                        DatabaseConnection.modifierEtatHabit(id,"À sortir");
                        NotificationManager.add("⏰ Habit à remettre !",
                            rs.getString("Type")+" \""+rs.getString("Libelle")+"\" — "+
                            rs.getString("NomClient"),"urgent");
                    }
                    SwingUtilities.invokeLater(()->{ chargerHabits(); chargerListe(); chargerRappels(); });
                } catch(SQLException ignored){}
            }
        },0,60_000);
    }

    // ─── THEME / LOGOUT ──────────────────────────────────────────
    private void showThemeDialog() {
        JDialog dlg = new JDialog(this,"🎨  Thème",true);
        dlg.setSize(360,300); dlg.setLocationRelativeTo(this); dlg.setResizable(false);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG_CARD); p.setBorder(new EmptyBorder(22,28,22,28));
        GridBagConstraints g = new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.weightx=1;
        JLabel t = UI.label("🎨  Choisir un thème", UI.F_SECTION, Theme.PRIMARY);
        g.gridx=0; g.gridy=0; g.insets=new Insets(0,0,8,0); p.add(t,g);
        g.gridy=1; g.insets=new Insets(0,0,16,0); p.add(UI.sep(),g);
        ButtonGroup bg = new ButtonGroup(); int row=2;
        for(Theme.ThemeType type : Theme.ThemeType.values()){
            JRadioButton rb = new JRadioButton(Theme.themeLabel(type));
            rb.setFont(UI.F_BODY); rb.setBackground(Theme.BG_CARD);
            rb.setSelected(Theme.current==type); bg.add(rb);
            g.gridy=row++; g.insets=new Insets(3,0,3,0); p.add(rb,g);
            rb.addActionListener(e->{ ThemeManager.applyAndSave(type); dlg.dispose(); });
        }
        dlg.setContentPane(p); dlg.setVisible(true);
    }

    private void doLogout() {
        if(autoCheckTimer!=null) autoCheckTimer.cancel();
        if(topBar!=null) topBar.stopClock();
        Session.clear(); dispose();
        new LoginForm().setVisible(true);
    }

    /** Popup tableau des tarifs */
    private void afficherTarifs() {
        JDialog dlg = new JDialog(this, "📋  Tarif des habits", true);
        dlg.setSize(440, 540); dlg.setLocationRelativeTo(this); dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(Theme.BG); root.setBorder(new EmptyBorder(20,24,16,24));

        JLabel title = UI.label("💰  Tarification automatique", UI.F_SECTION, Theme.PRIMARY);
        JLabel sub   = UI.label("Prix appliqués automatiquement selon le type d'habit", UI.F_SMALL, Theme.TEXT2);
        JPanel hd = new JPanel(); hd.setOpaque(false);
        hd.setLayout(new BoxLayout(hd, BoxLayout.Y_AXIS));
        hd.add(title); hd.add(Box.createVerticalStrut(4)); hd.add(sub);
        hd.add(Box.createVerticalStrut(14)); hd.add(UI.sep());

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Theme.BG_CARD);
        boolean[] alt = {false};
        Session.TARIFS.forEach((type, prix) -> {
            JPanel row = new JPanel(new BorderLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    g.setColor(alt[0] ? Theme.ROW_EVEN : Theme.ROW_ODD);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            row.setOpaque(false);
            row.setPreferredSize(new Dimension(392, 48));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            row.setMinimumSize(new Dimension(200, 48));
            row.setBorder(new EmptyBorder(0, 18, 0, 18));
            JLabel lType = UI.label("👔  " + type, UI.F_LABEL, Theme.TEXT);
            JLabel lPrix = UI.label(String.format("%,.0f  FCFA", prix), UI.F_LABEL, Theme.ACCENT);
            lPrix.setHorizontalAlignment(SwingConstants.RIGHT);
            row.add(lType, BorderLayout.WEST);
            row.add(lPrix, BorderLayout.EAST);
            list.add(row);
            JSeparator sep = new JSeparator();
            sep.setForeground(Theme.BORDER);
            sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            list.add(sep);
            alt[0] = !alt[0];
        });

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        scroll.getViewport().setBackground(Theme.BG_CARD);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        JButton bClose = UI.btn("✕  Fermer", Theme.PRIMARY, Color.WHITE);
        UI.btnSize(bClose, 130, 38);
        bClose.addActionListener(e -> dlg.dispose());
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        foot.setOpaque(false); foot.add(bClose);

        root.add(hd, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(foot, BorderLayout.SOUTH);
        dlg.setContentPane(root); dlg.setVisible(true);
    }

    // ─── CHARGEMENT ──────────────────────────────────────────────
    private void chargerTout() {
        chargerClients(); chargerCombo(); chargerHabits(); chargerListe();
        chargerRappels(); chargerStats(); chargerFactures();
        chargerFinance();
    }

    private void chargerClients() {
        modelClients.setRowCount(0);
        try{
            ResultSet rs = DatabaseConnection.getAllClients();
            while(rs.next()) modelClients.addRow(new Object[]{
                rs.getInt("IdClient"),rs.getString("NomClient"),
                rs.getString("TelephoneClient"),rs.getInt("NbHabits"),
                String.format("%,.0f",rs.getDouble("TotalPrix"))});
        } catch(SQLException ignored){}
    }

    private void chargerCombo() {
        try{
            ResultSet rs = DatabaseConnection.getAllClients();
            java.util.List<String> n=new java.util.ArrayList<>();
            java.util.List<Integer> ids=new java.util.ArrayList<>();
            while(rs.next()){ n.add(rs.getString("NomClient")); ids.add(rs.getInt("IdClient")); }
            cmbClientHabit.removeAllItems(); n.forEach(cmbClientHabit::addItem);
            clientIdsCombo = ids.stream().mapToInt(Integer::intValue).toArray();
        } catch(SQLException ignored){}
    }

    private void chargerHabits() {
        modelHabits.setRowCount(0);
        try{ remplirHabits(DatabaseConnection.getAllHabits(), modelHabits); }
        catch(SQLException ignored){}
    }

    private void chargerListe() {
        modelListe.setRowCount(0);
        try{ remplirHabits(DatabaseConnection.getAllHabits(), modelListe); }
        catch(SQLException ignored){}
    }

    private void remplirHabits(ResultSet rs, DefaultTableModel m) throws SQLException {
        while(rs.next()) m.addRow(new Object[]{
            rs.getInt("IdHabits"),rs.getString("NomClient"),
            rs.getString("Type"),rs.getString("Libelle"),rs.getString("DateDepot"),
            String.format("%,.0f",rs.getDouble("Prix")),rs.getString("Etat"),
            rs.getString("DateSortie")!=null?rs.getString("DateSortie"):"—"});
    }

    private void chargerRappels() {
        modelRappels.setRowCount(0);
        try{
            ResultSet rs = DatabaseConnection.getRappels();
            while(rs.next()) modelRappels.addRow(new Object[]{
                rs.getInt("IdRappel"),rs.getString("NomClient"),rs.getString("TelephoneClient"),
                rs.getString("Type"),rs.getString("Libelle"),rs.getString("Message"),rs.getString("Etat")});
        } catch(SQLException ignored){}
    }

    private void chargerStats() {
        try{
            ResultSet rs = DatabaseConnection.getStatsDuJour();
            if(rs.next()){
                lblDepots.setText(rs.getString("depots_jour"));
                lblSorties.setText(rs.getString("sorties_jour"));
                lblRecettes.setText(String.format("%,.0f",rs.getDouble("recettes_jour"))+" F");
                lblEnCours.setText(rs.getString("en_cours"));
                lblPrets.setText(rs.getString("prets"));
                lblClients.setText(rs.getString("total_clients"));
            }
        } catch(SQLException ignored){}
    }

    private void chargerFactures() {
        if(modelFactures==null) return;
        modelFactures.setRowCount(0);
        try{
            ResultSet rs = DatabaseConnection.getFactures();
            while(rs.next()) modelFactures.addRow(new Object[]{
                rs.getInt("IdFacture"),rs.getString("NomClient"),
                rs.getString("Type"),rs.getString("Libelle"),
                rs.getString("DateFacture"),
                String.format("%,.0f",rs.getDouble("MontantTotal")),
                rs.getString("Etat")});
        } catch(SQLException ignored){}
    }

    // ─── UTILS ───────────────────────────────────────────────────
    private void clearClient() { txtNomClient.setText(""); txtTelClient.setText(""); selClientId=-1; tableClients.clearSelection(); }
    private void clearHabit() {
        txtLibelle.setText("");
        txtDateDepot.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        if(cmbType!=null) cmbType.setSelectedIndex(0);
        if(lblPrixAffiche!=null) lblPrixAffiche.setText(String.format("%,.0f  FCFA", getPrixType()));
        selHabitId = -1;
    }
    private void sz(JButton b, int w){ UI.btnSize(b,w,38); }
    private void sz(JButton b, int w, int h){ UI.btnSize(b,w,h); }
    private void info(String m){ JOptionPane.showMessageDialog(this,m,"Info",JOptionPane.INFORMATION_MESSAGE); }
    private void warn(String m){ JOptionPane.showMessageDialog(this,m,"Attention",JOptionPane.WARNING_MESSAGE); }
    private void err(String m) { JOptionPane.showMessageDialog(this,"Erreur :\n"+m,"Erreur",JOptionPane.ERROR_MESSAGE); }
}
