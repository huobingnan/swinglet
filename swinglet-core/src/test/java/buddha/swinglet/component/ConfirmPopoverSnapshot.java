package buddha.swinglet.component;

import buddha.swinglet.builder.ConfirmPopoverBuilder;
import buddha.swinglet.util.Edt;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 测试/截图用：无头渲染确认 Popover。
 */
public final class ConfirmPopoverSnapshot {

    private ConfirmPopoverSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SnapshotSupport.installLookAndFeel();
        Edt.call(() -> {
            render("build/confirm-popover-default.png", new ConfirmPopoverBuilder()
                    .title("发布这篇文章？")
                    .message("发布后所有读者都能看到，之后仍可以撤回。")
                    .confirmText("发布")
                    .build(), true);
            render("build/confirm-popover-danger.png", new ConfirmPopoverBuilder()
                    .title("删除这条记录？")
                    .message("删除后无法恢复，请确认。")
                    .confirmText("删除")
                    .danger()
                    .build(), true);
            JConfirmPopover busy = new ConfirmPopoverBuilder()
                    .title("正在删除…")
                    .message("请稍候，操作完成前不要关闭页面。")
                    .confirmText("删除")
                    .danger()
                    .onConfirmAsync(() -> new java.util.concurrent.CompletableFuture<>())
                    .build();
            busy.prepareForSnapshot();
            busy.confirm();
            busy.setSize(busy.getPreferredSize());
            render("build/confirm-popover-busy.png", busy, false);
            return null;
        });
        System.exit(0);
    }

    private static void render(String path, JConfirmPopover popover, boolean prepare) {
        if (prepare) {
            popover.prepareForSnapshot();
        }
        layoutRecursively(popover);
        int width = popover.getWidth();
        int height = popover.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            popover.paint(graphics);
        } finally {
            graphics.dispose();
        }
        try {
            File output = new File(path);
            File parent = output.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            ImageIO.write(image, "png", output);
            System.out.println("Wrote " + output.getAbsolutePath());
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void layoutRecursively(java.awt.Component component) {
        component.doLayout();
        if (component instanceof java.awt.Container container) {
            for (java.awt.Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }
}
