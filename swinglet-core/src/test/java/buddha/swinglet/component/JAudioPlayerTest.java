package buddha.swinglet.component;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.SwingUtilities;
import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JAudioPlayerTest {

    private JAudioPlayer player;
    private FakeAudioEngine engine;

    @AfterEach
    void tearDown() {
        if (player != null) {
            player.dispose();
        }
    }

    @Test
    void opensTrackAndBecomesReady() throws Exception {
        player = createPlayer(new FakeAudioEngine());
        // 状态回调来自不同线程（LOADING 在调用线程，READY 在 EDT），必须用线程安全的集合
        List<AudioPlayerState> states = new CopyOnWriteArrayList<>();
        player.addStateListener(states::add);

        player.open(AudioTrack.of(tempWav()));

        awaitState(AudioPlayerState.READY);
        assertEquals(Duration.ofMinutes(3), player.getDuration());
        assertTrue(states.contains(AudioPlayerState.LOADING));
        assertTrue(states.contains(AudioPlayerState.READY));
    }

    @Test
    void playsPausesAndStops() throws Exception {
        player = createPlayer(new FakeAudioEngine());
        player.open(AudioTrack.of(tempWav()));
        awaitState(AudioPlayerState.READY);

        player.play();
        assertEquals(AudioPlayerState.PLAYING, player.getState());
        assertTrue(engine.playing);

        player.pause();
        assertEquals(AudioPlayerState.PAUSED, player.getState());
        assertFalse(engine.playing);

        player.play();
        player.stop();
        assertEquals(AudioPlayerState.READY, player.getState());
        assertFalse(engine.playing);
        assertEquals(Duration.ZERO, player.getPosition());
    }

    @Test
    void autoplayStartsAfterLoad() throws Exception {
        player = createPlayer(new FakeAudioEngine());
        player.open(AudioTrack.of(tempWav()), true);

        awaitState(AudioPlayerState.PLAYING);
        assertTrue(engine.playing);
    }

    @Test
    void seekClampsToDuration() throws Exception {
        player = createPlayer(new FakeAudioEngine());
        player.open(AudioTrack.of(tempWav()));
        awaitState(AudioPlayerState.READY);

        player.seek(Duration.ofSeconds(5));
        assertEquals(Duration.ofSeconds(5), player.getPosition());
        assertEquals(Duration.ofSeconds(5), engine.position);

        player.seek(Duration.ofHours(1));
        assertEquals(Duration.ofMinutes(3), player.getPosition());
        assertEquals(Duration.ofMinutes(3), engine.position);
    }

    @Test
    void reportsLoadError() throws Exception {
        FakeAudioEngine failing = new FakeAudioEngine();
        failing.openError = new AudioPlayerException("boom");
        player = createPlayer(failing);
        AtomicReference<AudioPlayerException> error = new AtomicReference<>();
        player.addErrorListener(error::set);

        player.open(AudioTrack.of(tempWav()));

        awaitState(AudioPlayerState.ERROR);
        assertEquals("boom", error.get().getMessage());
    }

    @Test
    void volumeAndMuteAreForwardedToEngine() throws Exception {
        player = createPlayer(new FakeAudioEngine());
        player.open(AudioTrack.of(tempWav()));
        awaitState(AudioPlayerState.READY);

        player.setVolume(0.4f);
        assertEquals(0.4f, engine.volume, 0.001f);

        player.setMuted(true);
        assertTrue(engine.muted);
        assertTrue(player.isMuted());

        player.setMuted(false);
        assertFalse(engine.muted);
    }

    private JAudioPlayer createPlayer(FakeAudioEngine fake) {
        player = new JAudioPlayer(() -> {
            engine = fake;
            return fake;
        });
        return player;
    }

    private static File tempWav() throws IOException {
        File file = File.createTempFile("swinglet-audio", ".wav");
        file.deleteOnExit();
        return file;
    }

    private void awaitState(AudioPlayerState expected) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (System.nanoTime() < deadline) {
            SwingUtilities.invokeAndWait(() -> {
            });
            if (player.getState() == expected) {
                return;
            }
            Thread.sleep(10);
        }
        assertEquals(expected, player.getState());
    }
}
