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
 * 音频播放器示例：完整条 + 紧凑条，均开启波形。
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
        JAudioPlayer bar = createBarPlayer(file);
        JAudioPlayer compact = createCompactPlayer(file);

        JLabel hint = SwingNext.label("WAV / AU / AIFF 开箱即用；MP3 需安装 SPI")
                .caption()
                .build();

        JPanel openRow = SwingNext.hBox(8)
                .add(SwingNext.button("打开音频…")
                        .onClick(event -> chooseFile(bar, compact))
                        .build())
                .add(hint)
                .build();

        JPanel content = SwingNext.panel("fill, insets 16", "[grow,fill]",
                        "[]6[]14[]6[]14[]")
                .add(SwingNext.label("BAR + 波形").caption(), "growx, wrap")
                .add(bar, "growx, wrap")
                .add(SwingNext.label("COMPACT + 波形").caption(), "growx, wrap")
                .add(compact, "w 380!, alignx left, wrap")
                .add(openRow, "growx")
                .build();

        SwingNext.frame("swingnext · AudioPlayer")
                .size(820, 340)
                .center()
                .content(content)
                .show();
    }

    static JAudioPlayer createBarPlayer(File file) {
        return SwingNext.audioPlayer(track(file))
                .volume(0.8f)
                .waveform(true)
                .build();
    }

    static JAudioPlayer createCompactPlayer(File file) {
        return SwingNext.audioPlayer(track(file))
                .compact()
                .volume(0.8f)
                .waveform(true)
                .build();
    }

    private static AudioTrack track(File file) {
        return new AudioTrack(
                file.getAbsoluteFile().toURI(),
                "Midnight City",
                "M83",
                "Hurry Up, We're Dreaming",
                null);
    }

    private static void chooseFile(JAudioPlayer bar, JAudioPlayer compact) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter(
                "音频文件 (wav, au, aiff, mp3)", "wav", "au", "aiff", "aif", "mp3"));
        if (chooser.showOpenDialog(bar) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            bar.open(file);
            compact.open(file);
        }
    }
}
