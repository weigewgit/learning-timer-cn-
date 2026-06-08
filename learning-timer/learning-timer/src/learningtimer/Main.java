package learningtimer;

import learningtimer.ui.MainFrame;
import javax.swing.*;

/**
 * 勤学打卡器 — 入口
 *
 * 运行方式：
 *   javac -encoding UTF-8 -d out src/learningtimer/Main.java src/learningtimer/**\/*.java
 *   java -cp out learningtimer.Main
 *
 * 或直接在 IntelliJ IDEA 中运行此文件。
 */
public class Main {
    public static void main(String[] args) {
        // 设置系统默认字体以支持中文
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                // 尝试使用 Nimbus 外观以获得更现代的效果
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
                // 回退到默认外观
            }
            new MainFrame().setVisible(true);
        });
    }
}
