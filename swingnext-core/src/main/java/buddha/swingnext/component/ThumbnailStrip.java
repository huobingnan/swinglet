package buddha.swingnext.component;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * 底部缩略图胶片条。
 */
final class ThumbnailStrip extends JPanel {

    private static final int THUMB_WIDTH = 96;
    private static final int THUMB_HEIGHT = 64;
    private static final int CELL_WIDTH = 108;
    private static final int CELL_HEIGHT = 88;

    private final DefaultListModel<File> model = new DefaultListModel<>();
    private final JList<File> list = new JList<>(model);
    private final Map<File, ImageIcon> cache = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "swingnext-thumbnails");
        thread.setDaemon(true);
        return thread;
    });
    private final Consumer<File> onSelect;
    private boolean updating;

    ThumbnailStrip(Consumer<File> onSelect) {
        super(new BorderLayout());
        this.onSelect = onSelect;

        Color borderColor = UIManager.getColor("Component.borderColor");
        if (borderColor == null) {
            borderColor = UIManager.getColor("Separator.foreground");
        }
        if (borderColor == null) {
            borderColor = Color.GRAY;
        }
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, borderColor));
        setPreferredSize(new Dimension(0, 96));

        list.setLayoutOrientation(JList.HORIZONTAL_WRAP);
        list.setVisibleRowCount(1);
        list.setFixedCellWidth(CELL_WIDTH);
        list.setFixedCellHeight(CELL_HEIGHT);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new ThumbnailRenderer());
        list.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && !updating) {
                File selected = list.getSelectedValue();
                if (selected != null) {
                    onSelect.accept(selected);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(list,
                JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UIManager.getColor("Panel.background"));
        add(scrollPane, BorderLayout.CENTER);
    }

    void setFiles(List<File> files, File selected) {
        updating = true;
        try {
            model.clear();
            for (File file : files) {
                model.addElement(file);
            }
            if (selected != null) {
                list.setSelectedValue(selected, true);
            }
        } finally {
            updating = false;
        }
        for (File file : files) {
            ensureThumbnail(file);
        }
    }

    void dispose() {
        executor.shutdownNow();
    }

    private void ensureThumbnail(File file) {
        if (cache.containsKey(file)) {
            return;
        }
        executor.submit(() -> {
            try {
                BufferedImage image = ImageIO.read(file);
                if (image == null) {
                    return;
                }
                cache.put(file, new ImageIcon(scaleToFit(image)));
                SwingUtilities.invokeLater(list::repaint);
            } catch (Exception ignored) {
                // 缩略图失败不影响主图查看
            }
        });
    }

    private static BufferedImage scaleToFit(BufferedImage source) {
        double scale = Math.min((double) THUMB_WIDTH / source.getWidth(),
                (double) THUMB_HEIGHT / source.getHeight());
        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));

        BufferedImage target = new BufferedImage(THUMB_WIDTH, THUMB_HEIGHT, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = target.createGraphics();
        try {
            g.setColor(new Color(0x1F2937));
            g.fillRect(0, 0, THUMB_WIDTH, THUMB_HEIGHT);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setRenderingHint(RenderingHints.KEY_RENDERING,
                    RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(source, (THUMB_WIDTH - width) / 2, (THUMB_HEIGHT - height) / 2,
                    width, height, null);
        } finally {
            g.dispose();
        }
        return target;
    }

    private final class ThumbnailRenderer implements ListCellRenderer<File> {

        private final JLabel label = new JLabel();

        private ThumbnailRenderer() {
            label.setHorizontalAlignment(JLabel.CENTER);
            label.setHorizontalTextPosition(JLabel.CENTER);
            label.setVerticalTextPosition(JLabel.BOTTOM);
            label.setOpaque(true);
            label.setBorder(new EmptyBorder(4, 4, 4, 4));
            label.setFont(UIManager.getFont("Label.font"));
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends File> list, File value,
                                                      int index, boolean selected,
                                                      boolean cellHasFocus) {
            label.setIcon(cache.get(value));
            label.setText(value == null ? "" : value.getName());
            label.setToolTipText(value == null ? null : value.getAbsolutePath());
            label.setBackground(selected
                    ? UIManager.getColor("List.selectionBackground")
                    : UIManager.getColor("Panel.background"));
            label.setForeground(selected
                    ? UIManager.getColor("List.selectionForeground")
                    : UIManager.getColor("Label.foreground"));
            return label;
        }
    }
}
