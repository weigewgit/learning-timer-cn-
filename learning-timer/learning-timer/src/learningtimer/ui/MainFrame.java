package learningtimer.ui;

import learningtimer.data.DataStore;
import learningtimer.theme.Theme;

import javax.swing.*;
import java.awt.*;

/**
 * 主窗口 - 整合所有面板
 */
public class MainFrame extends JFrame {

    private final DataStore dataStore;
    private JTabbedPane tabbedPane;
    private TimerPanel timerPanel;
    private HistoryPanel historyPanel;
    private StatsPanel statsPanel;
    private CalendarPanel calendarPanel;

    public MainFrame() {
        this.dataStore = new DataStore();
        Theme.applyGlobalStyle();

        setTitle("勤学打卡器 — Learning Timer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 700);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);

        buildHeader();
        buildTabs();
        buildStatusBar();

        // 窗口图标（使用 Unicode 书卷符号作为系统标题）
        setIconImage(createAppIcon());
    }

    private Image createAppIcon() {
        // 用 Java2D 画一个简易图标
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(32, 32,
            java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Theme.ACCENT_RED);
        g.fillOval(2, 2, 28, 28);
        g.setColor(Theme.ACCENT_GOLD);
        g.setFont(new Font("Serif", Font.BOLD, 18));
        g.drawString("勤", 7, 23);
        g.dispose();
        return img;
    }

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.ACCENT_RED);
        header.setBorder(BorderFactory.createEmptyBorder(16, 28, 16, 28));

        // 标题
        JLabel titleLabel = new JLabel("📖 勤学打卡器");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 26));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("业精于勤，荒于嬉");
        subtitleLabel.setFont(new Font("Serif", Font.ITALIC, 14));
        subtitleLabel.setForeground(new Color(0xFF, 0xDD, 0xBB));

        JPanel titleGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        titleGroup.setOpaque(false);
        titleGroup.add(titleLabel);
        titleGroup.add(subtitleLabel);

        // 右侧总统计
        JLabel totalTimeLabel = new JLabel();
        totalTimeLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        totalTimeLabel.setForeground(new Color(0xFF, 0xEE, 0xDD));
        updateTotalLabel(totalTimeLabel);

        header.add(titleGroup, BorderLayout.WEST);
        header.add(totalTimeLabel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // 定期刷新总计时
        this.totalTimeLabel = totalTimeLabel;
    }

    private JLabel totalTimeLabel;

    private void updateTotalLabel(JLabel label) {
        int total = dataStore.getTotalMinutes();
        int h = total / 60;
        int m = total % 60;
        label.setText("总计学习: " + h + " 小时 " + m + " 分钟");
    }

    private void buildTabs() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(Theme.FONT_BODY_BOLD);
        tabbedPane.setBackground(Theme.BG_PANEL);
        tabbedPane.setForeground(Theme.TEXT_PRIMARY);

        Runnable refreshAll = () -> {
            timerPanel.refreshStats();
            historyPanel.refreshTable();
            statsPanel.refreshCharts();
            calendarPanel.refreshCalendar();
            updateTotalLabel(totalTimeLabel);
        };

        timerPanel    = new TimerPanel(dataStore, refreshAll);
        historyPanel  = new HistoryPanel(dataStore, refreshAll);
        statsPanel    = new StatsPanel(dataStore);
        calendarPanel = new CalendarPanel(dataStore);

        tabbedPane.addTab("  学习打卡  ", timerPanel);
        tabbedPane.addTab("  学习记录  ", historyPanel);
        tabbedPane.addTab("  学习统计  ", statsPanel);
        tabbedPane.addTab("  打卡日历  ", calendarPanel);

        // 自定义 Tab 样式
        tabbedPane.setTabPlacement(JTabbedPane.TOP);
        add(tabbedPane, BorderLayout.CENTER);
    }

    private void buildStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(Theme.ACCENT_RED.darker());
        statusBar.setBorder(BorderFactory.createEmptyBorder(6, 20, 6, 20));

        JLabel statusLabel = new JLabel("数据自动保存至: ~/.learning-timer/records.dat");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(new Color(0xFF, 0xDD, 0xCC));

        JLabel streakLabel = new JLabel();
        streakLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        streakLabel.setForeground(Theme.ACCENT_GOLD);
        updateStreakLabel(streakLabel);

        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(streakLabel, BorderLayout.EAST);

        add(statusBar, BorderLayout.SOUTH);

        // 定期刷新
        this.statusStreakLabel = streakLabel;
    }

    private JLabel statusStreakLabel;

    private void updateStreakLabel(JLabel label) {
        int streak = dataStore.getStreakDays();
        label.setText("🔥 连续打卡 " + streak + " 天");
    }

    public void refreshAll() {
        timerPanel.refreshStats();
        historyPanel.refreshTable();
        statsPanel.refreshCharts();
        calendarPanel.refreshCalendar();
        updateTotalLabel(totalTimeLabel);
        updateStreakLabel(statusStreakLabel);
    }
}
