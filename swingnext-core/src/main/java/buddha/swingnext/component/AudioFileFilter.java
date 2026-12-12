package buddha.swingnext.component;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import java.io.File;
import java.util.Locale;

/**
 * 判断文件是否是可播放的音频文件。
 */
final class AudioFileFilter {

    private AudioFileFilter() {
    }

    /**
     * 根据 Java Sound 当前安装的格式判断扩展名。
     *
     * @param file 文件
     * @return 是否可能是音频文件
     */
    static boolean isAudio(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }
        String name = file.getName().toLowerCase(Locale.ROOT);
        for (AudioFileFormat.Type type : AudioSystem.getAudioFileTypes()) {
            if (name.endsWith("." + type.getExtension().toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }
}
