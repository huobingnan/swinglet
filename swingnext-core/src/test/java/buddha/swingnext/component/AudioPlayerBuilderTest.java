package buddha.swingnext.component;

import buddha.swingnext.SwingNext;
import org.junit.jupiter.api.Test;

import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AudioPlayerBuilderTest {

    @Test
    void buildsNativeAudioPlayer() {
        JAudioPlayer player = SwingNext.audioPlayer()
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
    void rejectsVolumeOutsideRange() {
        assertThrows(IllegalArgumentException.class, () -> SwingNext.audioPlayer().volume(-0.1f));
        assertThrows(IllegalArgumentException.class, () -> SwingNext.audioPlayer().volume(1.1f));
    }
}
