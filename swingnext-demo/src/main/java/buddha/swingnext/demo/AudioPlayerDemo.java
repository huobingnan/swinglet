package buddha.swingnext.demo;

import buddha.swingnext.SwingNext;
import buddha.swingnext.component.AudioTrack;
import buddha.swingnext.component.JAudioPlayer;

import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;

/**
 * 音频播放器示例。
 */
public final class AudioPlayerDemo {

    private AudioPlayerDemo() {
    }

    public static void main(String[] args) throws Exception {
        SwingNext.install();
        File file = AudioDemoAudio.ensureDemoFile();
        SwingNext.onEdt(() -> show(file));
    }

    private static void show(File file) {
        JAudioPlayer player = createPlayer(file);

        JLabel hint = SwingNext.label("WAV / AU / AIFF 开箱即用；MP3 需安装 SPI")
                .caption()
                .build();

        JPanel openRow = SwingNext.hBox(8)
                .add(SwingNext.button("打开音频…")
                        .onClick(event -> chooseFile(player))
                        .build())
                .add(hint)
                .build();

        JPanel content = SwingNext.panel("fill, insets 16", "[grow,fill]", "[]12[]")
                .add(player, "growx, wrap")
                .add(openRow, "growx")
                .build();

        SwingNext.frame("swingnext · AudioPlayer")
                .size(820, 210)
                .center()
                .content(content)
                .show();
    }

    static JAudioPlayer createPlayer(File file) {
        AudioTrack track = new AudioTrack(
                file.getAbsoluteFile().toURI(),
                "Midnight City",
                "M83",
                "Hurry Up, We're Dreaming",
                null);

        return SwingNext.audioPlayer(track)
                .volume(0.8f)
                .build();
    }

    private static void chooseFile(JAudioPlayer player) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter(
                "音频文件 (wav, au, aiff, mp3)", "wav", "au", "aiff", "aif", "mp3"));
        if (chooser.showOpenDialog(player) == JFileChooser.APPROVE_OPTION) {
            player.open(chooser.getSelectedFile());
        }
    }
}
