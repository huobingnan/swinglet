package buddha.swingnext.builder;

import buddha.swingnext.component.JSteps;
import buddha.swingnext.component.StepItem;
import buddha.swingnext.component.StepsOrientation;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

/**
 * {@link JSteps} 的链式 Builder。
 *
 * <pre>{@code
 * JSteps steps = SwingNext.steps()
 *         .current(1)
 *         .item("填写信息", "基本信息")
 *         .item("确认订单", "核对商品和地址")
 *         .item("完成", "等待发货")
 *         .build();
 * }</pre>
 */
public final class StepsBuilder {

    private final List<StepItem> items = new ArrayList<>();
    private int current;
    private StepsOrientation orientation = StepsOrientation.HORIZONTAL;
    private boolean small;
    private boolean clickable;
    private IntConsumer onChange;

    /**
     * 通常通过 {@code SwingNext.steps()} 创建。
     */
    public StepsBuilder() {
    }

    public StepsBuilder current(int current) {
        this.current = current;
        return this;
    }

    public StepsBuilder horizontal() {
        this.orientation = StepsOrientation.HORIZONTAL;
        return this;
    }

    public StepsBuilder vertical() {
        this.orientation = StepsOrientation.VERTICAL;
        return this;
    }

    public StepsBuilder orientation(StepsOrientation orientation) {
        this.orientation = Objects.requireNonNull(orientation, "orientation");
        return this;
    }

    public StepsBuilder small() {
        this.small = true;
        return this;
    }

    public StepsBuilder small(boolean small) {
        this.small = small;
        return this;
    }

    public StepsBuilder clickable(boolean clickable) {
        this.clickable = clickable;
        return this;
    }

    public StepsBuilder onChange(IntConsumer onChange) {
        this.onChange = onChange;
        return this;
    }

    public StepsBuilder item(String title) {
        items.add(StepItem.of(title));
        return this;
    }

    public StepsBuilder item(String title, String description) {
        items.add(StepItem.of(title, description));
        return this;
    }

    public StepsBuilder item(StepItem item) {
        items.add(Objects.requireNonNull(item, "item"));
        return this;
    }

    public JSteps build() {
        JSteps steps = new JSteps();
        steps.setItems(items);
        steps.setCurrent(current);
        steps.setOrientation(orientation);
        steps.setSmall(small);
        steps.setClickable(clickable);
        steps.setOnChange(onChange);
        return steps;
    }
}
