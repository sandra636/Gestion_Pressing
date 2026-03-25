package gestionpressing1;

import java.util.*;

public class NotificationManager {

    public static class Notif {
        public int     id;
        public String  titre;
        public String  message;
        public String  heure;
        public String  type;   // "urgent" | "succes" | "info" | "warning"
        public boolean lue = false;

        public Notif(int id, String titre, String message, String type) {
            this.id      = id;
            this.titre   = titre;
            this.message = message;
            this.type    = type;
            this.heure   = new java.text.SimpleDateFormat("HH:mm").format(new java.util.Date());
        }
    }

    private static final List<Notif>   notifications = new ArrayList<>();
    private static final List<Runnable> listeners    = new ArrayList<>();
    private static int nextId = 1;

    public static void addListener(Runnable r)    { if (!listeners.contains(r)) listeners.add(r); }
    public static void removeListener(Runnable r) { listeners.remove(r); }

    private static void fire() {
        for (Runnable r : new ArrayList<>(listeners))
            javax.swing.SwingUtilities.invokeLater(r);
    }

    public static void add(String titre, String message, String type) {
        notifications.add(0, new Notif(nextId++, titre, message, type));
        fire();
    }

    public static int           getNonLues()         { int c=0; for(Notif n:notifications) if(!n.lue) c++; return c; }
    public static List<Notif>   getAll()             { return notifications; }
    public static void          marquerToutesLues()  { for(Notif n:notifications) n.lue=true; fire(); }
    public static void          clear()              { notifications.clear(); fire(); }
}
