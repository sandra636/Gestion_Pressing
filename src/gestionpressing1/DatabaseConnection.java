/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gestionpressing1;
import java.sql.*;
import java.security.MessageDigest;
/**
 *
 * @author HP
 */
public class DatabaseConnection {
   private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "pressing";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
        + "?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8"
        + "&allowPublicKeyRetrieval=true&zeroDateTimeBehavior=CONVERT_TO_NULL";

    private static Connection connection = null;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL introuvable.", e);
            }
        }
        return connection;
    }

    /** Crée les tables si elles n'existent pas encore */
    public static void initialiserBD() {
        try {
            Connection c = getConnection();
            c.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS client (" +
                "  IdClient INT AUTO_INCREMENT PRIMARY KEY," +
                "  NomClient VARCHAR(100) NOT NULL," +
                "  TelephoneClient VARCHAR(20) NOT NULL" +
                ") ENGINE=InnoDB CHARACTER SET utf8mb4");
            c.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS employe (" +
                "  IdEmploye INT AUTO_INCREMENT PRIMARY KEY," +
                "  NomEmploye VARCHAR(100) NOT NULL," +
                "  PrenomEmploye VARCHAR(100) NOT NULL," +
                "  TelephoneEmploye VARCHAR(20)," +
                "  Login VARCHAR(50) NOT NULL UNIQUE," +
                "  Password VARCHAR(255) NOT NULL" +
                ") ENGINE=InnoDB CHARACTER SET utf8mb4");
            c.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS habits (" +
                "  IdHabits INT AUTO_INCREMENT PRIMARY KEY," +
                "  Type VARCHAR(50) NOT NULL," +
                "  Libelle VARCHAR(200) DEFAULT ''," +
                "  DateDepot DATE NOT NULL," +
                "  Etat VARCHAR(20) DEFAULT 'En cours'," +
                "  Prix DECIMAL(10,2) NOT NULL DEFAULT 0," +
                "  IdClient INT NOT NULL," +
                "  FOREIGN KEY (IdClient) REFERENCES client(IdClient) ON DELETE CASCADE" +
                ") ENGINE=InnoDB CHARACTER SET utf8mb4");
            c.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS sortie (" +
                "  IdSortie INT AUTO_INCREMENT PRIMARY KEY," +
                "  DateSortie DATE NOT NULL," +
                "  HeureSortie TIME NOT NULL," +
                "  IdHabits INT NOT NULL," +
                "  FOREIGN KEY (IdHabits) REFERENCES habits(IdHabits) ON DELETE CASCADE" +
                ") ENGINE=InnoDB CHARACTER SET utf8mb4");
            c.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS facture (" +
                "  IdFacture INT AUTO_INCREMENT PRIMARY KEY," +
                "  DateFacture DATE NOT NULL," +
                "  MontantTotal DECIMAL(10,2) NOT NULL DEFAULT 0," +
                "  IdHabits INT NOT NULL," +
                "  FOREIGN KEY (IdHabits) REFERENCES habits(IdHabits) ON DELETE CASCADE" +
                ") ENGINE=InnoDB CHARACTER SET utf8mb4");
            c.createStatement().executeUpdate(
                "CREATE TABLE IF NOT EXISTS rappel (" +
                "  IdRappel INT AUTO_INCREMENT PRIMARY KEY," +
                "  Message VARCHAR(500) NOT NULL," +
                "  Etat VARCHAR(50) DEFAULT 'En attente'," +
                "  IdHabits INT NOT NULL," +
                "  FOREIGN KEY (IdHabits) REFERENCES habits(IdHabits) ON DELETE CASCADE" +
                ") ENGINE=InnoDB CHARACTER SET utf8mb4");
            System.out.println("Base de donnees initialisee.");
        } catch (SQLException e) {
            System.err.println("Erreur init BD: " + e.getMessage());
        }
    }

    public static void closeConnection() {
        try { if (connection != null && !connection.isClosed()) connection.close(); }
        catch (SQLException ignored) {}
    }

    public static String[] authentifier(String login, String password) {
        if ("admin".equals(login) && "admin123".equals(password))
            return new String[]{"admin", "0", "Administrateur"};
        try {
            PreparedStatement ps = getConnection().prepareStatement(
                "SELECT IdEmploye, NomEmploye, PrenomEmploye FROM employe WHERE Login=? AND Password=?");
            ps.setString(1, login); ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new String[]{"employe",
                String.valueOf(rs.getInt("IdEmploye")),
                rs.getString("PrenomEmploye") + " " + rs.getString("NomEmploye")};
        } catch (SQLException e) { System.err.println("Erreur auth : " + e.getMessage()); }
        return null;
    }

    public static ResultSet getAllClients() throws SQLException {
        return getConnection().createStatement().executeQuery(
            "SELECT c.IdClient, c.NomClient, c.TelephoneClient, " +
            "COUNT(h.IdHabits) as NbHabits, COALESCE(SUM(h.Prix),0) as TotalPrix " +
            "FROM client c LEFT JOIN habits h ON c.IdClient=h.IdClient " +
            "GROUP BY c.IdClient ORDER BY c.NomClient");
    }

    public static ResultSet rechercherClients(String terme) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "SELECT c.IdClient, c.NomClient, c.TelephoneClient, " +
            "COUNT(h.IdHabits) as NbHabits, COALESCE(SUM(h.Prix),0) as TotalPrix " +
            "FROM client c LEFT JOIN habits h ON c.IdClient=h.IdClient " +
            "WHERE c.NomClient LIKE ? OR c.TelephoneClient LIKE ? " +
            "GROUP BY c.IdClient ORDER BY c.NomClient");
        String t = "%" + terme + "%"; ps.setString(1, t); ps.setString(2, t);
        return ps.executeQuery();
    }

    public static boolean ajouterClient(String nom, String tel) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "INSERT INTO client (NomClient, TelephoneClient) VALUES (?,?)");
        ps.setString(1, nom); ps.setString(2, tel); return ps.executeUpdate() > 0;
    }

    public static boolean modifierClient(int id, String nom, String tel) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "UPDATE client SET NomClient=?, TelephoneClient=? WHERE IdClient=?");
        ps.setString(1, nom); ps.setString(2, tel); ps.setInt(3, id);
        return ps.executeUpdate() > 0;
    }

    public static boolean supprimerClient(int id) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "DELETE FROM client WHERE IdClient=?");
        ps.setInt(1, id); return ps.executeUpdate() > 0;
    }

    public static ResultSet getHabitsParClient(int idClient) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "SELECT h.IdHabits, h.Type, h.Libelle, h.DateDepot, h.Etat, h.Prix, " +
            "s.DateSortie, s.HeureSortie, f.MontantTotal " +
            "FROM habits h LEFT JOIN sortie s ON h.IdHabits=s.IdHabits " +
            "LEFT JOIN facture f ON h.IdHabits=f.IdHabits " +
            "WHERE h.IdClient=? ORDER BY h.DateDepot DESC");
        ps.setInt(1, idClient); return ps.executeQuery();
    }

    public static int getDernierIdHabit() throws SQLException {
        ResultSet rs = getConnection().createStatement().executeQuery(
            "SELECT MAX(IdHabits) as id FROM habits");
        return rs.next() ? rs.getInt("id") : -1;
    }

    public static boolean ajouterHabit(String type, String libelle, String dateDepot,
                                        String etat, double prix, int idClient) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "INSERT INTO habits (Type,Libelle,DateDepot,Etat,Prix,IdClient) VALUES (?,?,?,?,?,?)",
            Statement.RETURN_GENERATED_KEYS);
        ps.setString(1, type); ps.setString(2, libelle); ps.setString(3, dateDepot);
        ps.setString(4, etat); ps.setDouble(5, prix); ps.setInt(6, idClient);
        int rows = ps.executeUpdate();
        if (rows > 0) {
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) { int id = keys.getInt(1);
                ajouterRappel("Votre habit sera prêt bientôt", "En attente", id);
                ajouterFacture(dateDepot, prix, id); }
        }
        return rows > 0;
    }

    public static boolean modifierEtatHabit(int id, String etat) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "UPDATE habits SET Etat=? WHERE IdHabits=?");
        ps.setString(1, etat); ps.setInt(2, id);
        boolean ok = ps.executeUpdate() > 0;
        if (ok && "Sorti".equals(etat)) {
            String now = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());
            String hr  = new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date());
            enregistrerSortie(now, hr, id);
            PreparedStatement ps2 = getConnection().prepareStatement(
                "UPDATE rappel SET Message=?, Etat='Envoyé' WHERE IdHabits=?");
            ps2.setString(1, "Habit retiré le " + now); ps2.setInt(2, id); ps2.executeUpdate();
        }
        return ok;
    }

    public static boolean modifierHabit(int id, String type, String lib,
                                         String etat, double prix) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "UPDATE habits SET Type=?,Libelle=?,Etat=?,Prix=? WHERE IdHabits=?");
        ps.setString(1,type); ps.setString(2,lib); ps.setString(3,etat);
        ps.setDouble(4,prix); ps.setInt(5,id); return ps.executeUpdate() > 0;
    }

    public static boolean supprimerHabit(int id) throws SQLException {
        String[] tables = {"rappel","facture","sortie","habits"};
        for (String t : tables)
            getConnection().createStatement().executeUpdate(
                "DELETE FROM " + t + " WHERE IdHabits=" + id);
        return true;
    }

    public static ResultSet getAllHabits() throws SQLException {
        return getConnection().createStatement().executeQuery(
            "SELECT h.IdHabits, c.NomClient, c.TelephoneClient, h.Type, h.Libelle, " +
            "h.DateDepot, h.Etat, h.Prix, s.DateSortie, s.HeureSortie " +
            "FROM habits h JOIN client c ON h.IdClient=c.IdClient " +
            "LEFT JOIN sortie s ON h.IdHabits=s.IdHabits ORDER BY h.DateDepot DESC");
    }

    public static ResultSet getHabitsFiltre(String etat) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "SELECT h.IdHabits, c.NomClient, c.TelephoneClient, h.Type, h.Libelle, " +
            "h.DateDepot, h.Etat, h.Prix, s.DateSortie, s.HeureSortie " +
            "FROM habits h JOIN client c ON h.IdClient=c.IdClient " +
            "LEFT JOIN sortie s ON h.IdHabits=s.IdHabits WHERE h.Etat=? ORDER BY h.DateDepot DESC");
        ps.setString(1, etat); return ps.executeQuery();
    }

    public static ResultSet rechercherHabits(String terme) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "SELECT h.IdHabits, c.NomClient, c.TelephoneClient, h.Type, h.Libelle, " +
            "h.DateDepot, h.Etat, h.Prix, s.DateSortie, s.HeureSortie " +
            "FROM habits h JOIN client c ON h.IdClient=c.IdClient " +
            "LEFT JOIN sortie s ON h.IdHabits=s.IdHabits " +
            "WHERE c.NomClient LIKE ? OR h.Type LIKE ? OR h.Libelle LIKE ? ORDER BY h.DateDepot DESC");
        String t = "%" + terme + "%";
        ps.setString(1,t); ps.setString(2,t); ps.setString(3,t); return ps.executeQuery();
    }

    public static boolean enregistrerSortie(String date, String heure, int id) throws SQLException {
        PreparedStatement chk = getConnection().prepareStatement(
            "SELECT IdSortie FROM sortie WHERE IdHabits=?");
        chk.setInt(1, id); if (chk.executeQuery().next()) return true;
        PreparedStatement ps = getConnection().prepareStatement(
            "INSERT INTO sortie (DateSortie,HeureSortie,IdHabits) VALUES (?,?,?)");
        ps.setString(1,date); ps.setString(2,heure); ps.setInt(3,id);
        return ps.executeUpdate() > 0;
    }

    public static boolean ajouterFacture(String date, double montant, int id) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "INSERT INTO facture (DateFacture,MontantTotal,IdHabits) VALUES (?,?,?)");
        ps.setString(1,date); ps.setDouble(2,montant); ps.setInt(3,id);
        return ps.executeUpdate() > 0;
    }

    public static ResultSet getFactures() throws SQLException {
        return getConnection().createStatement().executeQuery(
            "SELECT f.IdFacture, c.NomClient, h.Type, h.Libelle, " +
            "f.DateFacture, f.MontantTotal, h.Etat " +
            "FROM facture f JOIN habits h ON f.IdHabits=h.IdHabits " +
            "JOIN client c ON h.IdClient=c.IdClient ORDER BY f.DateFacture DESC");
    }

    public static ResultSet getFacturesPeriode(String debut, String fin) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "SELECT f.IdFacture, c.NomClient, h.Type, h.Libelle, " +
            "f.DateFacture, f.MontantTotal, h.Etat " +
            "FROM facture f JOIN habits h ON f.IdHabits=h.IdHabits " +
            "JOIN client c ON h.IdClient=c.IdClient " +
            "WHERE f.DateFacture BETWEEN ? AND ? ORDER BY f.DateFacture DESC");
        ps.setString(1,debut); ps.setString(2,fin); return ps.executeQuery();
    }

    public static boolean ajouterRappel(String msg, String etat, int id) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "INSERT INTO rappel (Message,Etat,IdHabits) VALUES (?,?,?)");
        ps.setString(1,msg); ps.setString(2,etat); ps.setInt(3,id);
        return ps.executeUpdate() > 0;
    }

    public static ResultSet getRappels() throws SQLException {
        return getConnection().createStatement().executeQuery(
            "SELECT r.IdRappel, c.NomClient, c.TelephoneClient, h.Type, h.Libelle, " +
            "r.Message, r.Etat FROM rappel r " +
            "JOIN habits h ON r.IdHabits=h.IdHabits " +
            "JOIN client c ON h.IdClient=c.IdClient ORDER BY r.IdRappel DESC");
    }

    public static ResultSet getAllEmployes() throws SQLException {
        return getConnection().createStatement().executeQuery(
            "SELECT * FROM employe ORDER BY NomEmploye");
    }

    public static boolean ajouterEmploye(String nom, String prenom, String tel,
                                          String login, String pass) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "INSERT INTO employe (NomEmploye,PrenomEmploye,TelephoneEmploye,Login,Password) VALUES (?,?,?,?,?)");
        ps.setString(1,nom); ps.setString(2,prenom); ps.setString(3,tel);
        ps.setString(4,login); ps.setString(5,pass); return ps.executeUpdate() > 0;
    }

    public static boolean modifierEmploye(int id, String nom, String prenom,
                                           String tel, String login) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "UPDATE employe SET NomEmploye=?,PrenomEmploye=?,TelephoneEmploye=?,Login=? WHERE IdEmploye=?");
        ps.setString(1,nom); ps.setString(2,prenom); ps.setString(3,tel);
        ps.setString(4,login); ps.setInt(5,id); return ps.executeUpdate() > 0;
    }

    public static boolean changerMotDePasse(int id, String pass) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "UPDATE employe SET Password=? WHERE IdEmploye=?");
        ps.setString(1,pass); ps.setInt(2,id); return ps.executeUpdate() > 0;
    }

    public static boolean supprimerEmploye(int id) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "DELETE FROM employe WHERE IdEmploye=?");
        ps.setInt(1,id); return ps.executeUpdate() > 0;
    }

    public static ResultSet getStatsDuJour() throws SQLException {
        return getConnection().createStatement().executeQuery(
            "SELECT " +
            "(SELECT COUNT(*) FROM habits WHERE DateDepot=CURDATE()) as depots_jour," +
            "(SELECT COUNT(*) FROM sortie  WHERE DateSortie=CURDATE()) as sorties_jour," +
            "(SELECT COALESCE(SUM(MontantTotal),0) FROM facture WHERE DateFacture=CURDATE()) as recettes_jour," +
            "(SELECT COUNT(*) FROM habits WHERE Etat='En cours') as en_cours," +
            "(SELECT COUNT(*) FROM habits WHERE Etat='Prêt') as prets," +
            "(SELECT COUNT(*) FROM habits WHERE Etat='À sortir') as a_sortir," +
            "(SELECT COUNT(*) FROM client) as total_clients," +
            "(SELECT COALESCE(SUM(MontantTotal),0) FROM facture " +
            " WHERE MONTH(DateFacture)=MONTH(CURDATE()) AND YEAR(DateFacture)=YEAR(CURDATE())) as recettes_mois");
    }

    public static ResultSet getRecettesParJour(int jours) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "SELECT DateFacture, SUM(MontantTotal) as Total, COUNT(*) as NbFactures " +
            "FROM facture WHERE DateFacture >= DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
            "GROUP BY DateFacture ORDER BY DateFacture");
        ps.setInt(1, jours); return ps.executeQuery();
    }

    public static ResultSet getTopClients(int limit) throws SQLException {
        PreparedStatement ps = getConnection().prepareStatement(
            "SELECT c.NomClient, COUNT(h.IdHabits) as NbHabits, " +
            "COALESCE(SUM(h.Prix),0) as TotalDepense " +
            "FROM client c JOIN habits h ON c.IdClient=h.IdClient " +
            "GROUP BY c.IdClient ORDER BY TotalDepense DESC LIMIT ?");
        ps.setInt(1, limit); return ps.executeQuery();
    }

    public static ResultSet getStatsParType() throws SQLException {
        return getConnection().createStatement().executeQuery(
            "SELECT Type, COUNT(*) as Nb, COALESCE(SUM(Prix),0) as Total " +
            "FROM habits GROUP BY Type ORDER BY Nb DESC");
    }

    public static ResultSet getHabitsASortir() throws SQLException {
        return getConnection().createStatement().executeQuery(
            "SELECT h.IdHabits, c.NomClient, h.Type, h.Libelle, " +
            "s.DateSortie, s.HeureSortie " +
            "FROM habits h JOIN client c ON h.IdClient=c.IdClient " +
            "LEFT JOIN sortie s ON h.IdHabits=s.IdHabits " +
            "WHERE h.Etat='Prêt' AND s.DateSortie IS NOT NULL " +
            "AND (s.DateSortie < CURDATE() OR " +
            "    (s.DateSortie=CURDATE() AND s.HeureSortie<=CURTIME()))");
    }
}
