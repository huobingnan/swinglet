package buddha.swingnext.component;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;
import java.time.Duration;

/**
 * 基于 {@link Clip} 的播放引擎。
 *
 * <p>实现简单、暂停/seek/循环可靠；代价是整个音频会解码进内存，适合普通歌曲和音效，
 * 不适合超长播客。后续可以用流式引擎替换本实现。</p>
 */
final class ClipAudioEngine implements AudioEngine {

    private Clip clip;
    private Duration duration;
    private FloatControl gainControl;
    private FloatControl volumeControl;
    private float volume = 0.8f;
    private boolean muted;
    private boolean loop;

    @Override
    public void open(File file) throws AudioPlayerException {
        close();

        AudioInputStream source = null;
        AudioInputStream converted = null;
        Clip created = null;
        try {
            source = AudioSystem.getAudioInputStream(file);
            AudioFormat base = source.getFormat();
            AudioFormat target = pcmFormat(base);
            AudioInputStream stream = source;
            if (!base.matches(target) && AudioSystem.isConversionSupported(target, base)) {
                converted = AudioSystem.getAudioInputStream(target, source);
                stream = converted;
            }

            created = AudioSystem.getClip();
            created.open(stream);

            clip = created;
            long micros = created.getMicrosecondLength();
            duration = micros > 0 ? microsToDuration(micros) : null;
            gainControl = control(created, FloatControl.Type.MASTER_GAIN);
            volumeControl = gainControl == null
                    ? control(created, FloatControl.Type.VOLUME)
                    : null;
            applyVolume();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException
                 | IllegalArgumentException | SecurityException ex) {
            if (created != null) {
                try {
                    created.close();
                } catch (RuntimeException ignored) {
                    // 保留原始异常
                }
            }
            clip = null;
            duration = null;
            gainControl = null;
            volumeControl = null;
            throw new AudioPlayerException("无法打开音频文件：" + file.getName(), ex);
        } finally {
            closeQuietly(converted);
            closeQuietly(source);
        }
    }

    @Override
    public void play() {
        if (clip == null) {
            return;
        }
        if (loop) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            clip.start();
        }
    }

    @Override
    public void pause() {
        if (clip != null) {
            clip.stop();
        }
    }

    @Override
    public void stop() {
        if (clip != null) {
            clip.stop();
            clip.setMicrosecondPosition(0);
        }
    }

    @Override
    public void seek(Duration position) {
        if (clip == null || duration == null) {
            return;
        }
        Duration clamped = AudioTime.clamp(position, duration);
        clip.setMicrosecondPosition(clamped.toMillis() * 1000L);
    }

    @Override
    public void setVolume(float volume) {
        if (!Float.isFinite(volume)) {
            return;
        }
        this.volume = Math.max(0f, Math.min(1f, volume));
        applyVolume();
    }

    @Override
    public void setMuted(boolean muted) {
        this.muted = muted;
        applyVolume();
    }

    @Override
    public void setLoop(boolean loop) {
        if (this.loop == loop) {
            return;
        }
        this.loop = loop;
        if (clip == null || !clip.isRunning()) {
            return;
        }
        long position = clip.getMicrosecondPosition();
        clip.stop();
        clip.setMicrosecondPosition(position);
        if (loop) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            clip.start();
        }
    }

    @Override
    public Duration position() {
        if (clip == null) {
            return Duration.ZERO;
        }
        return microsToDuration(clip.getMicrosecondPosition());
    }

    @Override
    public Duration duration() {
        return duration;
    }

    @Override
    public boolean isPlaying() {
        return clip != null && clip.isRunning();
    }

    @Override
    public boolean isVolumeSupported() {
        return gainControl != null || volumeControl != null;
    }

    @Override
    public void close() {
        if (clip != null) {
            try {
                clip.stop();
                clip.close();
            } catch (RuntimeException ignored) {
                // 关闭失败不阻塞切换曲目
            }
        }
        clip = null;
        duration = null;
        gainControl = null;
        volumeControl = null;
    }

    private void applyVolume() {
        float effective = muted ? 0f : volume;
        if (gainControl != null) {
            float min = gainControl.getMinimum();
            float max = Math.min(gainControl.getMaximum(), 0f);
            float decibels = effective <= 0.0001f
                    ? min
                    : (float) (20 * Math.log10(effective));
            gainControl.setValue(Math.max(min, Math.min(max, decibels)));
        } else if (volumeControl != null) {
            float min = volumeControl.getMinimum();
            float max = volumeControl.getMaximum();
            volumeControl.setValue(Math.max(min, Math.min(max, effective)));
        }
    }

    private static AudioFormat pcmFormat(AudioFormat base) {
        return new AudioFormat(
                AudioFormat.Encoding.PCM_SIGNED,
                base.getSampleRate(),
                16,
                base.getChannels(),
                base.getChannels() * 2,
                base.getSampleRate(),
                false);
    }

    private static FloatControl control(Clip clip, FloatControl.Type type) {
        try {
            return clip.isControlSupported(type)
                    ? (FloatControl) clip.getControl(type)
                    : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static Duration microsToDuration(long micros) {
        return micros <= 0 ? Duration.ZERO : Duration.ofNanos(micros * 1000L);
    }

    private static void closeQuietly(AutoCloseable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (Exception ignored) {
            // 忽略流关闭失败
        }
    }
}
