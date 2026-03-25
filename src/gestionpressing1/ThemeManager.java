package gestionpressing1;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;
import java.awt.Window;

public class ThemeManager {

    private static final String CFG =
        System.getProperty("user.home") + File.separator + ".pressmanagerpro.properties";

  private static final java.util.List<java.awt.Window> windows = new java.util.ArrayList<>();

    public static void register(Window w)   { if (!windows.contains(w)) windows.add(w); }
    public static void unregister(Window w) { windows.remove(w); }

    public static void loadSavedTheme() {
        java.util.Properties p = new java.util.Properties();
        File f = new File(CFG);
        if (f.exists()) {
            try (FileInputStream fis = new FileInputStream(f)) {
                p.load(fis);
                String saved = p.getProperty("theme", "OCEAN");
                try { Theme.apply(Theme.ThemeType.valueOf(saved)); return; }
                catch (IllegalArgumentException ignored) {}
            } catch (IOException ignored) {}
        }
        Theme.apply(Theme.ThemeType.OCEAN);
    }

    public static void saveTheme(Theme.ThemeType type) {
        java.util.Properties p = new java.util.Properties();
        p.setProperty("theme", type.name());
        try (FileOutputStream fos = new FileOutputStream(CFG)) {
            p.store(fos, "PressManager Pro");
        } catch (IOException ignored) {}
    }

    public static void applyAndSave(Theme.ThemeType type) {
        Theme.apply(type);
        saveTheme(type);
        for (Window w : new ArrayList<>(windows)) {
            if (w != null && w.isDisplayable()) {
                SwingUtilities.invokeLater(() -> { repaintAll(w); w.revalidate(); w.repaint(); });
            }
        }
    }

    public static void repaintAll(Component c) {
        if (c == null) return;
        if (c instanceof JTable) {
            JTable t = (JTable) c;
            t.setBackground(Theme.BG_CARD);
            t.setForeground(Theme.TEXT);
            t.setGridColor(Theme.BORDER);
            t.getTableHeader().setBackground(Theme.PRIMARY);
            t.getTableHeader().setForeground(Color.WHITE);
        }
        if (c instanceof JTextField || c instanceof JPasswordField) {
            c.setBackground(Theme.BG_INPUT); c.setForeground(Theme.TEXT);
        }
        if (c instanceof JComboBox) {
            c.setBackground(Theme.BG_INPUT); c.setForeground(Theme.TEXT);
        }
        if (c instanceof JScrollPane)
            ((JScrollPane)c).getViewport().setBackground(Theme.BG_CARD);
        c.repaint();
        if (c instanceof Container)
            for (Component ch : ((Container)c).getComponents()) repaintAll(ch);
    }
}
