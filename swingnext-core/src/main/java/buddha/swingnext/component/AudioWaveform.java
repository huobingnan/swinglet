package buddha.swingnext.component;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;

/**
 * 从音频文件提取波形峰值，供进度条绘制。
 */
final class AudioWaveform {

    private AudioWaveform() {
    }

    /**
     * 提取归一化波形。
     *
     * @param file 音频文件
     * @param bars 期望的柱数
     * @return 0..1 的峰值数组；无法提取时返回 {@code null}
     */
    static double[] extract(File file, int bars) {
        int barCount = Math.max(8, bars);
        AudioInputStream source = null;
        AudioInputStream converted = null;
        try {
            source = AudioSystem.getAudioInputStream(file);
            AudioFormat base = source.getFormat();
            AudioFormat target = pcmFormat(base);
            AudioInputStream stream = source;
            if (!base.matches(target) && AudioSystem.isConversionSupported(target, base)) {
                converted = AudioSystem.getAudioInputStream(target, source);
                stream = converted;
            }

            AudioFormat format = stream.getFormat();
            if (format.getEncoding() != AudioFormat.Encoding.PCM_SIGNED
                    || format.getSampleSizeInBits() != 16
                    || format.getFrameSize() <= 0
                    || format.getChannels() <= 0) {
                return null;
            }

            long totalFrames = stream.getFrameLength();
            if (totalFrames <= 0) {
                totalFrames = source.getFrameLength();
            }
            if (totalFrames <= 0) {
                return null;
            }

            int frameSize = format.getFrameSize();
            int channels = format.getChannels();
            double[] peaks = new double[barCount];
            byte[] buffer = new byte[frameSize * 4096];
            int carry = 0;
            long frameIndex = 0;
            int read;
            while ((read = stream.read(buffer, carry, buffer.length - carry)) != -1) {
                if (Thread.currentThread().isInterrupted()) {
                    return null;
                }
                if (read == 0) {
                    break;
                }
                int total = carry + read;
                int frames = total / frameSize;
                for (int frame = 0; frame < frames; frame++) {
                    int offset = frame * frameSize;
                    double peak = 0;
                    for (int channel = 0; channel < channels; channel++) {
                        int index = offset + channel * 2;
                        if (index + 1 >= total) {
                            break;
                        }
                        int sample = (short) ((buffer[index] & 0xFF)
                                | (buffer[index + 1] << 8));
                        peak = Math.max(peak, Math.abs(sample) / 32768.0);
                    }
                    int bucket = (int) (frameIndex * barCount / totalFrames);
                    if (bucket >= barCount) {
                        bucket = barCount - 1;
                    }
                    if (peak > peaks[bucket]) {
                        peaks[bucket] = peak;
                    }
                    frameIndex++;
                }

                int used = frames * frameSize;
                carry = total - used;
                if (carry > 0) {
                    System.arraycopy(buffer, used, buffer, 0, carry);
                }
            }

            if (frameIndex == 0) {
                return null;
            }
            double max = 0;
            for (double peak : peaks) {
                max = Math.max(max, peak);
            }
            if (max <= 0) {
                return null;
            }
            for (int i = 0; i < peaks.length; i++) {
                double value = Math.sqrt(peaks[i] / max);
                peaks[i] = Math.max(0.02, Math.min(1.0, value));
            }
            return peaks;
        } catch (UnsupportedAudioFileException | IOException | IllegalArgumentException ex) {
            return null;
        } finally {
            closeQuietly(converted);
            closeQuietly(source);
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

    private static void closeQuietly(AutoCloseable closeable) {
        if (closeable != null) {
            try {
                closeable.close();
            } catch (Exception ignored) {
                // 忽略流关闭失败
            }
        }
    }
}
