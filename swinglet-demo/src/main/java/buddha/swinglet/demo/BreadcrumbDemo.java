package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.BreadcrumbItem;
import buddha.swinglet.component.JBreadcrumb;
import buddha.swinglet.icon.antd.AntdIconLibrary;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Dimension;

/**
 * JBreadcrumb 面包屑示例。
 */
public final class BreadcrumbDemo {

    private BreadcrumbDemo() {
    }

    public static void main(String[] args) {
        Swinglet.install();
        Swinglet.onEdt(() -> {
            JLabel status = Swinglet.label("点击任意层级查看导航回调").caption().build();

            JBreadcrumb basic = Swinglet.breadcrumb()
                    .item("首页", "/")
                    .item("商品列表", "/products")
                    .item("商品详情", "/products/1001")
                    .onNavigate(item -> status.setText(
                            "导航到：" + item.getText() + "（" + item.getValue() + "）"))
                    .build();

            JBreadcrumb withIcon = Swinglet.breadcrumb()
                    .separator(Swinglet.icon(AntdIconLibrary.ANTD, "right-outlined", 14))
                    .item(BreadcrumbItem.of("首页")
                            .icon(Swinglet.icon(AntdIconLibrary.ANTD, "home-outlined", 14)))
                    .item("订单中心")
                    .item("订单详情")
                    .build();

            JBreadcrumb longPath = Swinglet.breadcrumb()
                    .item("首页")
                    .item("数据中心")
                    .item("数据资产")
                    .item("指标管理")
                    .item("指标详情")
                    .build();
            longPath.setPreferredSize(new Dimension(320, 28));
            // 外面再包一层，避免 MigLayout 把面包屑拉满整行，折叠效果才看得出来。
            JPanel narrowHolder = Swinglet.panel("insets 0").add(longPath).build();

            JBreadcrumb disabled = Swinglet.breadcrumb()
                    .item("首页")
                    .item(BreadcrumbItem.of("已归档").disabled(true))
                    .item("当前页")
                    .build();

            JPanel content = Swinglet.panel("fill, insets 24, wrap 1", "[grow,fill]",
                            "[]8[]8[]8[]8[]8[]push[]")
                    .add(Swinglet.label("基础面包屑").subtitle().build(), "growx")
                    .add(basic, "growx")
                    .add(Swinglet.label("图标分隔符").subtitle().build(), "growx")
                    .add(withIcon, "growx")
                    .add(Swinglet.label("宽度不足时折叠中间层级").subtitle().build(), "growx")
                    .add(narrowHolder, "growx")
                    .add(Swinglet.label("禁用项").subtitle().build(), "growx")
                    .add(disabled, "growx")
                    .add(status, "growx")
                    .build();

            JFrame frame = Swinglet.frame("swinglet · JBreadcrumb")
                    .size(860, 520)
                    .center()
                    .content(content)
                    .build();
            frame.setVisible(true);
            return null;
        });
    }
}
