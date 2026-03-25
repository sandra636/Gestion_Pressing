/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gestionpressing1;
import java.awt.Desktop;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
/**
 *
 * @author HP
 */
public class RecuPDF {
   public static final String DOSSIER_RECUS = System.getProperty("user.home") + File.separator + "PressManagerPro_Recus";

    /**
     * Génère un reçu HTML imprimable pour un habit.
     *
     * @param idHabit       identifiant de l'habit
     * @param nomClient     nom du client
     * @param telephone     téléphone du client
     * @param typeHabit     type de vêtement
     * @param libelle       description
     * @param dateDepot     date de dépôt
     * @param etat          état actuel
     * @param prix          prix en FCFA
     * @param nomEmploye    nom de l'employé qui établit le reçu
     * @return chemin du fichier généré, ou null si erreur
     */
    public static String genererRecu(int idHabit, String nomClient, String telephone,
                                      String typeHabit, String libelle, String dateDepot,
                                      String etat, double prix, String nomEmploye) {
        // Créer le dossier si nécessaire
        File dossier = new File(DOSSIER_RECUS);
        if (!dossier.exists()) dossier.mkdirs();

        String dateAujourd = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        String heureAujourd = new SimpleDateFormat("HH:mm").format(new Date());
        String nomFichier = "Recu_" + idHabit + "_" + nomClient.replaceAll("\\s+","_")
                          + "_" + new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date()) + ".html";
        String cheminFichier = DOSSIER_RECUS + File.separator + nomFichier;

        String prixFormate = String.format("%,.0f", prix);
        String libelleAffiche = (libelle != null && !libelle.isEmpty()) ? libelle : "—";

        // Badge couleur selon état
        String badgeColor = "#f59e0b";
        if ("Prêt".equals(etat))     badgeColor = "#10b981";
        if ("Sorti".equals(etat))    badgeColor = "#6b7280";
        if ("À sortir".equals(etat)) badgeColor = "#ef4444";

        String html = "<!DOCTYPE html><html lang='fr'><head><meta charset='UTF-8'>"
            + "<title>Reçu #" + idHabit + " — " + WhatsAppService.NOM_PRESSING + "</title>"
            + "<style>"
            + "* { margin:0; padding:0; box-sizing:border-box; }"
            + "body { font-family: 'Segoe UI', Arial, sans-serif; background:#f0f4f8; "
            + "       display:flex; justify-content:center; padding:30px; }"
            + ".page { background:white; width:420px; border-radius:12px; "
            + "        box-shadow:0 4px 24px rgba(0,0,0,0.12); overflow:hidden; }"
            + ".header { background:linear-gradient(135deg,#1e3a5f,#2563eb); "
            + "          padding:28px 28px 22px; color:white; text-align:center; }"
            + ".header h1 { font-size:22px; font-weight:700; letter-spacing:1px; }"
            + ".header p  { font-size:12px; opacity:0.8; margin-top:4px; }"
            + ".recu-id { background:rgba(255,255,255,0.15); border-radius:20px; "
            + "           display:inline-block; padding:4px 16px; margin-top:10px; "
            + "           font-size:13px; font-weight:600; }"
            + ".body { padding:24px 28px; }"
            + ".section-title { font-size:11px; text-transform:uppercase; letter-spacing:1px; "
            + "                 color:#64748b; margin-bottom:10px; margin-top:20px; }"
            + ".info-grid { display:grid; grid-template-columns:1fr 1fr; gap:10px; }"
            + ".info-item { background:#f8fafc; border-radius:8px; padding:12px 14px; "
            + "             border-left:3px solid #2563eb; }"
            + ".info-item.full { grid-column:1/-1; }"
            + ".info-label { font-size:10px; color:#94a3b8; text-transform:uppercase; "
            + "              letter-spacing:0.5px; margin-bottom:3px; }"
            + ".info-value { font-size:14px; color:#1e293b; font-weight:600; }"
            + ".badge { display:inline-block; background:" + badgeColor + "; color:white; "
            + "         border-radius:20px; padding:3px 12px; font-size:12px; font-weight:600; }"
            + ".prix-box { background:linear-gradient(135deg,#10b981,#059669); border-radius:10px; "
            + "            padding:18px 24px; margin-top:20px; display:flex; "
            + "            justify-content:space-between; align-items:center; color:white; }"
            + ".prix-box .label { font-size:13px; opacity:0.9; }"
            + ".prix-box .montant { font-size:26px; font-weight:800; }"
            + ".footer { background:#f8fafc; padding:16px 28px; border-top:1px solid #e2e8f0; "
            + "          font-size:11px; color:#94a3b8; display:flex; "
            + "          justify-content:space-between; align-items:center; }"
            + ".merci { text-align:center; padding:16px; font-size:13px; color:#64748b; "
            + "         font-style:italic; }"
            + ".divider { height:1px; background:#e2e8f0; margin:16px 0; }"
            + "@media print {"
            + "  body { background:white; padding:0; }"
            + "  .page { box-shadow:none; border-radius:0; width:100%; }"
            + "  .no-print { display:none; }"
            + "}"
            + "</style></head><body>"
            + "<div class='page'>"

