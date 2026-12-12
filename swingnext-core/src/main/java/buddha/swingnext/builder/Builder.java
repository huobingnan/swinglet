package buddha.swingnext.builder;

/**
 * 构建契约：所有 Builder 最终都产出一个原生 Swing 对象。
 *
 * <p>框架刻意只保留这一个方法，容器、弹框和测试都可以面向 {@code Builder} 编程，
 * 而不需要知道具体的实现类。</p>
 *
 * @param <T> 构建结果类型
 */
@FunctionalInterface
public interface Builder<T> {

    /**
     * 构建并返回原生对象。
     *
     * @return 构建结果，不应为 {@code null}
     */
    T build();
}
