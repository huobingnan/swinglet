package buddha.swinglet.icon;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import com.formdev.flatlaf.util.UIScale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.LookAndFeel;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SvgIconsTest {

    private static final int RED = Color.RED.getRGB();
    private static final int GREEN = Color.GREEN.getRGB();
    private static final int BLUE = Color.BLUE.getRGB();

    private LookAndFeel originalLookAndFeel;

    @BeforeEach
    void rememberLookAndFeel() {
        originalLookAndFeel = UIManager.getLookAndFeel();
    }

    @AfterEach
    void restoreLookAndFeel() throws Exception {
        if (originalLookAndFeel != null) {
            UIManager.setLookAndFeel(originalLookAndFeel);
        }
    }

    @Test
    void loadsClasspathIconAtIntrinsicSize() {
        Icon icon = SvgIcons.resource("svgs/solid.svg");

        assertEquals(UIScale.scale(24), icon.getIconWidth());
        assertEquals(UIScale.scale(24), icon.getIconHeight());
        assertEquals(RED, centerPixel(icon, null));
    }

    @Test
    void acceptsLeadingSlashAndExplicitClassLoader() {
        Icon plain = SvgIcons.resource("svgs/solid.svg");
        Icon leadingSlash = SvgIcons.resource("/svgs/solid.svg");
        Icon explicitLoader = SvgIcons.resource(
                "/svgs/solid.svg", SvgIconsTest.class.getClassLoader());
        Icon explicitLoaderAndSize = SvgIcons.resource(
                "svgs/solid.svg", 20, 20, SvgIconsTest.class.getClassLoader());

        assertEquals(plain.getIconWidth(), leadingSlash.getIconWidth());
        assertEquals(plain.getIconWidth(), explicitLoader.getIconWidth());
        assertEquals(UIScale.scale(20), explicitLoaderAndSize.getIconWidth());
        assertEquals(RED, centerPixel(leadingSlash, null));
    }

    @Test
    void scalesIconToRequestedLogicalSize() {
        Icon icon = SvgIcons.resource("svgs/solid.svg", 32, 32);

        assertEquals(UIScale.scale(32), icon.getIconWidth());
        assertEquals(UIScale.scale(32), icon.getIconHeight());
        assertEquals(RED, centerPixel(icon, null));
    }

    @Test
    void scalesWidthAndHeightIndependently() {
        Icon intrinsic = SvgIcons.resource("svgs/wide.svg");
        Icon resized = SvgIcons.resource("svgs/wide.svg", 64, 16);

        assertEquals(UIScale.scale(48), intrinsic.getIconWidth());
        assertEquals(UIScale.scale(24), intrinsic.getIconHeight());
        assertEquals(GREEN, centerPixel(intrinsic, null));
        assertEquals(UIScale.scale(64), resized.getIconWidth());
        assertEquals(UIScale.scale(16), resized.getIconHeight());
        assertEquals(GREEN, centerPixel(resized, null));
    }

    @Test
    void currentColorFollowsPaintingComponentForeground() {
        Icon icon = SvgIcons.resource("svgs/current-color.svg");
        JLabel label = new JLabel();
        label.setForeground(new Color(0x123456));

        assertEquals(0xFF123456, centerPixel(icon, label));

        label.setForeground(new Color(0xABCDEF));
        assertEquals(0xFFABCDEF, centerPixel(icon, label));
    }

    @Test
    void resourceIconUsesDarkVariantAndUpdatesWhenThemeChanges() throws Exception {
        installLookAndFeel(new FlatLightLaf());
        Icon icon = SvgIcons.resource("svgs/theme.svg");
        assertEquals(RED, centerPixel(icon, null));

        installLookAndFeel(new FlatDarkLaf());
        assertEquals(BLUE, centerPixel(icon, null));

        installLookAndFeel(new FlatLightLaf());
        assertEquals(RED, centerPixel(icon, null));
    }

    @Test
    void resourceIconFallsBackToLightVariantInDarkTheme() throws Exception {
        installLookAndFeel(new FlatDarkLaf());

        Icon icon = SvgIcons.resource("svgs/light-only.svg");

        assertEquals(GREEN, centerPixel(icon, null));
    }

    @Test
    void urlAndFileIconsDoNotSelectDarkVariantAutomatically(@TempDir Path tempDir)
            throws Exception {
        Path lightFile = copyResource("svgs/theme.svg", tempDir.resolve("theme.svg"));
        copyResource("svgs/theme_dark.svg", tempDir.resolve("theme_dark.svg"));
        installLookAndFeel(new FlatDarkLaf());

        Icon fileIcon = SvgIcons.of(lightFile);
        Icon urlIcon = SvgIcons.of(lightFile.toUri().toURL());
        Icon resizedFile = SvgIcons.of(lightFile, 16, 16);
        Icon resizedUrl = SvgIcons.of(lightFile.toUri().toURL(), 16, 16);

        assertEquals(RED, centerPixel(fileIcon, null));
        assertEquals(RED, centerPixel(urlIcon, null));
        assertEquals(RED, centerPixel(resizedFile, null));
        assertEquals(RED, centerPixel(resizedUrl, null));
        assertEquals(UIScale.scale(16), resizedFile.getIconWidth());
        assertEquals(UIScale.scale(16), resizedUrl.getIconWidth());
    }

    @Test
    void paintsNothingWhenThemeVariantBecomesUnavailableAfterCreation() throws Exception {
        installLookAndFeel(new FlatLightLaf());
        Icon icon = SvgIcons.resource("svgs/fragile.svg", 24, 24);
        assertEquals(RED, centerPixel(icon, null));

        installLookAndFeel(new FlatDarkLaf());
        BufferedImage image = render(icon, null);

        assertEquals(0, image.getRGB(image.getWidth() / 2, image.getHeight() / 2) >>> 24);
    }

    @Test
    void rejectsMissingAndBrokenResources() {
        IllegalArgumentException missing = assertThrows(
                IllegalArgumentException.class,
                () -> SvgIcons.resource("svgs/missing.svg"));
        IllegalArgumentException broken = assertThrows(
                IllegalArgumentException.class,
                () -> SvgIcons.resource("svgs/broken.svg"));

        assertTrue(missing.getMessage().contains("svgs/missing.svg"));
        assertTrue(broken.getMessage().contains("svgs/broken.svg"));
        assertNull(missing.getCause());
        assertNull(broken.getCause());
    }

    @Test
    void rejectsMissingAndBrokenFilesAndUrls(@TempDir Path tempDir) throws Exception {
        Path brokenFile = copyResource("svgs/broken.svg", tempDir.resolve("broken.svg"));
        Path missingFile = tempDir.resolve("missing.svg");

        assertThrows(IllegalArgumentException.class, () -> SvgIcons.of(brokenFile));
        assertThrows(IllegalArgumentException.class, () -> SvgIcons.of(brokenFile, 24, 24));
        assertThrows(IllegalArgumentException.class, () -> SvgIcons.of(missingFile));
        assertThrows(IllegalArgumentException.class,
                () -> SvgIcons.of(missingFile.toUri().toURL()));
        assertThrows(IllegalArgumentException.class,
                () -> SvgIcons.of(brokenFile.toUri().toURL(), 24, 24));
    }

    @Test
    void rejectsInvalidNamesSizesAndNullArguments(@TempDir Path tempDir) throws Exception {
        URL url = tempDir.resolve("solid.svg").toUri().toURL();
        Path path = tempDir.resolve("solid.svg");

        assertThrows(IllegalArgumentException.class, () -> SvgIcons.resource(""));
        assertThrows(IllegalArgumentException.class, () -> SvgIcons.resource("/"));
        assertThrows(IllegalArgumentException.class, () -> SvgIcons.resource("svgs/solid.svg", 0, 24));
        assertThrows(IllegalArgumentException.class, () -> SvgIcons.resource("svgs/solid.svg", 24, -1));
        assertThrows(IllegalArgumentException.class, () -> SvgIcons.of(url, -1, 24));
        assertThrows(IllegalArgumentException.class, () -> SvgIcons.of(path, 24, 0));

        assertThrows(NullPointerException.class, () -> SvgIcons.resource(null));
        assertThrows(NullPointerException.class,
                () -> SvgIcons.resource("svgs/solid.svg", (ClassLoader) null));
        assertThrows(NullPointerException.class,
                () -> SvgIcons.resource("svgs/solid.svg", 24, 24, null));
        assertThrows(NullPointerException.class, () -> SvgIcons.of((URL) null));
        assertThrows(NullPointerException.class, () -> SvgIcons.of((Path) null));
    }

    private static void installLookAndFeel(LookAndFeel lookAndFeel) throws Exception {
        UIManager.setLookAndFeel(lookAndFeel);
    }

    private static int centerPixel(Icon icon, Component component) {
        BufferedImage image = render(icon, component);
        return image.getRGB(image.getWidth() / 2, image.getHeight() / 2);
    }

    private static BufferedImage render(Icon icon, Component component) {
        int width = Math.max(1, icon.getIconWidth());
        int height = Math.max(1, icon.getIconHeight());
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        try {
            icon.paintIcon(component, graphics, 0, 0);
        } finally {
            graphics.dispose();
        }
        return image;
    }

    private static Path copyResource(String resource, Path target) throws IOException {
        try (InputStream input = SvgIconsTest.class.getResourceAsStream("/" + resource)) {
            if (input == null) {
                throw new IOException("Missing test resource: " + resource);
            }
            Files.copy(input, target);
            return target;
        }
    }
}
