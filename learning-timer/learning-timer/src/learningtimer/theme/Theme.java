package learningtimer.theme;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

/**
 * 书香主题 - 配色、字体、全局样式
 */
public class Theme {

    // ── 背景色 ──
    public static final Color BG_PRIMARY   = new Color(0xFF, 0xF8, 0xE7);
    public static final Color BG_PANEL     = new Color(0xFF, 0xFD, 0xF5);
    public static final Color BG_CARD      = new Color(0xFF, 0xFF, 0xFF);
    public static final Color BG_TIMER     = new Color(0x1E, 0x15, 0x0C);

    // ── 强调色 ──
    public static final Color ACCENT_RED   = new Color(0x8B, 0x25, 0x00);
    public static final Color ACCENT_GOLD  = new Color(0xB8, 0x86, 0x0B);
    public static final Color ACCENT_GREEN = new Color(0x2E, 0x7D, 0x32);

    // ── 文字色 ──
    public static final Color TEXT_PRIMARY   = new Color(0x2F, 0x1F, 0x0F);
    public static final Color TEXT_SECONDARY = new Color(0x5C, 0x3D, 0x2E);
    public static final Color TEXT_LIGHT     = new Color(0x8B, 0x73, 0x5B);

    // ── 边框 ──
    public static final Color BORDER = new Color(0xD4, 0xC5, 0xA0);

    // ── 按钮色 ──
    public static final Color BTN_START  = new Color(0x2E, 0x7D, 0x32);
    public static final Color BTN_PAUSE  = new Color(0xE6, 0x8A, 0x00);
    public static final Color BTN_STOP   = new Color(0xC6, 0x28, 0x28);
    public static final Color BTN_DANGER = new Color(0xB7, 0x1C, 0x1C);

    // ── 日历 ──
    public static final Color CALENDAR_TODAY    = new Color(0x8B, 0x25, 0x00);
    public static final Color CALENDAR_STUDY_L0 = new Color(0xE8, 0xF5, 0xE9);
    public static final Color CALENDAR_STUDY_L1 = new Color(0xC8, 0xE6, 0xC9);
    public static final Color CALENDAR_STUDY_L2 = new Color(0xA5, 0xD6, 0xA7);
    public static final Color CALENDAR_STUDY_L3 = new Color(0x66, 0xBB, 0x6A);
    public static final Color CALENDAR_STUDY_L4 = new Color(0x2E, 0x7D, 0x32);

    // ── 图表 ──
    public static final Color[] CHART_COLORS = {
        new Color(0x8B, 0x25, 0x00),
        new Color(0xB8, 0x86, 0x0B),
        new Color(0x2E, 0x7D, 0x32),
        new Color(0x15, 0x65, 0xC0),
        new Color(0x6A, 0x1B, 0x9A),
        new Color(0xE6, 0x51, 0x00),
        new Color(0x00, 0x83, 0x8A),
        new Color(0xC6, 0x28, 0x28),
    };

    // ── 字体 ──
    public static final Font FONT_TITLE    = new Font("Serif", Font.BOLD, 28);
    public static final Font FONT_SUBTITLE = new Font("Serif", Font.BOLD, 18);
    public static final Font FONT_BODY     = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_SMALL    = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_TIMER    = new Font("Monospaced", Font.BOLD, 72);
    public static final Font FONT_QUOTE    = new Font("Serif", Font.ITALIC, 16);
    public static final Font FONT_STATS_NUM = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_STATS_LABEL = new Font("SansSerif", Font.PLAIN, 13);

    // ── 励志名言库 ──
    public static final String[] QUOTES = {
        "书山有路勤为径，学海无涯苦作舟。",
        "业精于勤，荒于嬉；行成于思，毁于随。",
        "学而不思则罔，思而不学则殆。",
        "温故而知新，可以为师矣。",
        "宝剑锋从磨砺出，梅花香自苦寒来。",
        "黑发不知勤学早，白首方悔读书迟。",
        "三更灯火五更鸡，正是男儿读书时。",
        "路漫漫其修远兮，吾将上下而求索。",
        "博学之，审问之，慎思之，明辨之，笃行之。",
        "千里之行，始于足下。",
        "学如逆水行舟，不进则退。",
        "锲而不舍，金石可镂。",
    };

    // ── 工具方法 ──

    /** 创建统一样式的按钮 */
    public static JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BODY_BOLD);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(darken(bg, 0.2f), 1),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        // hover effect via mouse listener 在各处按需添加
        return btn;
    }

    /** 创建带圆角和阴影的卡片面板 */
    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)
        ));
        return card;
    }

    /** 颜色加深 */
    public static Color darken(Color c, float factor) {
        return new Color(
            Math.max(0, (int)(c.getRed()   * (1 - factor))),
            Math.max(0, (int)(c.getGreen() * (1 - factor))),
            Math.max(0, (int)(c.getBlue()  * (1 - factor)))
        );
    }

    /** 颜色变亮 */
    public static Color brighten(Color c, float factor) {
        return new Color(
            Math.min(255, (int)(c.getRed()   + (255 - c.getRed())   * factor)),
            Math.min(255, (int)(c.getGreen() + (255 - c.getGreen()) * factor)),
            Math.min(255, (int)(c.getBlue()  + (255 - c.getBlue())  * factor))
        );
    }

    /** 透明度 */
    public static Color alpha(Color c, int alpha) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
    }

    /** 应用全局 Swing 样式 */
    public static void applyGlobalStyle() {
        UIManager.put("Panel.background", BG_PANEL);
        UIManager.put("OptionPane.background", BG_PANEL);
        UIManager.put("TabbedPane.background", BG_PANEL);
        UIManager.put("Table.background", BG_CARD);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.background", ACCENT_RED);
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("TableHeader.font", FONT_BODY_BOLD);
        UIManager.put("ScrollPane.background", BG_PANEL);
    }
}
