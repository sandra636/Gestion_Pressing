package gestionpressing1;

import java.awt.*;

public class Theme {

    public enum ThemeType { OCEAN, DARK, PURPLE, EMERALD, SUNSET }
    public static ThemeType current = ThemeType.OCEAN;

    // ── Palette principale ────────────────────────────────────────
    public static Color PRIMARY, PRIMARY_DARK, PRIMARY_LIGHT,
                        ACCENT, ACCENT2,
                        BG, BG_CARD, BG_INPUT,
                        TEXT, TEXT2, TEXT_MUTED,
                        BORDER, BORDER_LIGHT,
                        SIDEBAR_BG, SIDEBAR_TEXT, SIDEBAR_ACTIVE,
                        HEADER_BG,
                        ROW_ODD, ROW_EVEN, ROW_HOVER,
                        SHADOW;

    // ── Sémantiques (fixes) ───────────────────────────────────────
    public static final Color SUCCESS  = new Color( 34, 197,  94);
    public static final Color WARNING  = new Color(245, 158,  11);
    public static final Color DANGER   = new Color(239,  68,  68);
    public static final Color INFO     = new Color( 59, 130, 246);
    public static final Color URGENT   = new Color(220,  38,  38);
    public static final Color NOTIF_RED= new Color(220,  38,  38);
    public static final Color ADMIN_ACC= new Color(139,  92, 246);

    static { apply(ThemeType.OCEAN); }

