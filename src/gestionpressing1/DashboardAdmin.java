package gestionpressing1;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Timer;
import java.util.TimerTask;

public class DashboardAdmin extends JFrame {

    // Tables
    private DefaultTableModel modelClients, modelEmployes, modelHabits, modelRappels, modelFactures, modelStats;
    private JTable tableClients, tableEmployes, tableHabits, tableRappels, tableFactures;

    // Formulaire employé
    private JTextField txtNom, txtPrenom, txtTel, txtLogin;
    private JPasswordField txtPassword;
    private int selEmpId = -1;

    // Stats labels
    private JLabel lblDepots, lblSorties, lblRecettes, lblEnCours, lblPrets, lblASortir, lblClients, lblEmployes;
    private JLabel lblRecettesMois;

    // Nav
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private Sidebar sidebar;
    private TopBar topBar;

    private Timer autoCheckTimer;
    
    private DefaultTableModel modelFinance;
    private JTable tableFinance;
    private JLabel lblDepJour, lblDepMois, lblDepAnnee;

    public DashboardAdmin() {
        initUI();
        ThemeManager.register(this);
        addWindowListener(new WindowAdapter(){
            public void windowClosed(WindowEvent e){
                ThemeManager.unregister(DashboardAdmin.this);
                if(autoCheckTimer!=null) autoCheckTimer.cancel();
                if(topBar!=null) topBar.stopClock();
            }
        });
        chargerTout();
        startAutoCheck();
    }