            // En-tête
            + "<div class='header'>"
            + "  <div style='font-size:32px;margin-bottom:6px'>👔</div>"
            + "  <h1>" + WhatsAppService.NOM_PRESSING + "</h1>"
            + "  <p>Reçu de dépôt d'habit</p>"
            + "  <div class='recu-id'>Reçu #" + idHabit + "</div>"
            + "</div>"

            // Corps
            + "<div class='body'>"
            + "  <div class='section-title'>Informations client</div>"
            + "  <div class='info-grid'>"
            + "    <div class='info-item full'>"
            + "      <div class='info-label'>Nom complet</div>"
            + "      <div class='info-value'>" + nomClient + "</div>"
            + "    </div>"
            + "    <div class='info-item'>"
            + "      <div class='info-label'>Téléphone</div>"
            + "      <div class='info-value'>" + telephone + "</div>"
            + "    </div>"
            + "    <div class='info-item'>"
            + "      <div class='info-label'>Date dépôt</div>"
            + "      <div class='info-value'>" + dateDepot + "</div>"
            + "    </div>"
            + "  </div>"

            + "  <div class='divider'></div>"
            + "  <div class='section-title'>Détail de l'habit</div>"
            + "  <div class='info-grid'>"
            + "    <div class='info-item'>"
            + "      <div class='info-label'>Type</div>"
            + "      <div class='info-value'>" + typeHabit + "</div>"
            + "    </div>"
            + "    <div class='info-item'>"
            + "      <div class='info-label'>État</div>"
            + "      <div class='info-value'><span class='badge'>" + etat + "</span></div>"
            + "    </div>"
            + "    <div class='info-item full'>"
            + "      <div class='info-label'>Description</div>"
            + "      <div class='info-value'>" + libelleAffiche + "</div>"
            + "    </div>"
            + "  </div>"

            + "  <div class='prix-box'>"
            + "    <span class='label'>💰 Montant à payer</span>"
            + "    <span class='montant'>" + prixFormate + " FCFA</span>"
            + "  </div>"
            + "</div>"

            // Pied de page
            + "<div class='merci'>Merci de votre confiance ! Conservez ce reçu.</div>"
            + "<div class='footer'>"
            + "  <span>Établi par : <b>" + nomEmploye + "</b></span>"
            + "  <span>" + dateAujourd + " à " + heureAujourd + "</span>"
            + "</div>"

            // Bouton imprimer (masqué à l'impression)
            + "<div class='no-print' style='text-align:center;padding:14px;background:#f8fafc;border-top:1px solid #e2e8f0'>"
            + "  <button onclick='window.print()' style='background:#2563eb;color:white;"
            + "  border:none;border-radius:8px;padding:10px 28px;font-size:14px;"
            + "  font-weight:600;cursor:pointer;'>🖨️  Imprimer / Sauvegarder en PDF</button>"
            + "</div>"

            + "</div></body></html>";

        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(cheminFichier), "UTF-8"))) {
            pw.print(html);
            return cheminFichier;
        } catch (Exception e) {
            System.err.println("Erreur génération reçu : " + e.getMessage());
            return null;
        }
    }

    /** Ouvre le reçu dans le navigateur par défaut */
    public static void ouvrirRecu(String cheminFichier) {
        try {
            Desktop.getDesktop().browse(new File(cheminFichier).toURI());
        } catch (Exception e) {
            System.err.println("Impossible d'ouvrir le navigateur : " + e.getMessage());
        }
    }
}
