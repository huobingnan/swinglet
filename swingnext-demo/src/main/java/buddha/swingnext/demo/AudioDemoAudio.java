package buddha.swingnext.demo;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.File;

/**
 * 为音频播放器 demo 生成一段短旋律，避免提交二进制音频资源。
 */
final class AudioDemoAudio {

    private static final int SAMPLE_RATE = 44_100;
    private static final double[] NOTES = {440.0, 554.37, 659.25, 880.0, 659.25, 554.37};

    private AudioDemoAudio() {
    }

    static File ensureDemoFile() throws Exception {
        File file = new File("build/audio-demo.wav");
        if (file.isFile() && file.length() > 0) {
            return file;
        }
        File parent = file.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }

        double noteSeconds = 1.2;
        int noteFrames = (int) (SAMPLE_RATE * noteSeconds);
        int repetitions = 4;
        int totalFrames = noteFrames * NOTES.length * repetitions;
        byte[] data = new byte[totalFrames * 2];

        int frame = 0;
        int noteIndex = 0;
        for (int repetition = 0; repetition < repetitions; repetition++) {
            for (double frequency : NOTES) {
                double amplitude = 0.10 + 0.10 * ((noteIndex + repetition) % 3);
                for (int i = 0; i < noteFrames; i++, frame++) {
                    double envelope = Math.min(1.0, Math.min(i / (SAMPLE_RATE * 0.02),
                            (noteFrames - i) / (SAMPLE_RATE * 0.05)));
                    double value = Math.sin(2 * Math.PI * frequency * i / SAMPLE_RATE)
                            * amplitude * envelope;
                    short sample = (short) (value * Short.MAX_VALUE);
                    data[frame * 2] = (byte) (sample & 0xFF);
                    data[frame * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
                }
                noteIndex++;
            }
        }

        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        try (AudioInputStream stream = new AudioInputStream(
                new ByteArrayInputStream(data), format, totalFrames)) {
            AudioSystem.write(stream, AudioFileFormat.Type.WAVE, file);
        }
        return file;
    }
}
