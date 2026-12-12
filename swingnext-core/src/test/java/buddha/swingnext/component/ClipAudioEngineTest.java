package buddha.swingnext.component;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClipAudioEngineTest {

    @Test
    void opensGeneratedWavAndSeeks() throws Exception {
        File file = createWav(Duration.ofSeconds(1));
        ClipAudioEngine engine = new ClipAudioEngine();
        try {
            try {
                engine.open(file);
            } catch (AudioPlayerException ex) {
                Assumptions.assumeTrue(false, "当前环境没有可用音频线：" + ex.getMessage());
            }

            assertNotNull(engine.duration());
            assertTrue(engine.duration().toMillis() >= 900);

            engine.seek(Duration.ofMillis(400));
            assertTrue(engine.position().toMillis() >= 300);
            assertFalse(engine.isPlaying());

            engine.setVolume(0.5f);
            engine.setMuted(true);
            engine.setMuted(false);
            engine.setLoop(true);
            engine.setLoop(false);
        } finally {
            engine.close();
        }
    }

    @Test
    void filtersKnownAudioExtensions() throws Exception {
        File wav = createWav(Duration.ofMillis(100));
        File text = File.createTempFile("swingnext-audio", ".txt");
        text.deleteOnExit();

        assertTrue(AudioFileFilter.isAudio(wav));
        assertFalse(AudioFileFilter.isAudio(text));
    }

    private static File createWav(Duration duration) throws Exception {
        int sampleRate = 44_100;
        int frames = (int) (sampleRate * duration.toMillis() / 1000);
        byte[] data = new byte[frames * 2];
        for (int i = 0; i < frames; i++) {
            short value = (short) (Math.sin(2 * Math.PI * 440 * i / sampleRate) * 8_000);
            data[i * 2] = (byte) (value & 0xFF);
            data[i * 2 + 1] = (byte) ((value >> 8) & 0xFF);
        }
        AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
        try (AudioInputStream stream = new AudioInputStream(
                new ByteArrayInputStream(data), format, frames)) {
            File file = File.createTempFile("swingnext-audio", ".wav");
            file.deleteOnExit();
            AudioSystem.write(stream, AudioFileFormat.Type.WAVE, file);
            return file;
        }
    }
}
