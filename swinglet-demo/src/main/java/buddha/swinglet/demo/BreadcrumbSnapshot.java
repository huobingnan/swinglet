package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.BreadcrumbItem;
import buddha.swinglet.component.JBreadcrumb;
import buddha.swinglet.icon.antd.AntdIconLibrary;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.UIManager;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * 无头渲染 JBreadcrumb。
 */
public final class BreadcrumbSnapshot {

    private BreadcrumbSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Swinglet.install();

        Swinglet.onEdt(() -> {
            JBreadcrumb basic = Swinglet.breadcrumb()
                    .item("首页", "/")
                    .item("商品列表", "/products")
                    .item("商品详情", "/products/1001")
                    .build();

            JBreadcrumb withIcon = Swinglet.breadcrumb()
                    .separator(Swinglet.icon(AntdIconLibrary.ANTD, "right-outlined", 14))
                    .item(BreadcrumbItem.of("首页")
                            .icon(Swinglet.icon(AntdIconLibrary.ANTD, "home-outlined", 14)))
                    .item("订单中心")
                    .item("订单详情")
                    .build();

            JBreadcrumb collapsed = Swinglet.breadcrumb()
                    .item("首页")
                    .item("数据中心")
                    .item("数据资产")
                    .item("指标管理")
                    .item("指标详情")
                    .build();

            JPanel preview = new JPanel(null);
            java.awt.Color background = UIManager.getColor("Panel.background");
            preview.setBackground(background != null ? background : java.awt.Color.WHITE);
            int width = 720;
            int height = 200;
            preview.setSize(width, height);

            basic.setBounds(24, 24, width - 48, 28);
            withIcon.setBounds(24, 74, width - 48, 28);
            collapsed.setBounds(24, 124, 200, 28);
            preview.add(basic);
            preview.add(withIcon);
            preview.add(collapsed);
            layoutRecursively(preview);

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = image.createGraphics();
            try {
                graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                preview.paint(graphics);
            } finally {
                graphics.dispose();
            }
            File output = new File("build/breadcrumb.png");
            File parent = output.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            ImageIO.write(image, "png", output);
            System.out.println("Wrote " + output.getAbsolutePath());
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
