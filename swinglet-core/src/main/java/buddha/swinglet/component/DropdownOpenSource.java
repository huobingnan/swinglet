package buddha.swinglet.component;

/**
 * Dropdown 打开状态变化的来源。
 */
public enum DropdownOpenSource {

    /** 由触发组件打开。 */
    TRIGGER,

    /** 由菜单项、点击外部或 Escape 等菜单交互关闭。 */
    MENU,

    /** 由 {@link JDropdown#setOpen(boolean)} 打开或关闭。 */
    PROGRAMMATIC
}
