package learningtimer.ui;

import learningtimer.data.DataStore;
import learningtimer.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;

/**
 * 学习统计面板 - 柱状图、饼图、汇总统计
 */
public class StatsPanel extends JPanel {

    private final DataStore dataStore;
    private JPanel chartPanel;
    private JComboBox<String> periodCombo;

    private static final DateTimeFormatter DATE_SHORT = DateTimeFormatter.ofPattern("MM/dd");
    private static final DateTimeFormatter DAY_OF_WEEK = DateTimeFormatter.ofPattern("E");
    private static final java.util.Locale ZH = java.util.Locale.CHINESE;

    public StatsPanel(DataStore dataStore) {
        this.dataStore = dataStore;
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BG_PANEL);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        buildUI();
    }

    private void buildUI() {
        // 顶部控制栏
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel title = new JLabel("学习统计");
        title.setFont(Theme.FONT_SUBTITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        periodCombo = new JComboBox<>(new String[]{"近7天", "近14天", "近30天"});
        periodCombo.setFont(Theme.FONT_BODY);
        periodCombo.setPreferredSize(new Dimension(110, 28));
        periodCombo.addActionListener(e -> refreshCharts());

        topBar.add(title, BorderLayout.WEST);
        topBar.add(periodCombo, BorderLayout.EAST);

        // 图表区域（自定义绘制）
        chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawCharts((Graphics2D) g, getWidth(), getHeight());
            }
        };
        chartPanel.setBackground(Theme.BG_CARD);
        chartPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        chartPanel.setPreferredSize(new Dimension(600, 420));

        add(topBar, BorderLayout.NORTH);
        add(chartPanel, BorderLayout.CENTER);
    }

    public void refreshCharts() {
        chartPanel.repaint();
    }

    private void drawCharts(Graphics2D g, int w, int h) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // 左半部分：柱状图
        int barChartW = (int)(w * 0.58);
        drawBarChart(g, 20, 20, barChartW - 30, h - 40);

        // 分隔线
        g.setColor(Theme.BORDER);
        g.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{4, 4}, 0));
        g.drawLine(barChartW + 5, 30, barChartW + 5, h - 30);

        // 右半部分：饼图 + 汇总
        int rightX = barChartW + 25;
        int rightW = w - rightX - 15;
        drawPieChart(g, rightX, 20, rightW, (int)(h * 0.62));
        drawSummaryBox(g, rightX, (int)(h * 0.62) + 10, rightW, h - (int)(h * 0.62) - 30);
    }

    // ── 柱状图 ──

    private void drawBarChart(Graphics2D g, int x, int y, int w, int h) {
        int days = periodCombo.getSelectedIndex() == 0 ? 7
                 : periodCombo.getSelectedIndex() == 1 ? 14 : 30;
        Map<LocalDate, Integer> data = dataStore.getDailySummary(days);

        // 标题
        g.setFont(Theme.FONT_BODY_BOLD);
        g.setColor(Theme.TEXT_PRIMARY);
        g.drawString("每日学习时长（分钟）", x + 10, y + 18);

        // 计算范围
        int maxVal = data.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        if (maxVal < 60) maxVal = 60;

        int chartLeft   = x + 50;
        int chartTop    = y + 35;
        int chartBottom = y + h - 40;
        int chartRight  = x + w - 15;
        int chartW      = chartRight - chartLeft;
        int chartH      = chartBottom - chartTop;

        // Y 轴
        g.setColor(Theme.TEXT_LIGHT);
        g.setStroke(new BasicStroke(1));
        g.drawLine(chartLeft, chartTop, chartLeft, chartBottom);
        g.drawLine(chartLeft, chartBottom, chartRight, chartBottom);

        // Y 轴刻度
        g.setFont(Theme.FONT_SMALL);
        int ySteps = 4;
        for (int i = 0; i <= ySteps; i++) {
            int val = maxVal * i / ySteps;
            int yy = chartBottom - chartH * i / ySteps;
            g.setColor(Theme.BORDER);
            g.drawLine(chartLeft, yy, chartRight, yy);
            g.setColor(Theme.TEXT_LIGHT);
            String label = val + "";
            FontMetrics fm = g.getFontMetrics();
            g.drawString(label, chartLeft - fm.stringWidth(label) - 6, yy + fm.getAscent() / 3);
        }

        // 柱状图
        int barCount = data.size();
        if (barCount == 0) return;
        int barGap = 4;
        int barW = Math.max(4, (chartW - barGap * (barCount + 1)) / barCount);

        int idx = 0;
        for (Map.Entry<LocalDate, Integer> entry : data.entrySet()) {
            int val = entry.getValue();
            int barH = (int)((double)val / maxVal * chartH);
            int bx = chartLeft + barGap + idx * (barW + barGap);
            int by = chartBottom - barH;

            // 渐变色
            Color barColor;
            if (val > maxVal * 0.7) barColor = Theme.ACCENT_RED;
            else if (val > maxVal * 0.35) barColor = Theme.ACCENT_GOLD;
            else if (val > 0) barColor = Theme.ACCENT_GREEN;
            else barColor = new Color(0xE0, 0xDD, 0xD5);

            GradientPaint gp = new GradientPaint(bx, by, barColor, bx, chartBottom, Theme.alpha(barColor, 60));
            g.setPaint(gp);
            g.fill(new RoundRectangle2D.Double(bx, by, barW, barH, 4, 4));

            // 数值标签
            if (val > 0) {
                g.setFont(Theme.FONT_SMALL);
                g.setColor(Theme.TEXT_PRIMARY);
                String num = val >= 60 ? (val / 60) + "h" + (val % 60 > 0 ? val % 60 + "m" : "") : val + "m";
                FontMetrics fm = g.getFontMetrics();
                int nx = bx + barW / 2 - fm.stringWidth(num) / 2;
                g.drawString(num, nx, by - 4);
            }

            // X 轴标签
            g.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g.setColor(Theme.TEXT_LIGHT);
            String dateLabel;
            if (days <= 14) {
                dateLabel = entry.getKey().getDayOfWeek().getDisplayName(TextStyle.SHORT, ZH);
            } else {
                dateLabel = entry.getKey().format(DATE_SHORT);
            }
            FontMetrics fm2 = g.getFontMetrics();
            int dx = bx + barW / 2 - fm2.stringWidth(dateLabel) / 2;
            g.drawString(dateLabel, dx, chartBottom + 14);

            idx++;
        }
    }

    // ── 饼图 ──

    private void drawPieChart(Graphics2D g, int x, int y, int w, int h) {
        Map<String, Integer> subjData = dataStore.getSubjectSummary();
        if (subjData.isEmpty()) {
            g.setFont(Theme.FONT_BODY);
            g.setColor(Theme.TEXT_LIGHT);
            g.drawString("暂无数据，快去打卡吧！", x + 20, y + h / 2);
            return;
        }

        // 标题
        g.setFont(Theme.FONT_BODY_BOLD);
        g.setColor(Theme.TEXT_PRIMARY);
        g.drawString("科目分布", x + 10, y + 18);

        int total = subjData.values().stream().mapToInt(Integer::intValue).sum();
        if (total == 0) return;

        int diameter = Math.min(w - 20, h - 40);
        int cx = x + (w - diameter) / 2;
        int cy = y + 30;
        int radius = diameter / 2;
        int pieCx = cx + radius;
        int pieCy = cy + radius;

        // 绘制扇区
        double angle = -Math.PI / 2; // 从12点方向开始
        int colorIdx = 0;
        int legendY = cy + diameter + 8;

        // 按值排序
        java.util.List<Map.Entry<String, Integer>> sorted = new java.util.ArrayList<>(subjData.entrySet());
        sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        for (Map.Entry<String, Integer> entry : sorted) {
            double extent = (double)entry.getValue() / total * 360;
            Color c = Theme.CHART_COLORS[colorIdx % Theme.CHART_COLORS.length];

            g.setColor(c);
            g.fill(new Arc2D.Double(cx, cy, diameter, diameter, Math.toDegrees(angle), extent, Arc2D.PIE));

            angle += Math.toRadians(extent);
            colorIdx++;
        }

        // 中心孔（甜甜圈效果）
        int innerDiam = (int)(diameter * 0.55);
        int innerX = pieCx - innerDiam / 2;
        int innerY = pieCy - innerDiam / 2;
        g.setColor(Theme.BG_CARD);
        g.fillOval(innerX, innerY, innerDiam, innerDiam);

        // 中心文字
        g.setFont(Theme.FONT_STATS_NUM);
        g.setColor(Theme.TEXT_PRIMARY);
        String totalStr;
        if (total >= 60) {
            totalStr = (total / 60) + "h";
        } else {
            totalStr = total + "m";
        }
        FontMetrics fm = g.getFontMetrics();
        g.drawString(totalStr, pieCx - fm.stringWidth(totalStr) / 2, pieCy + fm.getAscent() / 3);

        g.setFont(Theme.FONT_SMALL);
        g.setColor(Theme.TEXT_LIGHT);
        String sub = "总时长";
        fm = g.getFontMetrics();
        g.drawString(sub, pieCx - fm.stringWidth(sub) / 2, pieCy + fm.getAscent() / 3 + 16);

        // 图例
        colorIdx = 0;
        int legendCol1 = x + 10;
        int legendCol2 = x + w / 2 + 5;
        legendY = cy + diameter + 10;
        int lIdx = 0;
        for (Map.Entry<String, Integer> entry : sorted) {
            if (lIdx >= 6) break;
            Color c = Theme.CHART_COLORS[colorIdx % Theme.CHART_COLORS.length];
            int lx = lIdx < 3 ? legendCol1 : legendCol2;
            int ly = lIdx < 3 ? legendY + lIdx * 18 : legendY + (lIdx - 3) * 18;

            g.setColor(c);
            g.fillRect(lx, ly, 8, 8);
            g.setFont(Theme.FONT_SMALL);
            g.setColor(Theme.TEXT_SECONDARY);
            double pct = (double)entry.getValue() / total * 100;
            g.drawString(String.format("%s %.0f%%", entry.getKey(), pct), lx + 12, ly + 9);

            colorIdx++;
            lIdx++;
        }
    }

    // ── 汇总卡片 ──

    private void drawSummaryBox(Graphics2D g, int x, int y, int w, int h) {
        int total = dataStore.getTotalMinutes();
        int today = dataStore.getTodayMinutes();
        int streak = dataStore.getStreakDays();
        int records = dataStore.size();

        g.setColor(Theme.BG_CARD);

        // 4个小卡片
        int cardH = h - 10;
        int cardW = (w - 16) / 2;
        int gap = 8;

        drawMiniCard(g, x, y, cardW, cardH, "总计时长", formatTime(total), Theme.ACCENT_RED);
        drawMiniCard(g, x + cardW + gap, y, cardW, cardH, "今日学习", formatTime(today), Theme.ACCENT_GREEN);
        drawMiniCard(g, x, y + cardH + gap, cardW, cardH, "连续打卡", streak + "天", Theme.ACCENT_GOLD);
        drawMiniCard(g, x + cardW + gap, y + cardH + gap, cardW, cardH, "总记录数", records + "条", new Color(0x15, 0x65, 0xC0));
    }

    private void drawMiniCard(Graphics2D g, int x, int y, int w, int h, String label, String value, Color accent) {
        g.setColor(Theme.BG_CARD);
        g.fill(new RoundRectangle2D.Double(x, y, w, h, 10, 10));
        g.setColor(Theme.BORDER);
        g.draw(new RoundRectangle2D.Double(x, y, w, h, 10, 10));

        // 顶部彩色条
        g.setColor(accent);
        g.fill(new RoundRectangle2D.Double(x + 1, y + 1, w - 2, 4, 10, 10));

        // 值
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.setColor(Theme.TEXT_PRIMARY);
        FontMetrics fm = g.getFontMetrics();
        g.drawString(value, x + w / 2 - fm.stringWidth(value) / 2, y + h / 2 + 4);

        // 标签
        g.setFont(Theme.FONT_SMALL);
        g.setColor(Theme.TEXT_LIGHT);
        fm = g.getFontMetrics();
        g.drawString(label, x + w / 2 - fm.stringWidth(label) / 2, y + h / 2 - 12);
    }

    private String formatTime(int minutes) {
        if (minutes >= 60) {
            int h = minutes / 60;
            int m = minutes % 60;
            return m > 0 ? h + "h" + m + "m" : h + "h";
        }
        return minutes + "m";
    }
}
