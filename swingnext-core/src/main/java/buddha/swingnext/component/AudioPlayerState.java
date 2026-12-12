package buddha.swingnext.component;

/**
 * 音频播放器的状态。
 */
public enum AudioPlayerState {

    /** 没有曲目。 */
    EMPTY,

    /** 正在后台打开/解码。 */
    LOADING,

    /** 已就绪，可以播放。 */
    READY,

    /** 正在播放。 */
    PLAYING,

    /** 已暂停，保留当前位置。 */
    PAUSED,

    /** 播放到末尾。 */
    ENDED,

    /** 打开或播放失败。 */
    ERROR
}
