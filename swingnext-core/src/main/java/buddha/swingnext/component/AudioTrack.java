package buddha.swingnext.component;

import java.awt.Image;
import java.io.File;
import java.net.URI;
import java.util.Objects;

/**
 * 一条音频曲目。
 *
 * <p>MVP 只支持本地 {@code file:} URI；标题/艺术家/封面都可以由调用方提供。
 * 标题为空时从文件名回退。</p>
 *
 * @param source   音频来源
 * @param title    标题，可为 {@code null}
 * @param artist   艺术家，可为 {@code null}
 * @param album    专辑，可为 {@code null}
 * @param artwork  封面，可为 {@code null}
 */
public record AudioTrack(URI source, String title, String artist, String album, Image artwork) {

    public AudioTrack {
        Objects.requireNonNull(source, "source");
    }

    /**
     * 从本地文件创建曲目，标题默认取去掉扩展名的文件名。
     *
     * @param file 音频文件
     * @return 曲目
     */
    public static AudioTrack of(File file) {
        Objects.requireNonNull(file, "file");
        File absolute = file.getAbsoluteFile();
        return new AudioTrack(absolute.toURI(), titleFromFile(absolute), null, null, null);
    }

    /**
     * 展示用标题：优先使用显式标题，否则从来源回退。
     *
     * @return 标题
     */
    public String displayTitle() {
        if (title != null && !title.isBlank()) {
            return title;
        }
        File file = fileOrNull();
        return file != null ? titleFromFile(file) : source.getPath();
    }

    /**
     * 展示用副标题：艺术家 · 专辑；两者都没有时返回空字符串。
     *
     * @return 副标题
     */
    public String displaySubtitle() {
        boolean hasArtist = artist != null && !artist.isBlank();
        boolean hasAlbum = album != null && !album.isBlank();
        if (hasArtist && hasAlbum) {
            return artist + " · " + album;
        }
        if (hasArtist) {
            return artist;
        }
        return hasAlbum ? album : "";
    }

    /**
     * 本地文件；来源不是文件 URI 时返回 {@code null}。
     *
     * @return 文件或 {@code null}
     */
    public File fileOrNull() {
        try {
            return "file".equalsIgnoreCase(source.getScheme()) ? new File(source) : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static String titleFromFile(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        String title = dot > 0 ? name.substring(0, dot) : name;
        return title.isBlank() ? name : title;
    }
}
