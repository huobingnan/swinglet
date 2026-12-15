package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JLogView;
import buddha.swinglet.component.LogLevel;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染 JLogView 示例。
 */
public final class LogViewSnapshot {

    private static final int WIDTH = 900;
    private static final int HEIGHT = 600;

    private LogViewSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Swinglet.install();

        Swinglet.onEdt(() -> {
            JLogView view = Swinglet.logView()
                    .maxLines(5000)
                    .wrap(true)
                    .following(true)
                    .build();
            Color borderColor = UIManager.getColor("Component.borderColor");
            view.setBorder(BorderFactory.createLineBorder(
                    borderColor != null ? borderColor : new Color(0x808080)));
            populate(view);

            JPanel content = Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]", "[]6[]14[grow]")
                    .add(Swinglet.label("JLogView 日志输出").title().build(), "growx")
                    .add(Swinglet.label("只读日志视图：等级着色、ANSI SGR 颜色、回车进度刷新与自动跟随。")
                            .caption().build(), "growx")
                    .add(view, "grow")
                    .build();
            content.setSize(WIDTH, HEIGHT);
            layoutRecursively(content);

            BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                content.paint(graphics);
            } finally {
                graphics.dispose();
            }

            File output = new File("build/logview.png");
            File parent = output.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            try {
                ImageIO.write(image, "png", output);
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
            System.out.println("Wrote " + output.getAbsolutePath());
            return null;
        });
        System.exit(0);
    }

    private static void populate(JLogView view) {
        String esc = "\u001B";
        view.appendLine("2026-12-15 23:05:01 [INFO] 开始构建 swinglet 示例工程", LogLevel.INFO);
        view.appendLine(esc + "[34m[INFO]" + esc + "[0m 解析依赖并与本地缓存比对…", LogLevel.INFO);
        for (int i = 1; i <= 14; i++) {
            view.appendLine(esc + "[34m[INFO]" + esc + "[0m 处理模块 module-"
                    + String.format("%02d", i) + " · 编译源码", LogLevel.INFO);
        }
        for (int percent = 20; percent <= 100; percent += 20) {
            view.append("\r" + esc + "[2K" + esc + "[32m[进度]" + esc + "[0m 下载依赖 "
                    + percent + "%", LogLevel.INFO);
        }
        view.appendLine("", LogLevel.INFO);
        view.appendLine(esc + "[1;32m[ OK ]" + esc + "[0m 编译完成，共 24 个模块", LogLevel.INFO);
        view.appendLine("清理过期缓存时发现 1 个可回收目录", LogLevel.WARN);
        view.appendLine("读取可选配置失败，将使用默认值：config/extras.properties", LogLevel.ERROR);
        view.appendLine(esc + "[33m[WARN]" + esc + "[0m 检测到较旧的缓存格式", LogLevel.WARN);
        view.appendLine(esc + "[31m[ERROR]" + esc + "[0m 构建中止，共发现 2 个错误", LogLevel.ERROR);
        view.appendLine("ProcessBuilder 子进程结束，退出码 2。", LogLevel.INFO);
    }

    private static void layoutRecursively(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }
}
