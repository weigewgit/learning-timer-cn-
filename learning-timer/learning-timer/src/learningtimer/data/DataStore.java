package learningtimer.data;

import learningtimer.model.StudyRecord;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 数据持久层 - 使用管道分隔的文本文件存储
 */
public class DataStore {

    private static final Path DATA_DIR  = Paths.get(System.getProperty("user.home"), ".learning-timer");
    private static final Path DATA_FILE = DATA_DIR.resolve("records.dat");

    private final List<StudyRecord> records = new CopyOnWriteArrayList<>();

    public DataStore() {
        ensureDir();
        load();
    }

    private void ensureDir() {
        try {
            Files.createDirectories(DATA_DIR);
        } catch (IOException e) {
            System.err.println("无法创建数据目录: " + e.getMessage());
        }
    }

    // ── 加载 ──

    private void load() {
        records.clear();
        if (!Files.exists(DATA_FILE)) return;
        try {
            List<String> lines = Files.readAllLines(DATA_FILE, StandardCharsets.UTF_8);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                StudyRecord r = StudyRecord.fromFileString(trimmed);
                if (r != null) records.add(r);
            }
            records.sort(Comparator.comparing(StudyRecord::getDate).reversed()
                                   .thenComparing(StudyRecord::getStartTime).reversed());
        } catch (IOException e) {
            System.err.println("加载数据失败: " + e.getMessage());
        }
    }

    // ── 保存 ──

    public void save() {
        records.sort(Comparator.comparing(StudyRecord::getDate).reversed()
                               .thenComparing(StudyRecord::getStartTime).reversed());
        try {
            List<String> lines = new ArrayList<>();
            lines.add("# Learning Timer Records");
            lines.add("# 格式: 日期|开始时间|时长(分钟)|科目|备注");
            lines.add("");
            for (StudyRecord r : records) {
                lines.add(r.toFileString());
            }
            Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("保存数据失败: " + e.getMessage());
        }
    }

    // ── CRUD ──

    public void addRecord(StudyRecord r) {
        records.add(0, r);
        save();
    }

    public void deleteRecord(int index) {
        if (index >= 0 && index < records.size()) {
            records.remove(index);
            save();
        }
    }

    public List<StudyRecord> getRecords() {
        return new ArrayList<>(records);
    }

    public int size() {
        return records.size();
    }

    // ── 统计查询 ──

    /** 今日总学习分钟数 */
    public int getTodayMinutes() {
        java.time.LocalDate today = java.time.LocalDate.now();
        return records.stream()
            .filter(r -> r.getDate().equals(today))
            .mapToInt(StudyRecord::getDurationMinutes)
            .sum();
    }

    /** 本周总学习分钟数 */
    public int getWeekMinutes() {
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate weekStart = today.with(java.time.DayOfWeek.MONDAY);
        return records.stream()
            .filter(r -> !r.getDate().isBefore(weekStart) && !r.getDate().isAfter(today))
            .mapToInt(StudyRecord::getDurationMinutes)
            .sum();
    }

    /** 总学习分钟数 */
    public int getTotalMinutes() {
        return records.stream().mapToInt(StudyRecord::getDurationMinutes).sum();
    }

    /** 连续打卡天数 */
    public int getStreakDays() {
        if (records.isEmpty()) return 0;
        java.time.LocalDate today = java.time.LocalDate.now();
        // 收集所有有记录的日期
        java.util.Set<java.time.LocalDate> studyDays = new java.util.HashSet<>();
        for (StudyRecord r : records) studyDays.add(r.getDate());

        int streak = 0;
        java.time.LocalDate d = today;
        // 如果今天还没打卡，从昨天开始算
        if (!studyDays.contains(d)) {
            d = d.minusDays(1);
        }
        while (studyDays.contains(d)) {
            streak++;
            d = d.minusDays(1);
        }
        return streak;
    }

    /** 按日期汇总分钟数 */
    public Map<java.time.LocalDate, Integer> getDailySummary(int days) {
        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.LocalDate start = today.minusDays(days - 1);
        Map<java.time.LocalDate, Integer> map = new java.util.LinkedHashMap<>();
        for (java.time.LocalDate d = start; !d.isAfter(today); d = d.plusDays(1)) {
            map.put(d, 0);
        }
        for (StudyRecord r : records) {
            java.time.LocalDate d = r.getDate();
            if (!d.isBefore(start) && !d.isAfter(today)) {
                map.merge(d, r.getDurationMinutes(), Integer::sum);
            }
        }
        return map;
    }

    /** 按科目汇总分钟数 */
    public Map<String, Integer> getSubjectSummary() {
        Map<String, Integer> map = new java.util.LinkedHashMap<>();
        for (StudyRecord r : records) {
            map.merge(r.getSubject(), r.getDurationMinutes(), Integer::sum);
        }
        return map;
    }

    /** 某一天的学习记录 */
    public List<StudyRecord> getRecordsForDate(java.time.LocalDate date) {
        List<StudyRecord> result = new ArrayList<>();
        for (StudyRecord r : records) {
            if (r.getDate().equals(date)) result.add(r);
        }
        return result;
    }
}
