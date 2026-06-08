package learningtimer.ui;

import learningtimer.data.DataStore;
import learningtimer.model.StudyRecord;
import learningtimer.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 计时打卡面板 - 核心学习计时器
 */
public class TimerPanel extends JPanel {

    private final DataStore dataStore;
    private final Runnable onRecordAdded;

    // 计时状态
    private javax.swing.Timer swingTimer;
    private int elapsedSeconds = 0;
    private boolean running = false;
    private boolean paused = false;
    private LocalTime sessionStartTime;

    // UI
    private JLabel timerLabel;
    private JLabel statusLabel;
    private JComboBox<String> subjectCombo;
    private JTextArea notesArea;
    private JButton startBtn, pauseBtn, stopBtn;
    private JLabel todayLabel, streakLabel, totalLabel;
    private JLabel quoteLabel;

    // 常用科目
    private static final String[] DEFAULT_SUBJECTS = {
        "编程开发", "数学", "英语", "阅读", "写作",
        "算法", "数据库", "设计", "物理", "化学",
        "历史", "哲学", "音乐", "运动", "其他"
    };

    public TimerPanel(DataStore dataStore, Runnable onRecordAdded) {
        this.dataStore = dataStore;
        this.onRecordAdded = onRecordAdded;
        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG_PANEL);
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        add(buildTopStats(), BorderLayout.NORTH);
        add(buildTimerCenter(), BorderLayout.CENTER);
        add(buildInputPanel(), BorderLayout.SOUTH);

