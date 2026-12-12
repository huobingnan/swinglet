package buddha.swingnext.builder;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * {@link Builder} 的模板实现。
 *
 * <p>构建流程固定为：</p>
 * <ol>
 *     <li>{@link #create()} 创建原生组件；</li>
 *     <li>{@link #apply(Object)} 应用 Builder 上收集的配置；</li>
 *     <li>执行 {@link #customize(Consumer)} 注册的自定义逻辑。</li>
 * </ol>
 *
 * <p>Builder 是一次性的：同一个实例只能构建一次，避免容器子组件在多次构建之间
 * 被隐式搬移。需要模板时请创建新的 Builder。</p>
 *
 * @param <T> 构建结果类型
 * @param <B> 具体 Builder 类型，用于返回 {@code this}
 */
public abstract class AbstractBuilder<T, B extends AbstractBuilder<T, B>> implements Builder<T> {

    private final List<Consumer<? super T>> customizers = new ArrayList<>();
    private boolean built;

    /**
     * 创建原生对象。
     *
     * @return 新建的对象
     */
    protected abstract T create();

    /**
     * 把 Builder 上收集的配置应用到目标对象。
     *
     * @param target 刚创建的目标对象
     */
    protected void apply(T target) {
        // 默认无配置
    }

    /**
     * 注册自定义逻辑，在 Builder 配置应用完成后执行。
     *
     * <p>这是框架的“逃生舱”：任何没有对应链式方法的原生属性都可以在这里设置，
     * 并且会覆盖 Builder 内置的默认值。</p>
     *
     * @param customizer 自定义逻辑
     * @return {@code this}
     */
    public final B customize(Consumer<? super T> customizer) {
        customizers.add(Objects.requireNonNull(customizer, "customizer"));
        return self();
    }

    @Override
    public final T build() {
        if (built) {
            throw new IllegalStateException(
                    "This builder has already built an object. Create a new builder instead.");
        }
        built = true;

        T target = Objects.requireNonNull(create(), "create() returned null");
        apply(target);
        for (Consumer<? super T> customizer : customizers) {
            customizer.accept(target);
        }
        return target;
    }

    /**
     * 返回具体 Builder 类型。
     *
     * @return {@code this}
     */
    @SuppressWarnings("unchecked")
    protected final B self() {
        return (B) this;
    }
}