    private void initUI() {
        setTitle("PressManager Pro — Console Administrateur");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1380, 820);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1150, 700));

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        setContentPane(root);

        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BG);
        contentPanel.add(buildDashboard(),  "dashboard");
        contentPanel.add(buildClients(),    "clients");
        contentPanel.add(buildHabits(),     "habits");
        contentPanel.add(buildEmployes(),   "employes");
        contentPanel.add(buildFactures(),   "factures");
        contentPanel.add(buildAnalytics(),  "analytics");
        contentPanel.add(buildRappels(),    "rappels");
        contentPanel.add(buildFinance(), "finances");

        Sidebar.NavItem[] items = {
            new Sidebar.NavItem("🏠","Vue globale",    "dashboard"),
            new Sidebar.NavItem("👥","Clients",        "clients"),
            new Sidebar.NavItem("👔","Habits",         "habits"),
            new Sidebar.NavItem("👷","Employés",       "employes"),
            new Sidebar.NavItem("🧾","Factures",       "factures"),
            new Sidebar.NavItem("📊","Analytiques",    "analytics"),
            new Sidebar.NavItem("🔔","Rappels",        "rappels"),
            new Sidebar.NavItem("💳","Finances", "finances"),
        };
        sidebar = new Sidebar(cardLayout, contentPanel, items, true,
            this::doLogout, this::showThemeDialog);

        topBar = new TopBar("Console Administrateur", true, () -> {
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

    // ═══════════════════════════════════════════════════════════════
    //  DASHBOARD
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildDashboard() {
        JPanel p = new JPanel(new BorderLayout(12,12));
        p.setBackground(Theme.BG);
        p.setBorder(new EmptyBorder(20,20,20,20));

        // Ligne 1 : 8 cartes stats
        JPanel row1 = new JPanel(new GridLayout(1,8,8,0));
        row1.setOpaque(false);
        lblDepots      = UI.statCard(row1,"📥","Dépôts",     "aujourd'hui", new Color(59,130,246));
        lblSorties     = UI.statCard(row1,"📤","Sorties",    "aujourd'hui", Theme.ACCENT);
        lblRecettes    = UI.statCard(row1,"💰","Recettes",   "FCFA auj.",   new Color(139,92,246));
        lblRecettesMois= UI.statCard(row1,"📈","Ce mois",    "FCFA",        new Color(236,72,153));
        lblEnCours     = UI.statCard(row1,"⏳","En cours",   "habits",      Theme.WARNING);
        lblPrets       = UI.statCard(row1,"✅","Prêts",      "à retirer",   Theme.SUCCESS);
        lblASortir     = UI.statCard(row1,"⚠","À sortir",   "urgent",      Theme.DANGER);
        lblClients     = UI.statCard(row1,"👥","Clients",    "total",       new Color(14,165,233));

        // Ligne 2 : activité récente + top clients
        JPanel row2 = new JPanel(new GridLayout(1,2,12,0));
        row2.setOpaque(false);

        // Activité récente
        JPanel recentCard = UI.card("📋  10 derniers habits");
        String[] cols = {"ID","Client","Type","État","Prix (FCFA)","Dépôt"};
        DefaultTableModel m = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t = new JTable(m); UI.styleTable(t); t.setDefaultRenderer(Object.class, UI.etatRenderer(3));
        try{
            ResultSet rs = DatabaseConnection.getAllHabits(); int i=0;
            while(rs.next()&&i<10){
                m.addRow(new Object[]{rs.getInt("IdHabits"),rs.getString("NomClient"),
                    rs.getString("Type"),rs.getString("Etat"),
                    String.format("%,.0f",rs.getDouble("Prix")),rs.getString("DateDepot")});
                i++;
            }
        } catch(SQLException ignored){}
        recentCard.add(UI.scroll(t), BorderLayout.CENTER);
        row2.add(recentCard);

        // Top clients
        JPanel topClientsCard = UI.card("🏆  Top 8 Clients");
        String[] cols2 = {"Client","Nb habits","Total dépensé (FCFA)"};
        DefaultTableModel m2 = new DefaultTableModel(cols2,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t2 = new JTable(m2); UI.styleTable(t2);
        // Renderer pour mettre en valeur le top
        t2.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(tbl,v,sel,foc,row,col);
                setBackground(sel?new Color(Theme.PRIMARY.getRed(),Theme.PRIMARY.getGreen(),Theme.PRIMARY.getBlue(),50)
                                : (row%2==0?Theme.ROW_ODD:Theme.ROW_EVEN));
                setForeground(row==0?Theme.ACCENT:Theme.TEXT);
                setFont(row<3?UI.F_LABEL:UI.F_TABLE);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER_LIGHT),
                    BorderFactory.createEmptyBorder(0,12,0,8)));
                if(row==0&&col==0) setText("🥇 " + (v!=null?v.toString():""));
                else if(row==1&&col==0) setText("🥈 " + (v!=null?v.toString():""));
                else if(row==2&&col==0) setText("🥉 " + (v!=null?v.toString():""));
                return this;
            }
        });
        try{
            ResultSet rs2 = DatabaseConnection.getTopClients(8);
            while(rs2.next()) m2.addRow(new Object[]{
                rs2.getString("NomClient"),rs2.getInt("NbHabits"),
                String.format("%,.0f",rs2.getDouble("TotalDepense"))});
        } catch(SQLException ignored){}
        topClientsCard.add(UI.scroll(t2), BorderLayout.CENTER);
        row2.add(topClientsCard);

        // Bouton refresh
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,6));
        footer.setOpaque(false);
        JButton bRef = UI.btn("🔄 Rafraîchir tout", Theme.PRIMARY, Color.WHITE); UI.btnSize(bRef,170,36);
        bRef.addActionListener(e -> chargerTout());
        footer.add(bRef);

        JPanel center = new JPanel(new BorderLayout(0,12));
        center.setOpaque(false);
        center.add(row2, BorderLayout.CENTER);
        center.add(footer, BorderLayout.SOUTH);

        p.add(row1, BorderLayout.NORTH);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════════════════════
    //  CLIENTS (lecture seule + fiche)
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildClients() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

        // Bandeau info
        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT,12,10));
        info.setBackground(new Color(Theme.ADMIN_ACC.getRed(),Theme.ADMIN_ACC.getGreen(),Theme.ADMIN_ACC.getBlue(),18));
        info.setBorder(new UI.RoundBorder(Theme.ADMIN_ACC,8,1));
        JLabel infoLbl = UI.label(
            "  🔒  Mode consultation — double-cliquez pour la fiche complète",
            UI.F_LABEL, Theme.ADMIN_ACC);
        info.add(infoLbl);

        // Barre de recherche
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,6));
        searchBar.setOpaque(false);
        searchBar.add(UI.label("🔍 Recherche :", UI.F_LABEL, Theme.TEXT));
        JTextField tSearch = UI.field(240); searchBar.add(tSearch);
        JButton bS = UI.btn("Chercher",Theme.PRIMARY,Color.WHITE); UI.btnSize(bS,100,34);
        JButton bA = UI.btn("Tout",    new Color(160,160,160),Theme.TEXT); UI.btnSize(bA,70,34);
        searchBar.add(bS); searchBar.add(bA);

        String[] cols = {"ID","Nom complet","Téléphone","Nb habits","Total (FCFA)"};
        modelClients = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        tableClients = new JTable(modelClients); UI.styleTable(tableClients);
        tableClients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableClients.addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent e){
                if(e.getClickCount()==2&&tableClients.getSelectedRow()>=0){
                    int row=tableClients.getSelectedRow();
                    ouvrirFicheClient(
                        (int)modelClients.getValueAt(row,0),
                        modelClients.getValueAt(row,1).toString(),
                        modelClients.getValueAt(row,2).toString());
                }
            }
        });

        JPanel card = UI.card("👥  Liste des clients  (double-clic pour la fiche)");
        card.add(searchBar, BorderLayout.NORTH);
        card.add(UI.scroll(tableClients), BorderLayout.CENTER);

        bS.addActionListener(e->{
            String t=tSearch.getText().trim();
            if(t.isEmpty()){ chargerClients(); return; }
            try{ modelClients.setRowCount(0);
                 ResultSet rs=DatabaseConnection.rechercherClients(t);
                 while(rs.next()) modelClients.addRow(new Object[]{
                     rs.getInt("IdClient"),rs.getString("NomClient"),
                     rs.getString("TelephoneClient"),rs.getInt("NbHabits"),
                     String.format("%,.0f",rs.getDouble("TotalPrix"))});
            } catch(SQLException ex){ err(ex.getMessage()); }
        });
        bA.addActionListener(e->{ tSearch.setText(""); chargerClients(); });

        p.add(info, BorderLayout.NORTH);
        p.add(card, BorderLayout.CENTER);
        return p;
    }

    private void ouvrirFicheClient(int idClient, String nom, String tel) {
        JDialog dlg = new JDialog(this,"Fiche client — "+nom,true);
        dlg.setSize(980,600); dlg.setLocationRelativeTo(this);
        JPanel root2 = new JPanel(new BorderLayout(10,10));
        root2.setBackground(Theme.BG); root2.setBorder(new EmptyBorder(16,16,16,16));

        // Header gradient
        JPanel hd = new JPanel(new BorderLayout()){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,Theme.SIDEBAR_BG,getWidth(),0,Theme.PRIMARY));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.dispose();
            }
        };
        hd.setPreferredSize(new Dimension(0,76)); hd.setBorder(new EmptyBorder(12,20,12,20));

        JPanel hdL = new JPanel(new FlowLayout(FlowLayout.LEFT,12,0)); hdL.setOpaque(false);
        JLabel ico2 = new JLabel("👤"); ico2.setFont(new Font("Segoe UI Emoji",Font.PLAIN,34));
        JPanel hdTxt = new JPanel(); hdTxt.setOpaque(false);
        hdTxt.setLayout(new BoxLayout(hdTxt,BoxLayout.Y_AXIS));
        JLabel nm = UI.label(nom, new Font("Segoe UI",Font.BOLD,18), Color.WHITE);
        JLabel tl = UI.label("📞 "+tel+"  |  ID client : #"+idClient,
            new Font("Segoe UI",Font.PLAIN,12), new Color(190,220,255));
        hdTxt.add(nm); hdTxt.add(tl);
        hdL.add(ico2); hdL.add(hdTxt);
        JLabel rdOnly = UI.label("🔒 LECTURE SEULE", UI.F_LABEL, Theme.ADMIN_ACC);
        hd.add(hdL,BorderLayout.WEST); hd.add(rdOnly,BorderLayout.EAST);

        String[] cols={"ID","Type","Libellé","Dépôt","Prix (FCFA)","État","Sortie","Facture"};
        DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable t=new JTable(m); UI.styleTable(t); t.setDefaultRenderer(Object.class,UI.etatRenderer(5));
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

        JPanel card=UI.card("👔  Habits de "+nom+" — historique complet");
        card.add(UI.scroll(t),BorderLayout.CENTER);

        JPanel foot=new JPanel(new FlowLayout(FlowLayout.RIGHT,12,8));
        foot.setBackground(Theme.BG);
        foot.setBorder(BorderFactory.createMatteBorder(1,0,0,0,Theme.BORDER));
        JLabel totLbl=UI.label("📊 "+m.getRowCount()+" habit(s)   |   💰 Total : "+
            String.format("%,.0f",total)+" FCFA", UI.F_LABEL, Theme.PRIMARY);
        JButton bClose=UI.btn("✕  Fermer",Theme.DANGER,Color.WHITE); UI.btnSize(bClose,120,36);
        bClose.addActionListener(ev->dlg.dispose());
        foot.add(totLbl); foot.add(bClose);

        root2.add(hd,BorderLayout.NORTH); root2.add(card,BorderLayout.CENTER); root2.add(foot,BorderLayout.SOUTH);
        dlg.setContentPane(root2); dlg.setVisible(true);
    }

    // ═══════════════════════════════════════════════════════════════
    //  HABITS (lecture + filtre)
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildHabits() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        toolbar.setBackground(Theme.BG_CARD);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            new UI.RoundBorder(Theme.BORDER,8,1), BorderFactory.createEmptyBorder(2,8,2,8)));
        toolbar.add(UI.label("Filtrer :", UI.F_LABEL, Theme.TEXT));
        JComboBox<String> cmbF = UI.combo(new String[]{"Tous","En cours","Prêt","Sorti","À sortir"},155);
        toolbar.add(cmbF);
        toolbar.add(Box.createHorizontalStrut(10));
        toolbar.add(UI.label("🔍 Chercher :", UI.F_LABEL, Theme.TEXT));
        JTextField tSearch = UI.field(200); toolbar.add(tSearch);
        JButton bF = UI.btn("Filtrer",Theme.PRIMARY,Color.WHITE); UI.btnSize(bF,90,34);
        JButton bR = UI.btn("Tout",   new Color(160,160,160),Theme.TEXT); UI.btnSize(bR,70,34);
        toolbar.add(bF); toolbar.add(bR);

        String[] cols = {"ID","Client","Téléphone","Type","Libellé","Dépôt","Prix (FCFA)","État","Sortie"};
        modelHabits = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        tableHabits = new JTable(modelHabits); UI.styleTable(tableHabits);
        tableHabits.setDefaultRenderer(Object.class, UI.etatRenderer(7));

        // Bouton changer état (admin peut aussi changer)
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEFT,8,6));
        foot.setOpaque(false);
        JButton bEtat = UI.btn("🔄 Changer état", Theme.PRIMARY, Color.WHITE); UI.btnSize(bEtat,155,36);
        JButton bDel  = UI.btn("🗑️ Supprimer",   Theme.DANGER,  Color.WHITE); UI.btnSize(bDel, 120,36);
        foot.add(bEtat); foot.add(bDel);

        JPanel card = UI.card("👔  Tous les habits");
        card.add(toolbar, BorderLayout.NORTH);
        card.add(UI.scroll(tableHabits), BorderLayout.CENTER);
        card.add(foot, BorderLayout.SOUTH);

        bF.addActionListener(e->{
            String s = cmbF.getSelectedItem().toString();
            String t = tSearch.getText().trim();
            try{
                modelHabits.setRowCount(0);
                ResultSet rs;
                if(!t.isEmpty()) rs = DatabaseConnection.rechercherHabits(t);
                else if("Tous".equals(s)) rs = DatabaseConnection.getAllHabits();
                else rs = DatabaseConnection.getHabitsFiltre(s);
                remplirHabits(rs,modelHabits);
            } catch(SQLException ex){ err(ex.getMessage()); }
        });
        bR.addActionListener(e->{ cmbF.setSelectedIndex(0); tSearch.setText(""); chargerHabits(); });

        bEtat.addActionListener(e->{
            int row = tableHabits.getSelectedRow();
            if(row<0){warn("Sélectionnez un habit."); return;}
            int idH = (int)modelHabits.getValueAt(row,0);
            String[] etats={"En cours","Prêt","Sorti","À sortir"};
            String ch=(String)JOptionPane.showInputDialog(this,"Nouvel état :","Changer l'état",
                JOptionPane.QUESTION_MESSAGE,null,etats,etats[0]);
            if(ch!=null){
                try{ DatabaseConnection.modifierEtatHabit(idH,ch); chargerHabits(); }
                catch(SQLException ex){ err(ex.getMessage()); }
            }
        });
        bDel.addActionListener(e->{
            int row = tableHabits.getSelectedRow();
            if(row<0){warn("Sélectionnez un habit."); return;}
            int idH = (int)modelHabits.getValueAt(row,0);
            if(JOptionPane.showConfirmDialog(this,"Supprimer définitivement cet habit ?","Confirmation",
                JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION){
                try{ DatabaseConnection.supprimerHabit(idH); chargerHabits(); chargerStats(); }
                catch(SQLException ex){ err(ex.getMessage()); }
            }
        });

        p.add(card, BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════════════════════
    //  EMPLOYÉS
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildEmployes() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

        JPanel form = UI.formCard("👷  Gestion des employés");
        form.add(UI.label("Nom *",          UI.F_LABEL, Theme.TEXT), UI.gbc(0,1));
        txtNom = UI.field(180); form.add(txtNom, UI.gbc(1,1));
        form.add(UI.label("Prénom *",       UI.F_LABEL, Theme.TEXT), UI.gbc(2,1));
        txtPrenom = UI.field(180); form.add(txtPrenom, UI.gbc(3,1));
        form.add(UI.label("Téléphone",      UI.F_LABEL, Theme.TEXT), UI.gbc(4,1));
        txtTel = UI.field(150); form.add(txtTel, UI.gbc(5,1));

        form.add(UI.label("Login *",        UI.F_LABEL, Theme.TEXT), UI.gbc(0,2));
        txtLogin = UI.field(180); form.add(txtLogin, UI.gbc(1,2));
        form.add(UI.label("Mot de passe *", UI.F_LABEL, Theme.TEXT), UI.gbc(2,2));
        txtPassword = UI.password(180); form.add(txtPassword, UI.gbc(3,2));

        GridBagConstraints gb = UI.gbc(0,3); gb.gridwidth=6;
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT,8,6)); btnRow.setOpaque(false);
        JButton bAj  = UI.btn("💾  Créer employé",   Theme.ACCENT,   Color.WHITE);
        JButton bMod = UI.btn("✏️  Modifier",         Theme.PRIMARY,  Color.WHITE);
        JButton bMdp = UI.btn("🔑  Changer MDP",      new Color(14,165,233), Color.WHITE);
        JButton bSup = UI.btn("🗑️  Supprimer",       Theme.DANGER,   Color.WHITE);
        JButton bClr = UI.btn("↺  Effacer",           new Color(160,160,160), Theme.TEXT);
        UI.btnSize(bAj,165,38); UI.btnSize(bMod,125,38); UI.btnSize(bMdp,145,38);
        UI.btnSize(bSup,125,38); UI.btnSize(bClr,110,38);
        btnRow.add(bAj); btnRow.add(bMod); btnRow.add(bMdp); btnRow.add(bSup); btnRow.add(bClr);
        form.add(btnRow, gb);

        String[] cols = {"ID","Nom","Prénom","Téléphone","Login"};
        modelEmployes = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        tableEmployes = new JTable(modelEmployes); UI.styleTable(tableEmployes);
        tableEmployes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableEmployes.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&tableEmployes.getSelectedRow()>=0){
                int row=tableEmployes.getSelectedRow();
                selEmpId=(int)modelEmployes.getValueAt(row,0);
                txtNom.setText(modelEmployes.getValueAt(row,1).toString());
                txtPrenom.setText(modelEmployes.getValueAt(row,2).toString());
                txtTel.setText(modelEmployes.getValueAt(row,3).toString());
                txtLogin.setText(modelEmployes.getValueAt(row,4).toString());
                txtPassword.setText("");
            }
        });

        JPanel card = UI.card("👷  Liste des employés");
        card.add(UI.scroll(tableEmployes), BorderLayout.CENTER);

        bAj.addActionListener(e->{
            if(txtNom.getText().trim().isEmpty()||txtPrenom.getText().trim().isEmpty()
                ||txtLogin.getText().trim().isEmpty()||txtPassword.getPassword().length==0){
                warn("Remplissez tous les champs obligatoires (*)."); return;
            }
            try{
                DatabaseConnection.ajouterEmploye(txtNom.getText().trim(),txtPrenom.getText().trim(),
                    txtTel.getText().trim(),txtLogin.getText().trim(),new String(txtPassword.getPassword()));
                info("✅ Employé créé."); clearEmp(); chargerEmployes(); chargerStats();
            } catch(SQLException ex){ err(ex.getMessage()); }
        });
        bMod.addActionListener(e->{
            if(selEmpId<0){warn("Sélectionnez un employé."); return;}
            try{
                DatabaseConnection.modifierEmploye(selEmpId,txtNom.getText().trim(),
                    txtPrenom.getText().trim(),txtTel.getText().trim(),txtLogin.getText().trim());
                info("✅ Employé modifié."); clearEmp(); chargerEmployes();
            } catch(SQLException ex){ err(ex.getMessage()); }
        });
        bMdp.addActionListener(e->{
            if(selEmpId<0){warn("Sélectionnez un employé."); return;}
            JPasswordField nPwd = UI.password(260);
            JPasswordField cPwd = UI.password(260);
            JPanel dp = new JPanel(new GridLayout(4,1,6,6));
            dp.add(UI.label("Nouveau mot de passe :",UI.F_LABEL,Theme.TEXT));
            dp.add(nPwd);
            dp.add(UI.label("Confirmer :",UI.F_LABEL,Theme.TEXT));
            dp.add(cPwd);
            int res=JOptionPane.showConfirmDialog(this,dp,"🔑 Changer le mot de passe",JOptionPane.OK_CANCEL_OPTION);
            if(res==JOptionPane.OK_OPTION){
                String np=new String(nPwd.getPassword()), cp=new String(cPwd.getPassword());
                if(np.length()<4){warn("Mot de passe trop court (min 4 caract.)."); return;}
                if(!np.equals(cp)){warn("Les mots de passe ne correspondent pas."); return;}
                try{ DatabaseConnection.changerMotDePasse(selEmpId,np); info("✅ Mot de passe mis à jour."); }
                catch(SQLException ex){ err(ex.getMessage()); }
            }
        });
        bSup.addActionListener(e->{
            if(selEmpId<0){warn("Sélectionnez un employé."); return;}
            if(JOptionPane.showConfirmDialog(this,"Supprimer cet employé ?","Confirmation",
                JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE)==JOptionPane.YES_OPTION){
                try{ DatabaseConnection.supprimerEmploye(selEmpId);
                     info("Employé supprimé."); clearEmp(); chargerEmployes(); chargerStats();
                } catch(SQLException ex){ err(ex.getMessage()); }
            }
        });
        bClr.addActionListener(e->clearEmp());

        JPanel top = new JPanel(new BorderLayout(0,10)); top.setOpaque(false);
        top.add(form, BorderLayout.NORTH);
        p.add(top, BorderLayout.NORTH);
        p.add(card, BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════════════════════
    //  FACTURES
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildFactures() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,8));
        toolbar.setBackground(Theme.BG_CARD);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
            new UI.RoundBorder(Theme.BORDER,8,1), BorderFactory.createEmptyBorder(2,8,2,8)));
        toolbar.add(UI.label("Du :", UI.F_LABEL, Theme.TEXT));
        JTextField tD = UI.field(120);
        tD.setText(new java.text.SimpleDateFormat("yyyy-MM-01").format(new java.util.Date()));
        toolbar.add(tD);
        toolbar.add(UI.label("Au :", UI.F_LABEL, Theme.TEXT));
        JTextField tF2 = UI.field(120);
        tF2.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
        toolbar.add(tF2);
        JButton bFilt = UI.btn("Filtrer",Theme.PRIMARY,Color.WHITE); UI.btnSize(bFilt,90,34);
        JButton bAll  = UI.btn("Tout",   new Color(160,160,160),Theme.TEXT); UI.btnSize(bAll,70,34);
        toolbar.add(bFilt); toolbar.add(bAll);

        String[] cols = {"#Facture","Client","Type","Libellé","Date","Montant (FCFA)","État"};
        modelFactures = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        tableFactures = new JTable(modelFactures); UI.styleTable(tableFactures);
        tableFactures.setDefaultRenderer(Object.class, UI.etatRenderer(6));

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT,12,8));
        foot.setOpaque(false);
        JLabel lblTot = UI.label("Total : — FCFA", UI.F_SECTION, Theme.PRIMARY);
        foot.add(lblTot);

        JPanel card = UI.card("🧾  Factures");
        card.add(toolbar, BorderLayout.NORTH);
        card.add(UI.scroll(tableFactures), BorderLayout.CENTER);
        card.add(foot, BorderLayout.SOUTH);

        Runnable loadAll = () -> {
            modelFactures.setRowCount(0); double[] tot={0};
            try{
                ResultSet rs = DatabaseConnection.getFactures();
                while(rs.next()){ double mt=rs.getDouble("MontantTotal"); tot[0]+=mt;
                    modelFactures.addRow(new Object[]{rs.getInt("IdFacture"),rs.getString("NomClient"),
                        rs.getString("Type"),rs.getString("Libelle"),rs.getString("DateFacture"),
                        String.format("%,.0f",mt),rs.getString("Etat")});
                }
            } catch(SQLException ex){ err(ex.getMessage()); }
            lblTot.setText("Total : "+String.format("%,.0f",tot[0])+" FCFA");
        };
        loadAll.run();

        bFilt.addActionListener(e->{
            modelFactures.setRowCount(0); double[] tot={0};
            try{
                ResultSet rs=DatabaseConnection.getFacturesPeriode(tD.getText(),tF2.getText());
                while(rs.next()){ double mt=rs.getDouble("MontantTotal"); tot[0]+=mt;
                    modelFactures.addRow(new Object[]{rs.getInt("IdFacture"),rs.getString("NomClient"),
                        rs.getString("Type"),rs.getString("Libelle"),rs.getString("DateFacture"),
                        String.format("%,.0f",mt),rs.getString("Etat")});
                }
            } catch(SQLException ex){ err(ex.getMessage()); }
            lblTot.setText("Total période : "+String.format("%,.0f",tot[0])+" FCFA");
        });
        bAll.addActionListener(e->loadAll.run());

        p.add(card, BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════════════════════
    //  ANALYTIQUES (nouvelle section)
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildAnalytics() {
        JPanel p = new JPanel(new BorderLayout(12,12));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

        // Ligne 1 : Stats par type + Top clients + Tarifs côte à côte
        JPanel row1 = new JPanel(new GridLayout(1,3,12,0));
        row1.setOpaque(false);

        // Stats par type de vêtement
        JPanel typeCard = UI.card("👔  Répartition par type de vêtement");
        String[] tCols = {"Type","Nombre","Total (FCFA)"};
        DefaultTableModel mType = new DefaultTableModel(tCols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable tType = new JTable(mType); UI.styleTable(tType);
        // Renderer coloré
        tType.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            Color[] palette = {new Color(59,130,246),new Color(16,185,129),new Color(245,158,11),
                new Color(239,68,68),new Color(139,92,246),new Color(236,72,153),
                new Color(14,165,233),new Color(20,184,166)};
            @Override public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(tbl,v,sel,foc,row,col);
                Color c2 = palette[row % palette.length];
                setBackground(sel?new Color(Theme.PRIMARY.getRed(),Theme.PRIMARY.getGreen(),Theme.PRIMARY.getBlue(),50)
                               :(row%2==0?Theme.ROW_ODD:Theme.ROW_EVEN));
                setForeground(col==0?c2:Theme.TEXT);
                setFont(col==0?UI.F_LABEL:UI.F_TABLE);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER_LIGHT),
                    BorderFactory.createEmptyBorder(0,12,0,8)));
                if(col==0&&v!=null) setText("● "+v.toString());
                return this;
            }
        });
        try{
            ResultSet rs = DatabaseConnection.getStatsParType();
            while(rs.next()) mType.addRow(new Object[]{
                rs.getString("Type"),rs.getInt("Nb"),
                String.format("%,.0f",rs.getDouble("Total"))});
        } catch(SQLException ignored){}
        typeCard.add(UI.scroll(tType), BorderLayout.CENTER);
        row1.add(typeCard);

        // Top 10 clients
        JPanel topCard = UI.card("🏆  Top 10 clients fidèles");
        String[] tCols2 = {"Rang","Client","Habits","Total (FCFA)"};
        DefaultTableModel mTop = new DefaultTableModel(tCols2,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable tTop = new JTable(mTop); UI.styleTable(tTop);
        tTop.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            String[] medals={"🥇","🥈","🥉"};
            @Override public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(tbl,v,sel,foc,row,col);
                setBackground(sel?new Color(Theme.PRIMARY.getRed(),Theme.PRIMARY.getGreen(),Theme.PRIMARY.getBlue(),50)
                               :(row%2==0?Theme.ROW_ODD:Theme.ROW_EVEN));
                setForeground(row<3?Theme.ACCENT:Theme.TEXT);
                setFont(row<3?UI.F_LABEL:UI.F_TABLE);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER_LIGHT),
                    BorderFactory.createEmptyBorder(0,12,0,8)));
                if(col==0&&row<3&&v!=null) setText(medals[row]);
                return this;
            }
        });
        int rank=1;
        try{
            ResultSet rs2 = DatabaseConnection.getTopClients(10);
            while(rs2.next()) mTop.addRow(new Object[]{rank++,
                rs2.getString("NomClient"),rs2.getInt("NbHabits"),
                String.format("%,.0f",rs2.getDouble("TotalDepense"))});
        } catch(SQLException ignored){}
        topCard.add(UI.scroll(tTop), BorderLayout.CENTER);
        row1.add(topCard);

        // Tableau tarifaire (admin peut voir mais pas modifier — édition future)
        JPanel tarifCard = UI.card("💰  Tarification automatique");
        JPanel tarifList = new JPanel(new GridLayout(Session.TARIFS.size(), 1, 0, 0));
        tarifList.setBackground(Theme.BG_CARD);
        boolean[] alt2 = {false};
        Session.TARIFS.forEach((type, prix) -> {
            JPanel row = new JPanel(new BorderLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    g.setColor(alt2[0] ? Theme.ROW_EVEN : Theme.ROW_ODD);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            row.setOpaque(false);
            row.setBorder(new EmptyBorder(9, 16, 9, 16));
            JLabel lType = UI.label("👔  " + type, UI.F_LABEL, Theme.TEXT);
            JLabel lPrix = UI.label(String.format("%,.0f  FCFA", prix), UI.F_LABEL, Theme.ACCENT);
            lPrix.setHorizontalAlignment(SwingConstants.RIGHT);
            row.add(lType, BorderLayout.WEST);
            row.add(lPrix, BorderLayout.EAST);
            tarifList.add(row);
            alt2[0] = !alt2[0];
        });
        JLabel note = UI.label("  ℹ️  Prix appliqués automatiquement à l'enregistrement",
            UI.F_SMALL, Theme.TEXT2);
        note.setBorder(new EmptyBorder(6,12,6,12));
        tarifCard.add(tarifList, BorderLayout.CENTER);
        tarifCard.add(note, BorderLayout.SOUTH);
        row1.add(tarifCard);

        // Ligne 2 : Recettes sur 30 jours
        JPanel recCard = UI.card("📈  Recettes journalières (30 derniers jours)");
        String[] rCols = {"Date","Nb factures","Recettes (FCFA)"};
        DefaultTableModel mRec = new DefaultTableModel(rCols,0){public boolean isCellEditable(int r,int c){return false;}};
        JTable tRec = new JTable(mRec); UI.styleTable(tRec);
        tRec.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            @Override public Component getTableCellRendererComponent(JTable tbl,Object v,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(tbl,v,sel,foc,row,col);
                setBackground(sel?new Color(Theme.PRIMARY.getRed(),Theme.PRIMARY.getGreen(),Theme.PRIMARY.getBlue(),50)
                               :(row%2==0?Theme.ROW_ODD:Theme.ROW_EVEN));
                setForeground(col==2?Theme.ACCENT:Theme.TEXT);
                setFont(col==2?UI.F_LABEL:UI.F_TABLE);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0,0,1,0,Theme.BORDER_LIGHT),
                    BorderFactory.createEmptyBorder(0,12,0,8)));
                return this;
            }
        });
        double[] totalRec={0}; int[] nbJours={0};
        try{
            ResultSet rs3 = DatabaseConnection.getRecettesParJour(30);
            while(rs3.next()){
                double r3=rs3.getDouble("Total"); totalRec[0]+=r3; nbJours[0]++;
                mRec.addRow(new Object[]{rs3.getString("DateFacture"),
                    rs3.getInt("NbFactures"),String.format("%,.0f",r3)});
            }
        } catch(SQLException ignored){}
        JPanel recFoot = new JPanel(new FlowLayout(FlowLayout.RIGHT,14,8));
        recFoot.setOpaque(false);
        double moy = nbJours[0]>0 ? totalRec[0]/nbJours[0] : 0;
        JLabel recTotLbl = UI.label(
            "Total 30j : "+String.format("%,.0f",totalRec[0])+" FCFA   |   Moy/jour : "+
            String.format("%,.0f",moy)+" FCFA", UI.F_LABEL, Theme.PRIMARY);
        recFoot.add(recTotLbl);
        recCard.add(UI.scroll(tRec), BorderLayout.CENTER);
        recCard.add(recFoot, BorderLayout.SOUTH);

        // Bouton rafraîchir
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,6));
        foot.setOpaque(false);
        JButton bRef = UI.btn("🔄 Rafraîchir", Theme.PRIMARY, Color.WHITE); UI.btnSize(bRef,140,36);
        bRef.addActionListener(e -> {
            mType.setRowCount(0); mTop.setRowCount(0); mRec.setRowCount(0);
            try{
                ResultSet r1=DatabaseConnection.getStatsParType();
                while(r1.next()) mType.addRow(new Object[]{r1.getString("Type"),r1.getInt("Nb"),
                    String.format("%,.0f",r1.getDouble("Total"))});
                int rk=1; ResultSet r2=DatabaseConnection.getTopClients(10);
                while(r2.next()) mTop.addRow(new Object[]{rk++,r2.getString("NomClient"),
                    r2.getInt("NbHabits"),String.format("%,.0f",r2.getDouble("TotalDepense"))});
                double[] tot2={0}; int[] nb2={0};
                ResultSet r3=DatabaseConnection.getRecettesParJour(30);
                while(r3.next()){ double rv=r3.getDouble("Total"); tot2[0]+=rv; nb2[0]++;
                    mRec.addRow(new Object[]{r3.getString("DateFacture"),r3.getInt("NbFactures"),
                        String.format("%,.0f",rv)});}
                double m2=nb2[0]>0?tot2[0]/nb2[0]:0;
                recTotLbl.setText("Total 30j : "+String.format("%,.0f",tot2[0])+
                    " FCFA   |   Moy/jour : "+String.format("%,.0f",m2)+" FCFA");
            } catch(SQLException ex){ err(ex.getMessage()); }
        });
        foot.add(bRef);

        JPanel center = new JPanel(new BorderLayout(0,12));
        center.setOpaque(false);
        center.add(row1, BorderLayout.NORTH);
        center.add(recCard, BorderLayout.CENTER);
        center.add(foot, BorderLayout.SOUTH);

        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // ═══════════════════════════════════════════════════════════════
    //  RAPPELS
    // ═══════════════════════════════════════════════════════════════
    private JPanel buildRappels() {
        JPanel p = new JPanel(new BorderLayout(10,10));
        p.setBackground(Theme.BG); p.setBorder(new EmptyBorder(18,18,18,18));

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

        String[] cols = {"ID","Client","Téléphone","Type","Libellé","Message","État"};
        modelRappels = new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        tableRappels = new JTable(modelRappels); UI.styleTable(tableRappels);

        JPanel rappCard = UI.card("📋  Rappels clients");
        JPanel rFoot = new JPanel(new FlowLayout(FlowLayout.LEFT,10,8)); rFoot.setOpaque(false);
        JButton bRef = UI.btn("🔄 Rafraîchir",   Theme.PRIMARY,Color.WHITE); UI.btnSize(bRef,140,36);
        JButton bClr = UI.btn("🗑️ Vider notifs", Theme.DANGER,Color.WHITE);  UI.btnSize(bClr,160,36);
        bRef.addActionListener(e->chargerRappels());
        bClr.addActionListener(e->NotificationManager.clear());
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
            c.add(UI.label("  ✅  Aucune notification.", UI.F_BODY, Theme.TEXT2));
        } else {
            for(NotificationManager.Notif n : list){
                Color col = "urgent".equals(n.type)?Theme.DANGER
                          : "succes".equals(n.type)?Theme.SUCCESS:Theme.INFO;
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
                txt.add(UI.label(n.titre,n.lue?UI.F_BODY:UI.F_LABEL,n.lue?Theme.TEXT2:Theme.TEXT),BorderLayout.NORTH);
                txt.add(UI.label(n.message,UI.F_SMALL,Theme.TEXT2),BorderLayout.CENTER);
                item.add(txt,BorderLayout.CENTER);
                item.add(UI.label(n.heure,UI.F_SMALL,Theme.TEXT_MUTED),BorderLayout.EAST);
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
                    SwingUtilities.invokeLater(()->{ chargerHabits(); chargerRappels(); chargerStats(); });
                } catch(SQLException ignored){}
            }
        },0,60_000);
    }

    // ─── THEME DIALOG ────────────────────────────────────────────
    private void showThemeDialog() {
        JDialog dlg = new JDialog(this,"🎨  Choisir un thème",true);
        dlg.setSize(380,320); dlg.setLocationRelativeTo(this); dlg.setResizable(false);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG_CARD); p.setBorder(new EmptyBorder(22,28,22,28));
        GridBagConstraints g = new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.weightx=1;
        g.gridx=0; g.gridy=0; g.insets=new Insets(0,0,8,0);
        p.add(UI.label("🎨  Personnaliser le thème",UI.F_SECTION,Theme.PRIMARY),g);
        g.gridy=1; g.insets=new Insets(0,0,16,0); p.add(UI.sep(),g);
        ButtonGroup bg = new ButtonGroup(); int row=2;
        for(Theme.ThemeType t : Theme.ThemeType.values()){
            JRadioButton rb = new JRadioButton(Theme.themeLabel(t));
            rb.setFont(UI.F_BODY); rb.setBackground(Theme.BG_CARD);
            rb.setSelected(Theme.current==t); bg.add(rb);
            g.gridy=row++; g.insets=new Insets(4,0,4,0); p.add(rb,g);
            rb.addActionListener(e->{ ThemeManager.applyAndSave(t); dlg.dispose(); });
        }
        dlg.setContentPane(p); dlg.setVisible(true);
    }

    private void doLogout() {
        if(autoCheckTimer!=null) autoCheckTimer.cancel();
        if(topBar!=null) topBar.stopClock();
        Session.clear(); dispose(); new LoginForm().setVisible(true);
    }

    // ─── CHARGEMENT ──────────────────────────────────────────────
    private void chargerTout() {
        chargerClients(); chargerHabits(); chargerEmployes();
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

    private void chargerHabits() {
        modelHabits.setRowCount(0);
        try{ remplirHabits(DatabaseConnection.getAllHabits(), modelHabits); }
        catch(SQLException ignored){}
    }

    private void remplirHabits(ResultSet rs, DefaultTableModel m) throws SQLException {
        while(rs.next()) m.addRow(new Object[]{
            rs.getInt("IdHabits"),rs.getString("NomClient"),
            rs.getString("TelephoneClient"),rs.getString("Type"),rs.getString("Libelle"),
            rs.getString("DateDepot"),String.format("%,.0f",rs.getDouble("Prix")),
            rs.getString("Etat"),
            rs.getString("DateSortie")!=null?rs.getString("DateSortie"):"—"});
    }

    private void chargerEmployes() {
        modelEmployes.setRowCount(0);
        try{
            ResultSet rs = DatabaseConnection.getAllEmployes();
            while(rs.next()) modelEmployes.addRow(new Object[]{
                rs.getInt("IdEmploye"),rs.getString("NomEmploye"),
                rs.getString("PrenomEmploye"),rs.getString("TelephoneEmploye"),
                rs.getString("Login")});
        } catch(SQLException ignored){}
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
                lblRecettesMois.setText(String.format("%,.0f",rs.getDouble("recettes_mois"))+" F");
                lblEnCours.setText(rs.getString("en_cours"));
                lblPrets.setText(rs.getString("prets"));
                lblASortir.setText(rs.getString("a_sortir"));
                lblClients.setText(rs.getString("total_clients"));
            }
            ResultSet rsE = DatabaseConnection.getAllEmployes();
            int nb=0; while(rsE.next()) nb++;
            if(lblEmployes!=null) lblEmployes.setText(String.valueOf(nb));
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

    private void clearEmp() {
        txtNom.setText(""); txtPrenom.setText(""); txtTel.setText("");
        txtLogin.setText(""); txtPassword.setText(""); selEmpId=-1;
        tableEmployes.clearSelection();
    }

    private void info(String m){ JOptionPane.showMessageDialog(this,m,"Info",JOptionPane.INFORMATION_MESSAGE); }
    private void warn(String m){ JOptionPane.showMessageDialog(this,m,"Attention",JOptionPane.WARNING_MESSAGE); }
    private void err(String m) { JOptionPane.showMessageDialog(this,"Erreur :\n"+m,"Erreur",JOptionPane.ERROR_MESSAGE); }
}
