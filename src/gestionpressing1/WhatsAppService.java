package gestionpressing1;

import java.awt.Desktop;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Service WhatsApp via lien wa.me (AUCUN COMPTE - AUCUNE INSCRIPTION).
 * Ouvre simplement WhatsApp sur le PC avec le message pré-rempli.
 * L'employé clique juste sur "Envoyer" dans WhatsApp.
 */
public class WhatsAppService {

    public static final String NOM_PRESSING = "StandPressing";

    /**
     * Ouvre WhatsApp avec le message pré-rempli pour le client.
     * L'employé n'a qu'à appuyer sur "Envoyer".
     */
    public static boolean envoyer(String toNumber, String message) {
        try {
            String phone = formaterNumero(toNumber);
            if (phone == null) {
                ouvrirSansNumero(message);
                return true;
            }
            // Enlever le "+" pour wa.me
            phone = phone.replace("+", "");

            String encodedMsg = URLEncoder.encode(message, StandardCharsets.UTF_8.name());
            String url = "https://wa.me/" + phone + "?text=" + encodedMsg;

            Desktop.getDesktop().browse(new URI(url));
            return true;
        } catch (Exception e) {
            System.err.println("Erreur ouverture WhatsApp : " + e.getMessage());
            return false;
        }
    }

    /** Ouvre WhatsApp sans numéro (si numéro invalide) */
    private static void ouvrirSansNumero(String message) throws Exception {
        String encodedMsg = URLEncoder.encode(message, StandardCharsets.UTF_8.name());
        Desktop.getDesktop().browse(new URI("https://wa.me/?text=" + encodedMsg));
    }

    /**
     * Formate un numéro camerounais en format international.
     * "655123456" → "+237655123456"
     */
    public static String formaterNumero(String tel) {
        if (tel == null) return null;
        String n = tel.replaceAll("[\\s\\-\\.\\(\\)]", "");
        if (n.startsWith("+"))   return n;
        if (n.startsWith("237")) return "+" + n;
        if (n.startsWith("0") && n.length() == 10) return "+237" + n.substring(1);
        if (n.length() == 9)     return "+237" + n;
        return null;
    }

    /** Message quand l'habit est prêt */
    public static String messageHabitPret(String nomClient, String typeHabit, String libelle) {
        String detail = (libelle != null && !libelle.isEmpty()) ? " (" + libelle + ")" : "";
        return "Bonjour " + nomClient + ",\n\n"
             + "Votre " + typeHabit + detail + " est pret(e) au " + NOM_PRESSING + ".\n"
             + "Vous pouvez venir le recuperer des maintenant.\n\n"
             + "Merci de votre confiance !";
    }

    /** Message de rappel */
    public static String messageRappel(String nomClient, String typeHabit, int joursAttente) {
        return "Rappel - " + NOM_PRESSING + "\n\n"
             + "Bonjour " + nomClient + ",\n\n"
             + "Votre " + typeHabit + " vous attend depuis " + joursAttente + " jour(s).\n"
             + "Pensez a venir le recuperer.\n\nA bientot !";
    }
}
