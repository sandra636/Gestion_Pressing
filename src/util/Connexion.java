/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;
import java.sql.*;
/**
 *
 * @author HP
 */
public class Connexion {
     public static Connection getConnection() {
        try { return DriverManager.getConnection("jdbc:mysql://localhost:3306/pressing","root",""); }
        catch (Exception e) { e.printStackTrace(); return null; }
    }
}


