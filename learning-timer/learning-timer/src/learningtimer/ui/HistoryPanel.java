package learningtimer.ui;

import learningtimer.data.DataStore;
import learningtimer.model.StudyRecord;
import learningtimer.theme.Theme;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 学习记录面板 - 表格展示历史记录
 */
public class HistoryPanel extends JPanel {

    private final DataStore dataStore;
    private final Runnable onRecordChanged;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel summaryLabel;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("MM月dd日 EEEE");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public HistoryPanel(DataStore dataStore, Runnable onRecordChanged) {
        this.dataStore = dataStore;
        this.onRecordChanged = onRecordChanged;
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BG_PANEL);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        buildUI();
    }

    private void buildUI() {
        // 顶部操作栏
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        summaryLabel = new JLabel();
        summaryLabel.setFont(Theme.FONT_BODY);
        summaryLabel.setForeground(Theme.TEXT_SECONDARY);

        JButton deleteBtn = Theme.createStyledButton("  删除选中  ", Theme.BTN_DANGER);
        deleteBtn.addActionListener(e -> deleteSelected());
        addHover(deleteBtn, Theme.BTN_DANGER);

        JButton refreshBtn = Theme.createStyledButton("  刷  新  ", Theme.ACCENT_GOLD);
        refreshBtn.addActionListener(e -> refreshTable());
        addHover(refreshBtn, Theme.ACCENT_GOLD);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setOpaque(false);
        btnGroup.add(refreshBtn);
        btnGroup.add(deleteBtn);

        topBar.add(summaryLabel, BorderLayout.WEST);
        topBar.add(btnGroup, BorderLayout.EAST);

        // 表格
        String[] cols = {"日期", "时间", "时长", "科目", "备注"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        scrollPane.getViewport().setBackground(Theme.BG_CARD);

        add(topBar, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        refreshTable();
    }

    private void styleTable() {
        table.setFont(Theme.FONT_BODY);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setRowHeight(32);
        table.setShowGrid(true);
        table.setGridColor(Theme.BORDER);
        table.setSelectionBackground(Theme.alpha(Theme.ACCENT_GOLD, 40));
        table.setSelectionForeground(Theme.TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setReorderingAllowed(false);
        table.setAutoCreateRowSorter(true);

        // 列宽
        table.getColumnModel().getColumn(0).setPreferredWidth(140);
        table.getColumnModel().getColumn(1).setPreferredWidth(70);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(300);

        // 居中渲染器
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i <= 2; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<StudyRecord> records = dataStore.getRecords();
        for (StudyRecord r : records) {
            tableModel.addRow(new Object[]{
                r.getDate().format(DATE_FMT),
                r.getStartTime().format(TIME_FMT),
                r.getDurationFormatted(),
                r.getSubject(),
                r.getNotes()
            });
        }
        int total = dataStore.getTotalMinutes();
        summaryLabel.setText("共 " + records.size() + " 条记录  |  总学习时长：" + formatMinutes(total));
    }

    private void deleteSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "请先选中一条记录", "提示", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int n = JOptionPane.showConfirmDialog(this,
            "确定要删除这条学习记录吗？\n此操作不可撤销。",
            "确认删除", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (n == JOptionPane.YES_OPTION) {
            // 从 datastore 中删除（倒序匹配）
            List<StudyRecord> records = dataStore.getRecords();
            if (modelRow < records.size()) {
                dataStore.deleteRecord(modelRow);
                refreshTable();
                if (onRecordChanged != null) onRecordChanged.run();
            }
        }
    }

    private String formatMinutes(int minutes) {
        int h = minutes / 60;
        int m = minutes % 60;
        if (h > 0 && m > 0) return h + "小时" + m + "分";
        if (h > 0) return h + "小时";
        return m + "分";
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
