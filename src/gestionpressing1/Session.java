/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gestionpressing1;

/**
 *
 * @author HP
 */
public class Session {
   public static String role       = "";
    public static int    idEmploye  = 0;
    public static String nomComplet = "";
    public static String login      = "";

    public static boolean isAdmin()   { return "admin".equals(role); }
    public static boolean isEmploye() { return "employe".equals(role); }

    public static void clear() {
        role = ""; idEmploye = 0; nomComplet = ""; login = "";
    }

    // ── Tarif fixe par type de vêtement (FCFA) ──────────────────
    public static final java.util.LinkedHashMap<String, Double> TARIFS;
    static {
        TARIFS = new java.util.LinkedHashMap<>();
        TARIFS.put("Chemise",  1500.0);
        TARIFS.put("Pantalon", 2000.0);
        TARIFS.put("Robe",     3000.0);
        TARIFS.put("Costume",  5000.0);
        TARIFS.put("Veste",    2500.0);
        TARIFS.put("Jupe",     1800.0);
        TARIFS.put("T-shirt",  1200.0);
        TARIFS.put("Manteau",  4000.0);
        TARIFS.put("Autre",    1000.0);
    }
}
