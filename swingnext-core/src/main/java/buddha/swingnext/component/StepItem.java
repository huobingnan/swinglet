package buddha.swingnext.component;

import javax.swing.Icon;
import java.util.Objects;

/**
 * 步骤条中的一项。
 */
public final class StepItem {

    private final String title;
    private String description = "";
    private Icon icon;
    private StepStatus status;

    private StepItem(String title) {
        this.title = Objects.requireNonNull(title, "title");
    }

    public static StepItem of(String title) {
        return new StepItem(title);
    }

    public static StepItem of(String title, String description) {
        return new StepItem(title).description(description);
    }

    public StepItem description(String description) {
        this.description = description == null ? "" : description;
        return this;
    }

    public StepItem icon(Icon icon) {
        this.icon = icon;
        return this;
    }

    /**
     * 显式状态；null 表示按 current 自动推导。
     *
     * @param status 状态
     * @return {@code this}
     */
    public StepItem status(StepStatus status) {
        this.status = status;
        return this;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Icon getIcon() {
        return icon;
    }

    public StepStatus getStatus() {
        return status;
    }
}
