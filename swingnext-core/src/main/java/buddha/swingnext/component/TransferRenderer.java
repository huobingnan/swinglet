package buddha.swingnext.component;

import javax.swing.JComponent;

/**
 * 穿梭框行内容渲染器；复选框由组件负责，渲染器只负责右侧内容。
 *
 * @param <T> 值类型
 */
@FunctionalInterface
public interface TransferRenderer<T> {

    JComponent render(TransferItem<T> item, boolean selected);
}
