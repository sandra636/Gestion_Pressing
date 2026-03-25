/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package gestionpressing1;
import java.sql.Connection;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import util.Connexion;

/**
 *
 * @author style
 */
public class GestionPressing1 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
         Connection con = Connexion.getConnection();
        if (con != null) {
            System.out.println("Connexion réussie !");
        } else {
            System.out.println("Erreur de connexion !");
        }

    }
}
    

