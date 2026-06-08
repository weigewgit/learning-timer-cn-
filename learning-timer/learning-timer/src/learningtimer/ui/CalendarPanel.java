package learningtimer.ui;

import learningtimer.data.DataStore;
import learningtimer.model.StudyRecord;
import learningtimer.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 打卡日历面板 - 月度热力日历
 */
public class CalendarPanel extends JPanel {

    private final DataStore dataStore;
    private YearMonth currentMonth;
    private LocalDate selectedDate;
    private JLabel monthLabel;
    private JPanel gridPanel;
    private JTextArea dayDetailArea;

    private static final String[] WEEK_HEADERS = {"一", "二", "三", "四", "五", "六", "日"};
    private static final int CELL_SIZE = 56;
    private static final int CELL_GAP = 2;

    public CalendarPanel(DataStore dataStore) {
        this.dataStore = dataStore;
        this.currentMonth = YearMonth.now();
        this.selectedDate = LocalDate.now();
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG_PANEL);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        buildUI();
    }

    private void buildUI() {
        // 顶部导航
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setOpaque(false);

        JButton prevBtn = Theme.createStyledButton("  ◀ 上月  ", Theme.ACCENT_GOLD);
        JButton nextBtn = Theme.createStyledButton("  下月 ▶  ", Theme.ACCENT_GOLD);
        addHover(prevBtn, Theme.ACCENT_GOLD);
        addHover(nextBtn, Theme.ACCENT_GOLD);

        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(Theme.FONT_TITLE);
        monthLabel.setForeground(Theme.TEXT_PRIMARY);

        prevBtn.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            refreshCalendar();
        });
        nextBtn.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            refreshCalendar();
        });

        JButton todayBtn = Theme.createStyledButton("  今  日  ", Theme.ACCENT_RED);
        addHover(todayBtn, Theme.ACCENT_RED);
        todayBtn.addActionListener(e -> {
            currentMonth = YearMonth.now();
            selectedDate = LocalDate.now();
            refreshCalendar();
        });

        JPanel leftNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftNav.setOpaque(false);
        leftNav.add(prevBtn);

        JPanel rightNav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightNav.setOpaque(false);
        rightNav.add(todayBtn);
        rightNav.add(nextBtn);

        navBar.add(leftNav, BorderLayout.WEST);
        navBar.add(monthLabel, BorderLayout.CENTER);
        navBar.add(rightNav, BorderLayout.EAST);

        // 中间：日历网格 + 右侧详情
        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);

        gridPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawCalendarGrid((Graphics2D) g, getWidth(), getHeight());
            }
        };
        gridPanel.setBackground(Theme.BG_CARD);
        gridPanel.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        gridPanel.setPreferredSize(new Dimension(CELL_SIZE * 7 + CELL_GAP * 8 + 20, CELL_SIZE * 7 + CELL_GAP * 2 + 30));

        // 添加鼠标点击
        gridPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                LocalDate clicked = getDateAtPoint(e.getX(), e.getY());
                if (clicked != null) {
                    selectedDate = clicked;
                    refreshCalendar();
                }
            }
        });

        // 右侧详情
        JPanel detailPanel = new JPanel(new BorderLayout(0, 8));
        detailPanel.setOpaque(false);
        detailPanel.setPreferredSize(new Dimension(220, 200));

        JLabel detailTitle = new JLabel("当日详情");
        detailTitle.setFont(Theme.FONT_SUBTITLE);
        detailTitle.setForeground(Theme.TEXT_PRIMARY);

        dayDetailArea = new JTextArea();
        dayDetailArea.setEditable(false);
        dayDetailArea.setFont(Theme.FONT_BODY);
        dayDetailArea.setForeground(Theme.TEXT_PRIMARY);
        dayDetailArea.setBackground(Theme.BG_CARD);
        dayDetailArea.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        dayDetailArea.setLineWrap(true);
        dayDetailArea.setWrapStyleWord(true);

        JScrollPane detailScroll = new JScrollPane(dayDetailArea);
        detailScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        detailScroll.setPreferredSize(new Dimension(220, 300));

        // 统计小卡片
        JPanel miniStats = new JPanel(new GridLayout(2, 1, 4, 4));
        miniStats.setOpaque(false);

        JLabel monthStats = new JLabel();
        monthStats.setOpaque(true);
        monthStats.setBackground(Theme.BG_CARD);
        monthStats.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        monthStats.setFont(Theme.FONT_BODY);
        monthStats.setForeground(Theme.TEXT_SECONDARY);

        JLabel streakInfo = new JLabel();
        streakInfo.setOpaque(true);
        streakInfo.setBackground(Theme.BG_CARD);
        streakInfo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        streakInfo.setFont(Theme.FONT_BODY);
        streakInfo.setForeground(Theme.TEXT_SECONDARY);

        miniStats.add(monthStats);
        miniStats.add(streakInfo);

        detailPanel.add(detailTitle, BorderLayout.NORTH);
        detailPanel.add(detailScroll, BorderLayout.CENTER);
        detailPanel.add(miniStats, BorderLayout.SOUTH);

        body.add(gridPanel, BorderLayout.CENTER);
        body.add(detailPanel, BorderLayout.EAST);

        add(navBar, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);

        // 内部引用供刷新
        this.monthStats = monthStats;
        this.streakInfo = streakInfo;

        refreshCalendar();
    }

    private JLabel monthStats;
    private JLabel streakInfo;

    public void refreshCalendar() {
        monthLabel.setText(currentMonth.getMonth().getDisplayName(TextStyle.FULL, Locale.CHINESE)
            + "  " + currentMonth.getYear());
        updateDayDetail();
        updateMiniStats();
        gridPanel.repaint();
    }

    private void updateDayDetail() {
        List<StudyRecord> dayRecords = dataStore.getRecordsForDate(selectedDate);
        StringBuilder sb = new StringBuilder();
        sb.append(selectedDate.toString()).append("\n");
        sb.append(selectedDate.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.CHINESE)).append("\n\n");

        if (dayRecords.isEmpty()) {
            sb.append("当日暂无学习记录\n记得打卡哦~");
        } else {
            int totalMin = 0;
            for (StudyRecord r : dayRecords) {
                sb.append("• ").append(r.getSubject())
                  .append("  ").append(r.getDurationFormatted()).append("\n");
                if (!r.getNotes().isEmpty()) {
                    sb.append("  ").append(r.getNotes()).append("\n");
                }
                totalMin += r.getDurationMinutes();
            }
            sb.append("\n合计：").append(totalMin >= 60
                ? (totalMin / 60) + "小时" + (totalMin % 60 > 0 ? totalMin % 60 + "分" : "")
                : totalMin + "分钟");
        }
        dayDetailArea.setText(sb.toString());
        dayDetailArea.setCaretPosition(0);
    }

    private void updateMiniStats() {
        // 当月学习天数
        LocalDate firstDay = currentMonth.atDay(1);
        LocalDate lastDay  = currentMonth.atEndOfMonth();
        java.util.Set<LocalDate> studyDays = new java.util.HashSet<>();
        int monthMinutes = 0;
        for (StudyRecord r : dataStore.getRecords()) {
            if (!r.getDate().isBefore(firstDay) && !r.getDate().isAfter(lastDay)) {
                studyDays.add(r.getDate());
                monthMinutes += r.getDurationMinutes();
            }
        }
        int totalDays = (int)ChronoUnit.DAYS.between(firstDay, lastDay) + 1;
        int studiedDays = studyDays.size();

        monthStats.setText("<html>本月打卡 <b style='color:#8B2500;font-size:16px;'>"
            + studiedDays + "</b> / " + totalDays + " 天"
            + "<br>本月学习 <b style='color:#8B2500;'>" + formatTime(monthMinutes) + "</b></html>");

        int streak = dataStore.getStreakDays();
        streakInfo.setText("<html>连续打卡 <b style='color:#B8860B;font-size:16px;'>"
            + streak + "</b> 天 &nbsp;🔥</html>");
    }

    // ── 绘制日历网格 ──

    private void drawCalendarGrid(Graphics2D g, int w, int h) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int gridW = CELL_SIZE * 7 + CELL_GAP * 6;
        int startX = (w - gridW) / 2;
        int startY = 10;

        // 收集当月每天的学习分钟数
        Map<LocalDate, Integer> dailyMap = new java.util.HashMap<>();
        LocalDate firstDay = currentMonth.atDay(1);
        LocalDate lastDay  = currentMonth.atEndOfMonth();
        for (StudyRecord r : dataStore.getRecords()) {
            if (!r.getDate().isBefore(firstDay) && !r.getDate().isAfter(lastDay)) {
                dailyMap.merge(r.getDate(), r.getDurationMinutes(), Integer::sum);
            }
        }
        int maxMin = dailyMap.values().stream().mapToInt(Integer::intValue).max().orElse(1);

        LocalDate today = LocalDate.now();

        // 标题行（星期）
        g.setFont(Theme.FONT_BODY_BOLD);
        for (int col = 0; col < 7; col++) {
            int cx = startX + col * (CELL_SIZE + CELL_GAP);
            Color headerColor = (col >= 5) ? Theme.ACCENT_RED : Theme.TEXT_SECONDARY;
            g.setColor(headerColor);
            FontMetrics fm = g.getFontMetrics();
            int tw = fm.stringWidth(WEEK_HEADERS[col]);
            g.drawString(WEEK_HEADERS[col], cx + (CELL_SIZE - tw) / 2, startY + fm.getAscent());
        }

        int gridStartY = startY + 22;

        // 计算当月第一天是周几 (周一=0)
        int startDayOfWeek = firstDay.getDayOfWeek().getValue() - 1;

        // 绘制每一天
        LocalDate d = firstDay;
        int dayCount = 0;
        boolean monthDone = false;

        for (int row = 0; row < 6 && !monthDone; row++) {
            for (int col = 0; col < 7; col++) {
                int cx = startX + col * (CELL_SIZE + CELL_GAP);
                int cy = gridStartY + row * (CELL_SIZE + CELL_GAP);

                if (dayCount == 0 && col < startDayOfWeek) {
                    // 空白单元格（上月填充）
                    continue;
                }

                if (d.isAfter(lastDay)) {
                    monthDone = true;
                    break;
                }

                // 背景色
                int minutes = dailyMap.getOrDefault(d, 0);
                Color cellBg = getCellColor(minutes, maxMin);
                g.setColor(cellBg);
                g.fill(new RoundRectangle2D.Double(cx, cy, CELL_SIZE, CELL_SIZE, 8, 8));

                // 今天标记
                if (d.equals(today)) {
                    g.setColor(Theme.CALENDAR_TODAY);
                    g.setStroke(new BasicStroke(2.5f));
                    g.draw(new RoundRectangle2D.Double(cx, cy, CELL_SIZE, CELL_SIZE, 8, 8));
                    g.setStroke(new BasicStroke(1));
                }

                // 选中标记
                if (d.equals(selectedDate)) {
                    g.setColor(Theme.ACCENT_GOLD);
                    g.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10, new float[]{4, 3}, 0));
                    g.draw(new RoundRectangle2D.Double(cx + 2, cy + 2, CELL_SIZE - 4, CELL_SIZE - 4, 6, 6));
                    g.setStroke(new BasicStroke(1));
                }

                // 日期数字
                g.setFont(Theme.FONT_BODY);
                if (d.equals(today)) {
                    g.setColor(Theme.CALENDAR_TODAY);
                    g.setFont(Theme.FONT_BODY_BOLD);
                } else if (col >= 5) {
                    g.setColor(Theme.ACCENT_RED);
                } else {
                    g.setColor(Theme.TEXT_PRIMARY);
                }
                String dayStr = String.valueOf(d.getDayOfMonth());
                FontMetrics fm = g.getFontMetrics();
                g.drawString(dayStr, cx + 8, cy + fm.getAscent() + 4);

                // 学习时长小字
                if (minutes > 0) {
                    g.setFont(new Font("SansSerif", Font.PLAIN, 9));
                    g.setColor(Theme.alpha(Theme.TEXT_PRIMARY, 150));
                    String durStr = minutes >= 60 ? (minutes / 60) + "h" : minutes + "m";
                    int dw = g.getFontMetrics().stringWidth(durStr);
                    g.drawString(durStr, cx + CELL_SIZE - dw - 6, cy + CELL_SIZE - 6);
                }

                d = d.plusDays(1);
                dayCount++;
            }
        }
    }

    private Color getCellColor(int minutes, int maxMin) {
        if (minutes == 0) return new Color(0xF5, 0xF2, 0xEC);
        double ratio = (double)minutes / Math.max(maxMin, 1);
        if (ratio <= 0.25) return Theme.CALENDAR_STUDY_L1;
        if (ratio <= 0.50) return Theme.CALENDAR_STUDY_L2;
        if (ratio <= 0.75) return Theme.CALENDAR_STUDY_L3;
        return Theme.CALENDAR_STUDY_L4;
    }

    private LocalDate getDateAtPoint(int px, int py) {
        int gridW = CELL_SIZE * 7 + CELL_GAP * 6;
        int w = gridPanel.getWidth();
        int startX = (w - gridW) / 2;
        int startY = 10;
        int gridStartY = startY + 22;

        int col = (px - startX) / (CELL_SIZE + CELL_GAP);
        if (col < 0 || col > 6) return null;
        int row = (py - gridStartY) / (CELL_SIZE + CELL_GAP);
        if (row < 0 || row > 5) return null;

        LocalDate firstDay = currentMonth.atDay(1);
        int startDayOfWeek = firstDay.getDayOfWeek().getValue() - 1;
        int dayIndex = row * 7 + col - startDayOfWeek;
        if (dayIndex < 0) return null;
        LocalDate d = firstDay.plusDays(dayIndex);
        if (d.isAfter(currentMonth.atEndOfMonth())) return null;
        return d;
    }

    private String formatTime(int minutes) {
        if (minutes >= 60) {
            int h = minutes / 60;
            int m = minutes % 60;
            return m > 0 ? h + "h" + m + "m" : h + "h";
        }
        return minutes + "m";
    }

    private void addHover(JButton btn, Color base) {
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (btn.isEnabled()) btn.setBackground(Theme.brighten(base, 0.15f));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(base);
            }
        });
    }
}
