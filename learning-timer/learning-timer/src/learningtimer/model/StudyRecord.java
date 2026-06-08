package learningtimer.model;

import java.time.*;
import java.time.format.DateTimeFormatter;

/**
 * 单条学习记录
 */
public class StudyRecord {

    private static final DateTimeFormatter DATE_FMT  = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FMT  = DateTimeFormatter.ofPattern("HH:mm:ss");

    private LocalDate date;
    private LocalTime startTime;
    private int durationMinutes;
    private String subject;
    private String notes;

    public StudyRecord() {}

    public StudyRecord(LocalDate date, LocalTime startTime, int durationMinutes, String subject, String notes) {
        this.date = date;
        this.startTime = startTime;
        this.durationMinutes = durationMinutes;
        this.subject = subject == null || subject.isEmpty() ? "未分类" : subject;
        this.notes = notes == null ? "" : notes;
    }

    // ── getters / setters ──

    public LocalDate getDate()            { return date; }
    public void setDate(LocalDate d)       { this.date = d; }

    public LocalTime getStartTime()        { return startTime; }
    public void setStartTime(LocalTime t)  { this.startTime = t; }

    public int getDurationMinutes()        { return durationMinutes; }
    public void setDurationMinutes(int m)  { this.durationMinutes = m; }

    public String getSubject()             { return subject; }
    public void setSubject(String s)       { this.subject = s; }

    public String getNotes()               { return notes; }
    public void setNotes(String n)         { this.notes = n; }

    /** 格式化的时长，如 "1小时30分" */
    public String getDurationFormatted() {
        int h = durationMinutes / 60;
        int m = durationMinutes % 60;
        if (h > 0 && m > 0) return h + "小时" + m + "分";
        if (h > 0) return h + "小时";
        return m + "分钟";
    }

    // ── 序列化（管道分隔） ──

    public String toFileString() {
        return String.join("|",
            date.format(DATE_FMT),
            startTime.format(TIME_FMT),
            String.valueOf(durationMinutes),
            escape(subject),
            escape(notes)
        );
    }

    public static StudyRecord fromFileString(String line) {
        String[] parts = line.split("\\|", 5);
        if (parts.length < 5) return null;
        try {
            StudyRecord r = new StudyRecord();
            r.date            = LocalDate.parse(parts[0], DATE_FMT);
            r.startTime       = LocalTime.parse(parts[1], TIME_FMT);
            r.durationMinutes = Integer.parseInt(parts[2]);
            r.subject         = unescape(parts[3]);
            r.notes           = unescape(parts[4]);
            return r;
        } catch (Exception e) {
            return null;
        }
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("|", "\\|").replace("\n", "\\n");
    }

    private static String unescape(String s) {
        return s.replace("\\n", "\n").replace("\\|", "|").replace("\\\\", "\\");
    }

    @Override
    public String toString() {
        return date + " " + startTime + " " + getDurationFormatted() + " " + subject;
    }
}
