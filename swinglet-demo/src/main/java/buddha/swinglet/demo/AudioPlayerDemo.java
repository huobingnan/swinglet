package buddha.swinglet.demo;

import buddha.swinglet.Swinglet;
import buddha.swinglet.component.AudioTrack;
import buddha.swinglet.component.JAudioPlayer;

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
        Swinglet.install();
        File file = AudioDemoAudio.ensureDemoFile();
        Swinglet.onEdt(() -> show(file));
    }

    private static void show(File file) {
        JAudioPlayer bar = createBarPlayer(file);
        JAudioPlayer compact = createCompactPlayer(file);

        JLabel hint = Swinglet.label("WAV / AU / AIFF 开箱即用；MP3 需安装 SPI")
                .caption()
                .build();

        JPanel openRow = Swinglet.hBox(8)
                .add(Swinglet.button("打开音频…")
                        .onClick(event -> chooseFile(bar, compact))
                        .build())
                .add(hint)
                .build();

        JPanel content = Swinglet.panel("fill, insets 16", "[grow,fill]",
                        "[]6[]14[]6[]14[]")
                .add(Swinglet.label("BAR + 波形").caption(), "growx, wrap")
                .add(bar, "growx, wrap")
                .add(Swinglet.label("COMPACT + 波形").caption(), "growx, wrap")
                .add(compact, "w 380!, alignx left, wrap")
                .add(openRow, "growx")
                .build();

        Swinglet.frame("swinglet · AudioPlayer")
                .size(820, 340)
                .center()
                .content(content)
                .show();
    }

    static JAudioPlayer createBarPlayer(File file) {
        return Swinglet.audioPlayer(track(file))
                .volume(0.8f)
                .waveform(true)
                .build();
    }

    static JAudioPlayer createCompactPlayer(File file) {
        return Swinglet.audioPlayer(track(file))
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