        refreshStats();
    }

    // ── 顶部统计卡片 ──

    private JPanel buildTopStats() {
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setOpaque(false);

        todayLabel  = createStatCard("今日学习", "0 分钟");
        streakLabel = createStatCard("连续打卡", "0 天");
        totalLabel  = createStatCard("总计学习", "0 分钟");

        row.add(wrapCard(todayLabel));
        row.add(wrapCard(streakLabel));
        row.add(wrapCard(totalLabel));
        return row;
    }

    private JLabel createStatCard(String title, String value) {
        JLabel label = new JLabel("<html><div style='text-align:center;'>"
            + "<span style='color:#8B735B;font-size:12px;'>" + title + "</span><br>"
            + "<span style='color:#2F1F0F;font-size:22px;font-weight:bold;'>" + value + "</span>"
            + "</div></html>");
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(Theme.BG_CARD);
        label.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        return label;
    }

    private JPanel wrapCard(JLabel label) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(label, BorderLayout.CENTER);
        return p;
    }

    // ── 中央计时区 ──

    private JPanel buildTimerCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);

        // 计时器显示
        JPanel timerBox = new JPanel(new BorderLayout());
        timerBox.setBackground(Theme.BG_TIMER);
        timerBox.setBorder(BorderFactory.createEmptyBorder(32, 32, 32, 32));

        timerLabel = new JLabel("00:00:00", SwingConstants.CENTER);
        timerLabel.setFont(Theme.FONT_TIMER);
        timerLabel.setForeground(Theme.ACCENT_GOLD);

        statusLabel = new JLabel("准备开始学习", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Serif", Font.ITALIC, 16));
        statusLabel.setForeground(new Color(0xAA, 0x99, 0x77));

        timerBox.add(timerLabel, BorderLayout.CENTER);
        timerBox.add(statusLabel, BorderLayout.SOUTH);

        // 按钮行
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 8));
        btnRow.setOpaque(false);

        startBtn = Theme.createStyledButton("  开始学习  ", Theme.BTN_START);
        pauseBtn = Theme.createStyledButton("  暂  停  ", Theme.BTN_PAUSE);
        stopBtn  = Theme.createStyledButton("  结束打卡  ", Theme.BTN_STOP);

        pauseBtn.setEnabled(false);
        stopBtn.setEnabled(false);

        startBtn.addActionListener(e -> startTimer());
        pauseBtn.addActionListener(e -> togglePause());
        stopBtn.addActionListener(e -> stopTimer());

        // 按钮悬停效果
        addHover(startBtn, Theme.BTN_START);
        addHover(pauseBtn, Theme.BTN_PAUSE);
        addHover(stopBtn, Theme.BTN_STOP);

        btnRow.add(startBtn);
        btnRow.add(pauseBtn);
        btnRow.add(stopBtn);

        // 名言
        quoteLabel = new JLabel(randomQuote(), SwingConstants.CENTER);
        quoteLabel.setFont(Theme.FONT_QUOTE);
        quoteLabel.setForeground(Theme.TEXT_LIGHT);

        center.add(timerBox, BorderLayout.CENTER);
        center.add(btnRow, BorderLayout.SOUTH);
        center.add(quoteLabel, BorderLayout.NORTH);

        return center;
    }

    // ── 底部输入区 ──

    private JPanel buildInputPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 8));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            "学习内容",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            Theme.FONT_BODY_BOLD,
            Theme.TEXT_PRIMARY
        ));

        // 科目选择
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        topRow.setOpaque(false);
        JLabel subjLabel = new JLabel("科目：");
        subjLabel.setFont(Theme.FONT_BODY);
        subjLabel.setForeground(Theme.TEXT_SECONDARY);
        subjectCombo = new JComboBox<>(DEFAULT_SUBJECTS);
        subjectCombo.setEditable(true);
        subjectCombo.setFont(Theme.FONT_BODY);
        subjectCombo.setPreferredSize(new Dimension(160, 28));
        topRow.add(subjLabel);
        topRow.add(subjectCombo);

        // 备注
        notesArea = new JTextArea(2, 30);
        notesArea.setFont(Theme.FONT_BODY);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        JScrollPane scroll = new JScrollPane(notesArea);
        scroll.setPreferredSize(new Dimension(100, 48));

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // ── 计时逻辑 ──

    private void startTimer() {
        if (!running) {
            // 全新开始
            elapsedSeconds = 0;
            sessionStartTime = LocalTime.now();
            running = true;
            paused = false;
            startBtn.setEnabled(false);
            pauseBtn.setEnabled(true);
            pauseBtn.setText("  暂  停  ");
            stopBtn.setEnabled(true);
            subjectCombo.setEnabled(false);
            statusLabel.setText("正在学习...");
            statusLabel.setForeground(Theme.ACCENT_GREEN);
            quoteLabel.setText(randomQuote());
            swingTimer = new javax.swing.Timer(1000, e -> tick());
            swingTimer.start();
        } else {
            // 继续（从暂停恢复）
            paused = false;
            startBtn.setEnabled(false);
            pauseBtn.setEnabled(true);
            pauseBtn.setText("  暂  停  ");
            stopBtn.setEnabled(true);
            statusLabel.setText("正在学习...");
            statusLabel.setForeground(Theme.ACCENT_GREEN);
            swingTimer.restart();
        }
    }

    private void togglePause() {
        if (!running) return;
        if (!paused) {
            // 暂停
            paused = true;
            swingTimer.stop();
            pauseBtn.setText("  继  续  ");
            startBtn.setEnabled(true);
            startBtn.setText("  继  续  ");
            statusLabel.setText("已暂停");
            statusLabel.setForeground(Theme.BTN_PAUSE);
        } else {
            // 恢复
            paused = false;
            swingTimer.restart();
            pauseBtn.setText("  暂  停  ");
            startBtn.setEnabled(false);
            statusLabel.setText("正在学习...");
            statusLabel.setForeground(Theme.ACCENT_GREEN);
        }
    }

    private void stopTimer() {
        if (!running) return;
        swingTimer.stop();
        running = false;
        paused = false;

        int minutes = Math.max(1, elapsedSeconds / 60); // 至少记录1分钟

        // 创建记录
        String subject = subjectCombo.getSelectedItem() != null
            ? subjectCombo.getSelectedItem().toString().trim() : "未分类";
        if (subject.isEmpty()) subject = "未分类";
        String notes = notesArea.getText().trim();

        StudyRecord record = new StudyRecord(
            LocalDate.now(), sessionStartTime, minutes, subject, notes
        );
        dataStore.addRecord(record);

        // 重置 UI
        elapsedSeconds = 0;
        timerLabel.setText("00:00:00");
        statusLabel.setText("准备开始学习");
        statusLabel.setForeground(new Color(0xAA, 0x99, 0x77));
        startBtn.setEnabled(true);
        startBtn.setText("  开始学习  ");
        pauseBtn.setEnabled(false);
        pauseBtn.setText("  暂  停  ");
        stopBtn.setEnabled(false);
        subjectCombo.setEnabled(true);
        notesArea.setText("");

        refreshStats();
        if (onRecordAdded != null) onRecordAdded.run();
    }

    private void tick() {
        elapsedSeconds++;
        int h = elapsedSeconds / 3600;
        int m = (elapsedSeconds % 3600) / 60;
        int s = elapsedSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d:%02d", h, m, s));

        // 每小时变换名言
        if (elapsedSeconds % 3600 == 0) {
            quoteLabel.setText(randomQuote());
        }
    }

    public void refreshStats() {
        int today = dataStore.getTodayMinutes();
        int streak = dataStore.getStreakDays();
        int total = dataStore.getTotalMinutes();

        todayLabel.setText(("<html><div style='text-align:center;'>"
            + "<span style='color:#8B735B;font-size:12px;'>今日学习</span><br>"
            + "<span style='color:#2F1F0F;font-size:22px;font-weight:bold;'>" + formatMinutes(today) + "</span>"
            + "</div></html>"));
        streakLabel.setText(("<html><div style='text-align:center;'>"
            + "<span style='color:#8B735B;font-size:12px;'>连续打卡</span><br>"
            + "<span style='color:#2F1F0F;font-size:22px;font-weight:bold;'>" + streak + " 天</span>"
            + "</div></html>"));
        totalLabel.setText(("<html><div style='text-align:center;'>"
            + "<span style='color:#8B735B;font-size:12px;'>总计学习</span><br>"
            + "<span style='color:#2F1F0F;font-size:22px;font-weight:bold;'>" + formatMinutes(total) + "</span>"
            + "</div></html>"));
    }

    // ── 工具 ──

    private String formatMinutes(int minutes) {
        int h = minutes / 60;
        int m = minutes % 60;
        if (h > 0 && m > 0) return h + "h " + m + "m";
        if (h > 0) return h + " 小时";
        return m + " 分钟";
    }

    private String randomQuote() {
        return Theme.QUOTES[(int)(Math.random() * Theme.QUOTES.length)];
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
