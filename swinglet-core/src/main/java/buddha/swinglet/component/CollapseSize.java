package buddha.swinglet.component;

/**
 * 折叠面板的尺寸等级。
 *
 * <p>对应 Ant Design 的 {@code size}（small / middle / large），影响头部内边距、
 * 标题字号、箭头尺寸与内容内边距。</p>
 */
public enum CollapseSize {

    /** 小号：紧凑的头部与内容内边距，标题略小。 */
    SMALL,

    /** 中号：默认尺寸。 */
    MEDIUM,

    /** 大号：宽松的头部与内容内边距，标题更大。 */
    LARGE
}
