package buddha.swinglet.component;

/**
 * Dropdown 弹层相对触发组件的位置。
 */
public enum DropdownPlacement {

    BOTTOM_LEFT(Side.BOTTOM, Alignment.START),
    BOTTOM(Side.BOTTOM, Alignment.CENTER),
    BOTTOM_RIGHT(Side.BOTTOM, Alignment.END),
    TOP_LEFT(Side.TOP, Alignment.START),
    TOP(Side.TOP, Alignment.CENTER),
    TOP_RIGHT(Side.TOP, Alignment.END),
    LEFT_TOP(Side.LEFT, Alignment.START),
    LEFT(Side.LEFT, Alignment.CENTER),
    LEFT_BOTTOM(Side.LEFT, Alignment.END),
    RIGHT_TOP(Side.RIGHT, Alignment.START),
    RIGHT(Side.RIGHT, Alignment.CENTER),
    RIGHT_BOTTOM(Side.RIGHT, Alignment.END);

    private final Side side;
    private final Alignment alignment;

    DropdownPlacement(Side side, Alignment alignment) {
        this.side = side;
        this.alignment = alignment;
    }

    public Side getSide() {
        return side;
    }

    public Alignment getAlignment() {
        return alignment;
    }

    /** 返回对侧、保持对齐方式的位置。 */
    public DropdownPlacement opposite() {
        return switch (side) {
            case BOTTOM -> of(Side.TOP, alignment);
            case TOP -> of(Side.BOTTOM, alignment);
            case LEFT -> of(Side.RIGHT, alignment);
            case RIGHT -> of(Side.LEFT, alignment);
        };
    }

    private static DropdownPlacement of(Side side, Alignment alignment) {
        for (DropdownPlacement placement : values()) {
            if (placement.side == side && placement.alignment == alignment) {
                return placement;
            }
        }
        throw new IllegalStateException("No placement for " + side + " / " + alignment);
    }

    public enum Side {
        TOP,
        BOTTOM,
        LEFT,
        RIGHT
    }

    public enum Alignment {
        START,
        CENTER,
        END
    }
}
