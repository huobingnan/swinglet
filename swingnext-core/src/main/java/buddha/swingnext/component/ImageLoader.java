package buddha.swingnext.component;

import javax.imageio.ImageIO;
import javax.swing.SwingWorker;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * 后台加载图片，避免阻塞 EDT。
 */
final class ImageLoader {

    private ImageLoader() {
    }

    static SwingWorker<BufferedImage, Void> load(File file,
                                                Consumer<BufferedImage> onSuccess,
                                                Consumer<Throwable> onError) {
        SwingWorker<BufferedImage, Void> worker = new SwingWorker<>() {
            @Override
            protected BufferedImage doInBackground() throws Exception {
                BufferedImage image = ImageIO.read(file);
                if (image == null) {
                    throw new IOException("不支持的图片格式");
                }
                return image;
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (CancellationException ex) {
                    // 已被新的加载任务取消
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    onError.accept(ex.getCause() == null ? ex : ex.getCause());
                } catch (Exception ex) {
                    onError.accept(ex);
                }
            }
        };
        worker.execute();
        return worker;
    }
}
