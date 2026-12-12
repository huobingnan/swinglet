package buddha.swingnext.component;

/**
 * 音频打开/播放失败的统一异常。
 */
public class AudioPlayerException extends RuntimeException {

    public AudioPlayerException(String message) {
        super(message);
    }

    public AudioPlayerException(String message, Throwable cause) {
        super(message, cause);
    }
}
