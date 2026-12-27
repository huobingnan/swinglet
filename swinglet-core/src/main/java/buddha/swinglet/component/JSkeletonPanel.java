package buddha.swinglet.component;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;

/**
 * 骨架面板：内容与骨架屏之间的切换容器。
 *
 * <p>面板同时持有「内容卡」和「骨架卡」，显示骨架时内容被替换掉，隐藏骨架后内容原样
 * 回来（滚动位置、选中状态、输入内容都不会丢）：</p>
 *
 * <pre>{@code
 * JSkeleton skeleton = Swinglet.skeleton().rows(3).build();
 *
 * JEventPanel panel = Swinglet.panel("fill")
 *         .add(...)
 *         .skeleton(skeleton)
 *         .build();
 *
 * skeleton.showSkeleton();   // 面板显示骨架框
 * skeleton.hideSkeleton();   // 面板恢复内容
 * }</pre>
 *
 * <p>通常不需要直接创建，由 {@code PanelBuilder#skeleton(...)} 构建；面板继承
 * {@link JEventPanel}，因此同样拥有事件总线生命周期，事件 handler 保证在 EDT 上执行，
 * 可以直接用来驱动显隐：</p>
 *
 * <pre>{@code
 * panel.on(RefreshRequested.class, event -> skeleton.showSkeleton());
 * panel.on(RefreshCompleted.class, event -> {
 *     updateTableModel(event.rows());
 *     skeleton.hideSkeleton();
 * });
 * }</pre>
 *
 * <p>显隐方法在 EDT 上立即生效；从其他线程调用时会自动切到 EDT 异步执行。</p>
 */
public class JSkeletonPanel extends JWatermarkPanel {

    private static final String CARD_CONTENT = "swinglet.skeleton.content";
    private static final String CARD_SKELETON = "swinglet.skeleton.skeleton";

    private final CardLayout cards;
    private final JPanel contentCard = new JPanel(new BorderLayout());
    private final JPanel skeletonCard = new JPanel(new BorderLayout());

    private JSkeleton skeleton;
    private volatile boolean skeletonVisible;

    /**
     * 创建骨架面板。
     *
     * @param skeleton 骨架屏，传 {@code null} 时使用默认骨架
     */
    public JSkeletonPanel(JSkeleton skeleton) {
        this(skeleton, null, false);
    }

    /**
     * 创建骨架面板。
     *
     * @param skeleton 骨架屏，传 {@code null} 时使用默认骨架
     * @param watermark 水印，传 {@code null} 时不加水印
     */
    public JSkeletonPanel(JSkeleton skeleton, JWatermark watermark) {
        this(skeleton, watermark, false);
    }

    /**
     * 创建骨架面板。
     *
     * @param skeleton 骨架屏，传 {@code null} 时使用默认骨架
     * @param watermark 水印，传 {@code null} 时不加水印
     * @param loading   初始是否显示骨架
     */
    public JSkeletonPanel(JSkeleton skeleton, JWatermark watermark, boolean loading) {
        super(new CardLayout(), watermark);
        this.cards = (CardLayout) getLayout();
        this.skeleton = skeleton != null ? skeleton : new JSkeleton();
        this.skeleton.attach(this);

        contentCard.setName(CARD_CONTENT);
        contentCard.setOpaque(false);
        skeletonCard.setName(CARD_SKELETON);
        skeletonCard.setOpaque(false);
        skeletonCard.add(this.skeleton, BorderLayout.CENTER);

        add(contentCard, CARD_CONTENT);
        add(skeletonCard, CARD_SKELETON);
        cards.show(this, CARD_CONTENT);
        if (loading) {
            showSkeletonNow();
        }
    }

    // ------------------------------------------------------------------
    // 显隐
    // ------------------------------------------------------------------

    /**
     * 显示骨架屏，隐藏内容。
     *
     * <p>内容组件仍然保留在内存中，{@link #hideSkeleton()} 后原样恢复。</p>
     *
     * @return {@code this}
     */
    public JSkeletonPanel showSkeleton() {
        runOnEdt(this::showSkeletonNow);
        return this;
    }

    /**
     * 隐藏骨架屏，恢复内容。
     *
     * @return {@code this}
     */
    public JSkeletonPanel hideSkeleton() {
        runOnEdt(() -> {
            if (isDisposed()) {
                return;
            }
            skeletonVisible = false;
            cards.show(this, CARD_CONTENT);
        });
        return this;
    }

    /**
     * 当前是否处于骨架态。
     *
     * @return 是否显示骨架
     */
    public boolean isSkeletonVisible() {
        return skeletonVisible;
    }

    private void showSkeletonNow() {
        if (isDisposed()) {
            return;
        }
        skeletonVisible = true;
        cards.show(this, CARD_SKELETON);
    }

    // ------------------------------------------------------------------
    // 内容与骨架
    // ------------------------------------------------------------------

    /**
     * 内容卡容器，面板内容就在其中。
     *
     * @return 内容卡
     */
    public JPanel getContentCard() {
        return contentCard;
    }

    /**
     * 骨架卡容器。
     *
     * @return 骨架卡
     */
    public JPanel getSkeletonCard() {
        return skeletonCard;
    }

    /**
     * 当前内容组件。
     *
     * @return 内容组件，可能为 {@code null}
     */
    public Component getContent() {
        return contentCard.getComponentCount() > 0
                ? contentCard.getComponent(0)
                : null;
    }

    /**
     * 替换内容组件，保留当前显隐状态。
     *
     * @param content 内容组件，传 {@code null} 表示清空
     * @return {@code this}
     */
    public JSkeletonPanel setContent(Component content) {
        runOnEdt(() -> {
            if (isDisposed()) {
                return;
            }
            contentCard.removeAll();
            if (content != null) {
                contentCard.add(content, BorderLayout.CENTER);
            }
            contentCard.revalidate();
            contentCard.repaint();
        });
        return this;
    }

    /**
     * 当前骨架屏。
     *
     * @return 骨架屏
     */
    public JSkeleton getSkeleton() {
        return skeleton;
    }

    /**
     * 替换骨架屏，保留当前显隐状态。
     *
     * @param skeleton 骨架屏，传 {@code null} 时忽略
     * @return {@code this}
     */
    public JSkeletonPanel setSkeleton(JSkeleton skeleton) {
        if (skeleton == null) {
            return this;
        }
        runOnEdt(() -> {
            if (isDisposed()) {
                return;
            }
            this.skeleton.detach(this);
            skeletonCard.removeAll();
            this.skeleton = skeleton;
            skeleton.attach(this);
            skeletonCard.add(skeleton, BorderLayout.CENTER);
            skeletonCard.revalidate();
            skeletonCard.repaint();
            cards.show(this, skeletonVisible ? CARD_SKELETON : CARD_CONTENT);
        });
        return this;
    }

    @Override
    protected void onDispose() {
        if (skeleton != null) {
            skeleton.detach(this);
            skeleton.stopAnimation();
        }
        super.onDispose();
    }

    /**
     * 面板的推荐尺寸由**内容**决定，骨架只是占位，不应该把面板撑大。
     *
     * <p>内容为空时退回两张卡的常规推荐尺寸。</p>
     *
     * @return 推荐尺寸
     */
    @Override
    public Dimension getPreferredSize() {
        Dimension content = contentCard.getPreferredSize();
        if (content.width > 0 && content.height > 0) {
            return content;
        }
        return super.getPreferredSize();
    }

    private void runOnEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
        } else {
            SwingUtilities.invokeLater(action);
        }
    }
}
