package buddha.swinglet.component;

import buddha.swinglet.builder.AudioPlayerBuilder;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AudioPlayerBuilderTest {

    @Test
    void buildsNativeAudioPlayer() {
        JAudioPlayer player = new AudioPlayerBuilder()
                .volume(0.35f)
                .loop(true)
                .muted(true)
                .accent(new Color(0x123456))
                .build();

        assertInstanceOf(JAudioPlayer.class, player);
        assertEquals(0.35f, player.getVolume(), 0.001f);
        assertEquals(true, player.isLoop());
        assertEquals(true, player.isMuted());
        assertEquals(new Color(0x123456), player.getAccent());
        assertEquals(AudioPlayerState.EMPTY, player.getState());
    }

    @Test
    void buildsCompactPlayerWithWaveform() {
        JAudioPlayer player = new AudioPlayerBuilder()
                .compact()
                .waveform(true)
                .build();

        assertEquals(AudioPlayerLayout.COMPACT, player.getPlayerLayout());
        assertTrue(player.isWaveformVisible());
        assertTrue(player.getPreferredSize().height < 80);
    }

    @Test
    void rejectsVolumeOutsideRange() {
        assertThrows(IllegalArgumentException.class, () -> new AudioPlayerBuilder().volume(-0.1f));
        assertThrows(IllegalArgumentException.class, () -> new AudioPlayerBuilder().volume(1.1f));
    }
}
