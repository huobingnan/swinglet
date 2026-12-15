package buddha.swinglet.component;

import buddha.swinglet.builder.DateTimePickerBuilder;
import buddha.swinglet.util.Edt;

import javax.imageio.ImageIO;
import javax.swing.JPopupMenu;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 测试/截图用：无头渲染日期时间弹出层。
 */
public final class DateTimePickerPopupSnapshot {

    private DateTimePickerPopupSnapshot() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        SnapshotSupport.installLookAndFeel();

        Edt.call(() -> {
            render("build/datetimepicker-popup.png", datePopup(false, false));
            render("build/datetimepicker-month-popup.png", datePopup(true, false));
            render("build/datetimepicker-year-popup.png", datePopup(false, true));
            render("build/datetimepicker-time-popup.png", dateTimePopup());
            render("build/datetimepicker-clock-popup.png", timePopup());
            return null;
        });
        System.exit(0);
    }

    private static JPopupMenu datePopup(boolean monthView, boolean yearView) {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE)
                .date(LocalDate.of(2026, 12, 13))
                .build();
        DateTimePickerPopup popup = new DateTimePickerPopup(picker);
        popup.prepareForSnapshot();
        if (monthView) {
            popup.showMonthViewForSnapshot();
        } else if (yearView) {
            popup.showYearViewForSnapshot();
        }
        return popup;
    }

    private static JPopupMenu timePopup() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.TIME)
                .time(java.time.LocalTime.of(9, 15))
                .build();
        DateTimePickerPopup popup = new DateTimePickerPopup(picker);
        popup.prepareForSnapshot();
        return popup;
    }

    private static JPopupMenu dateTimePopup() {
        JDateTimePicker picker = new DateTimePickerBuilder(DateTimePickerMode.DATE_TIME)
                .dateTime(LocalDateTime.of(2026, 12, 13, 14, 30, 45))
                .seconds(true)
                .build();
        DateTimePickerPopup popup = new DateTimePickerPopup(picker);
        popup.prepareForSnapshot();
        return popup;
    }

    private static void render(String path, JPopupMenu popup) {
        popup.setSize(popup.getPreferredSize());
        layoutRecursively(popup);
        Dimension size = popup.getSize();
        BufferedImage image = new BufferedImage(size.width, size.height,
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            popup.paint(graphics);
        } finally {
            graphics.dispose();
        }
        try {
            File output = new File(path);
            File parent = output.getParentFile();
            if (parent != null) {
                parent.mkdirs();
            }
            ImageIO.write(image, "png", output);
            System.out.println("Wrote " + output.getAbsolutePath());
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static void layoutRecursively(java.awt.Component component) {
        component.doLayout();
        if (component instanceof java.awt.Container container) {
            for (java.awt.Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }
}