    public static void apply(ThemeType t) {
        current = t;
        switch (t) {
            case DARK:
                PRIMARY       = new Color( 99, 179, 237);
                PRIMARY_DARK  = new Color( 66, 153, 225);
                PRIMARY_LIGHT = new Color(190, 227, 248);
                ACCENT        = new Color( 72, 187, 120);
                ACCENT2       = new Color(246, 173,  85);
                BG            = new Color( 15,  23,  42);
                BG_CARD       = new Color( 30,  41,  59);
                BG_INPUT      = new Color( 51,  65,  85);
                TEXT          = new Color(226, 232, 240);
                TEXT2         = new Color(148, 163, 184);
                TEXT_MUTED    = new Color( 71,  85, 105);
                BORDER        = new Color( 51,  65,  85);
                BORDER_LIGHT  = new Color( 30,  41,  59);
                SIDEBAR_BG    = new Color(  8,  15,  30);
                SIDEBAR_TEXT  = new Color(148, 163, 184);
                SIDEBAR_ACTIVE= new Color( 99, 179, 237);
                HEADER_BG     = new Color( 15,  23,  42);
                ROW_ODD       = new Color( 30,  41,  59);
                ROW_EVEN      = new Color( 24,  32,  48);
                ROW_HOVER     = new Color( 44,  58,  80);
                SHADOW        = new Color(  0,   0,   0, 80);
                break;
            case PURPLE:
                PRIMARY       = new Color(139,  92, 246);
                PRIMARY_DARK  = new Color(109,  40, 217);
                PRIMARY_LIGHT = new Color(221, 214, 254);
                ACCENT        = new Color(244, 114, 182);
                ACCENT2       = new Color( 34, 211, 238);
                BG            = new Color(245, 243, 255);
                BG_CARD       = Color.WHITE;
                BG_INPUT      = new Color(250, 248, 255);
                TEXT          = new Color( 46,  16, 101);
                TEXT2         = new Color( 91,  33, 182);
                TEXT_MUTED    = new Color(167, 139, 250);
                BORDER        = new Color(221, 214, 254);
                BORDER_LIGHT  = new Color(237, 233, 254);
                SIDEBAR_BG    = new Color( 46,  16, 101);
                SIDEBAR_TEXT  = new Color(196, 181, 253);
                SIDEBAR_ACTIVE= new Color(244, 114, 182);
                HEADER_BG     = new Color( 76,  29, 149);
                ROW_ODD       = Color.WHITE;
                ROW_EVEN      = new Color(250, 245, 255);
                ROW_HOVER     = new Color(237, 233, 254);
                SHADOW        = new Color(109, 40, 217, 30);
                break;
            case EMERALD:
                PRIMARY       = new Color( 16, 185, 129);
                PRIMARY_DARK  = new Color(  5, 150, 105);
                PRIMARY_LIGHT = new Color(167, 243, 208);
                ACCENT        = new Color(245, 158,  11);
                ACCENT2       = new Color( 59, 130, 246);
                BG            = new Color(236, 253, 245);
                BG_CARD       = Color.WHITE;
                BG_INPUT      = new Color(243, 254, 250);
                TEXT          = new Color(  6,  78,  59);
                TEXT2         = new Color(  4, 120,  87);
                TEXT_MUTED    = new Color(110, 231, 183);
                BORDER        = new Color(167, 243, 208);
                BORDER_LIGHT  = new Color(209, 250, 229);
                SIDEBAR_BG    = new Color(  2,  44,  34);
                SIDEBAR_TEXT  = new Color(110, 231, 183);
                SIDEBAR_ACTIVE= new Color(245, 158,  11);
                HEADER_BG     = new Color(  5, 150, 105);
                ROW_ODD       = Color.WHITE;
                ROW_EVEN      = new Color(236, 253, 245);
                ROW_HOVER     = new Color(209, 250, 229);
                SHADOW        = new Color(5, 150, 105, 25);
                break;
            case SUNSET:
                PRIMARY       = new Color(249, 115,  22);
                PRIMARY_DARK  = new Color(234,  88,  12);
                PRIMARY_LIGHT = new Color(254, 215, 170);
                ACCENT        = new Color(239,  68,  68);
                ACCENT2       = new Color(168,  85, 247);
                BG            = new Color(255, 247, 237);
                BG_CARD       = Color.WHITE;
                BG_INPUT      = new Color(255, 251, 245);
                TEXT          = new Color( 67,  20,   7);
                TEXT2         = new Color(154,  52,  18);
                TEXT_MUTED    = new Color(253, 186, 116);
                BORDER        = new Color(254, 215, 170);
                BORDER_LIGHT  = new Color(255, 237, 213);
                SIDEBAR_BG    = new Color( 67,  20,   7);
                SIDEBAR_TEXT  = new Color(253, 186, 116);
                SIDEBAR_ACTIVE= new Color(249, 115,  22);
                HEADER_BG     = new Color(124,  45,  18);
                ROW_ODD       = Color.WHITE;
                ROW_EVEN      = new Color(255, 247, 237);
                ROW_HOVER     = new Color(255, 237, 213);
                SHADOW        = new Color(234, 88, 12, 25);
                break;
            default: // OCEAN
                PRIMARY       = new Color( 14,  98, 155);
                PRIMARY_DARK  = new Color(  8,  68, 110);
                PRIMARY_LIGHT = new Color(186, 230, 253);
                ACCENT        = new Color( 20, 184, 166);
                ACCENT2       = new Color(245, 158,  11);
                BG            = new Color(240, 249, 255);
                BG_CARD       = Color.WHITE;
                BG_INPUT      = new Color(248, 253, 255);
                TEXT          = new Color( 12,  42,  68);
                TEXT2         = new Color( 30,  80, 120);
                TEXT_MUTED    = new Color(125, 171, 206);
                BORDER        = new Color(186, 220, 246);
                BORDER_LIGHT  = new Color(224, 242, 254);
                SIDEBAR_BG    = new Color(  7,  46,  80);
                SIDEBAR_TEXT  = new Color(147, 197, 232);
                SIDEBAR_ACTIVE= new Color( 20, 184, 166);
                HEADER_BG     = new Color( 10,  62, 105);
                ROW_ODD       = Color.WHITE;
                ROW_EVEN      = new Color(240, 249, 255);
                ROW_HOVER     = new Color(186, 230, 253);
                SHADOW        = new Color(14, 98, 155, 20);
                break;
        }
    }

    public static Color etatColor(String etat) {
        if (etat == null) return TEXT_MUTED;
        switch (etat) {
            case "En cours": return WARNING;
            case "Prêt":     return SUCCESS;
            case "Sorti":    return TEXT_MUTED;
            case "À sortir": return URGENT;
            default:         return TEXT2;
        }
    }

    public static String etatIcon(String etat) {
        if (etat == null) return "●";
        switch (etat) {
            case "En cours": return "⏳";
            case "Prêt":     return "✅";
            case "Sorti":    return "📦";
            case "À sortir": return "⚠";
            default:         return "●";
        }
    }

    public static String themeLabel(ThemeType t) {
        switch (t) {
            case DARK:    return "🌙  Mode Sombre";
            case PURPLE:  return "💜  Thème Violet";
            case EMERALD: return "🌿  Thème Émeraude";
            case SUNSET:  return "🌅  Thème Coucher de Soleil";
            default:      return "🌊  Thème Océan";
        }
    }
}
