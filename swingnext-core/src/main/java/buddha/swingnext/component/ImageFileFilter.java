package buddha.swingnext.component;

import javax.imageio.ImageIO;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * 基于 ImageIO 支持的图片扩展名过滤器。
 */
final class ImageFileFilter {

    private static final Set<String> EXTENSIONS = new LinkedHashSet<>();

    static {
        for (String suffix : ImageIO.getReaderFileSuffixes()) {
            if (suffix != null && !suffix.isBlank()) {
                EXTENSIONS.add(suffix.toLowerCase(Locale.ROOT));
            }
        }
        EXTENSIONS.add("jpg");
        EXTENSIONS.add("jpeg");
        EXTENSIONS.add("png");
        EXTENSIONS.add("gif");
        EXTENSIONS.add("bmp");
        EXTENSIONS.add("tif");
        EXTENSIONS.add("tiff");
    }

    private ImageFileFilter() {
    }

    static FileNameExtensionFilter create() {
        return new FileNameExtensionFilter("图片文件", EXTENSIONS.toArray(String[]::new));
    }

    static boolean isImage(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }
        String name = file.getName().toLowerCase(Locale.ROOT);
        int dot = name.lastIndexOf('.');
        return dot >= 0 && dot < name.length() - 1
                && EXTENSIONS.contains(name.substring(dot + 1));
    }
}
