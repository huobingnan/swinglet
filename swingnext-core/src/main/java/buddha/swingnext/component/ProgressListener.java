package buddha.swingnext.component;

import java.time.Duration;

/**
 * 播放进度回调。
 *
 * <p>回调在 EDT 上执行，频率约 20Hz；实现应保持轻量，不要做重计算。</p>
 */
@FunctionalInterface
public interface ProgressListener {

    /**
     * @param position 当前位置
     * @param duration 总时长；未知时为 {@code null}
     */
    void progressChanged(Duration position, Duration duration);
}
