package buddha.swingnext.demo;

import buddha.swingnext.component.JEventPanel;
import buddha.swingnext.SwingNext;

import javax.imageio.ImageIO;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染 EventBus / JEventPanel 通信效果。
 */
public final class EventBusSnapshot {

    private EventBusSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SwingNext.install();

        SwingNext.onEdt(() -> {
            JLabel received = SwingNext.label("等待消息…").muted().build();
            JEventPanel receiver = SwingNext.panel("fill, insets 16", "[grow,fill]", "[]8[]")
                    .add(SwingNext.label("接收面板").subtitle(), "growx, wrap")
                    .add(received, "growx")
                    .build();
            receiver.on(EventBusDemo.MessageEvent.class, event ->
                    received.setText("收到：" + event.text()));

            JEventPanel sender = SwingNext.panel("fill, insets 16", "[grow,fill]", "[]8[]")
                    .add(SwingNext.label("发送面板").subtitle(), "growx, wrap")
                    .add(SwingNext.label("事件已通过 EventBus 发送").muted(), "growx")
                    .build();

            JPanel content = SwingNext.hBox(16)
                    .add(sender, "grow, push")
                    .add(receiver, "grow, push")
                    .build();

            receiver.addNotify();
            sender.addNotify();
            sender.post(new EventBusDemo.MessageEvent("Hello, EventBus!"));

            content.setSize(760, 340);
            layoutRecursively(content);
            BufferedImage image = new BufferedImage(760, 340, BufferedImage.TYPE_INT_ARGB);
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
            File output = new File("build/eventbus.png");
            File parent = output.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            ImageIO.write(image, "png", output);
            System.out.println("Wrote " + output.getAbsolutePath());
            receiver.dispose();
            sender.dispose();
            return null;
        });
        System.exit(0);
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
