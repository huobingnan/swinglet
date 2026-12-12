package buddha.swingnext.component;

import org.junit.jupiter.api.Test;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AudioWaveformTest {

    @Test
    void extractsNormalizedPeaks() throws Exception {
        File file = createHalfToneHalfSilence();

        double[] waveform = AudioWaveform.extract(file, 64);

        assertNotNull(waveform);
        assertEquals(64, waveform.length);
        double max = 0;
        double min = 1;
        for (double value : waveform) {
            max = Math.max(max, value);
            min = Math.min(min, value);
            assertTrue(value >= 0 && value <= 1);
        }
        assertTrue(max > 0.9);
        assertTrue(min <= 0.05);
    }

    private static File createHalfToneHalfSilence() throws Exception {
        int sampleRate = 44_100;
        int frames = sampleRate;
        byte[] data = new byte[frames * 2];
        for (int i = 0; i < frames / 2; i++) {
            short sample = (short) (Math.sin(2 * Math.PI * 440 * i / sampleRate) * 12_000);
            data[i * 2] = (byte) (sample & 0xFF);
            data[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
        }
        AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
        try (AudioInputStream stream = new AudioInputStream(
                new ByteArrayInputStream(data), format, frames)) {
            File file = File.createTempFile("swingnext-waveform", ".wav");
            file.deleteOnExit();
            AudioSystem.write(stream, AudioFileFormat.Type.WAVE, file);
            return file;
        }
    }
}
