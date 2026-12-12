package buddha.swingnext.builder;

import org.jdesktop.swingx.JXTree;

import javax.swing.tree.TreeModel;

/**
 * SwingX {@link JXTree} 的 Builder。
 *
 * <p>通常通过 {@code SwingNext.xTree(...)} 创建。</p>
 */
public final class JXTreeBuilder extends ComponentBuilder<JXTree, JXTreeBuilder> {

    private TreeModel model;
    private boolean expandAll;
    private boolean rollover = true;

    public JXTreeBuilder() {
    }

    public JXTreeBuilder(TreeModel model) {
        this.model = model;
    }

    public JXTreeBuilder model(TreeModel model) {
        this.model = model;
        return this;
    }

    public JXTreeBuilder expandAll() {
        this.expandAll = true;
        return this;
    }

    public JXTreeBuilder rollover(boolean enabled) {
        this.rollover = enabled;
        return this;
    }

    @Override
    protected JXTree create() {
        return model == null ? new JXTree() : new JXTree(model);
    }

    @Override
    protected void apply(JXTree tree) {
        super.apply(tree);
        tree.setRolloverEnabled(rollover);
        if (expandAll) {
            tree.expandAll();
        }
    }
}
