package buddha.swinglet.icon.antd;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.swing.Icon;
import javax.swing.JLabel;
import javax.xml.parsers.DocumentBuilderFactory;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AntdIconsTest {

    private static final String RESOURCE_ROOT = "buddha/swinglet/icon/antd/";
    private static final String SVG_NAMESPACE = "http://www.w3.org/2000/svg";
    private static final Set<String> ALLOWED_PAINTS =
            Set.of("none", "currentColor", "transparent", "inherit");
    private static final Pattern HARD_CODED_COLOR =
            Pattern.compile("#[0-9a-fA-F]{3,8}\\b|\\brgba?\\(");

    @Test
    void catalogContainsAllSingleColorAntDesignIcons() {
        assertEquals(447, AntdIcons.Outlined.values().length);
        assertEquals(251, AntdIcons.Filled.values().length);
    }

    @Test
    void everyIconLoadsRendersAndUsesNormalizedResource() throws Exception {
        for (AntdIcons.Outlined icon : AntdIcons.Outlined.values()) {
            verifyIcon("outlined", icon.sourceName(), icon.icon(), icon.icon(16), icon.icon(24));
        }
        for (AntdIcons.Filled icon : AntdIcons.Filled.values()) {
            verifyIcon("filled", icon.sourceName(), icon.icon(), icon.icon(16), icon.icon(24));
        }
    }

    @Test
    void outlineAndFilledIconsFollowComponentForeground() {
        assertFollowsForeground(AntdIcons.Outlined.HOME.icon(64));
        assertFollowsForeground(AntdIcons.Filled.STAR.icon(64));
    }

    @Test
    void rejectsNonPositiveSizes() {
        assertThrows(IllegalArgumentException.class, () -> AntdIcons.Outlined.HOME.icon(0));
        assertThrows(IllegalArgumentException.class, () -> AntdIcons.Outlined.HOME.icon(-1));
        assertThrows(IllegalArgumentException.class, () -> AntdIcons.Filled.STAR.icon(0));
    }

    @Test
    void bundlesAntDesignLicense() throws Exception {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(
                "META-INF/licenses/ant-design-icons-LICENSE.txt")) {
            assertNotNull(input);
            String license = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            assertTrue(license.contains("MIT LICENSE"));
            assertTrue(license.contains("Ant UED"));
        }
    }

    private static void verifyIcon(
            String style, String sourceName, Icon icon, Icon sizedIcon, Icon size24Icon)
            throws Exception {
        String context = style + "/" + sourceName;

        assertEquals(icon.getIconWidth(), icon.getIconHeight(), context);
        assertEquals(sizedIcon.getIconWidth(), sizedIcon.getIconHeight(), context);
        assertEquals(size24Icon.getIconWidth(), icon.getIconWidth(), context);
        assertTrue(sizedIcon.getIconWidth() > 0, context);
        assertTrue(sizedIcon.getIconWidth() < icon.getIconWidth(), context);
        assertTrue(hasVisiblePixel(render(icon, null)), "No visible pixels: " + context);
        assertTrue(hasVisiblePixel(render(sizedIcon, null)), "No visible pixels: " + context);

        verifyNormalizedResource(style, sourceName);
    }

    private static void verifyNormalizedResource(String style, String sourceName)
            throws Exception {
        String resource = RESOURCE_ROOT + style + "/" + sourceName + ".svg";
        try (InputStream input = AntdIconsTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input, "Missing resource " + resource);
            String svg = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            assertFalse(HARD_CODED_COLOR.matcher(svg).find(), "Hard-coded color in " + resource);
        }
        try (InputStream input = AntdIconsTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(input);
            Document document = DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(input);
            Element root = document.getDocumentElement();
            assertEquals("svg", root.getTagName(), resource);
            assertEquals(SVG_NAMESPACE, root.getAttribute("xmlns"), resource);
            assertEquals("24", root.getAttribute("width"), resource);
            assertEquals("24", root.getAttribute("height"), resource);
            assertEquals("currentColor", root.getAttribute("fill"), resource);
            requireSquareViewBox(root.getAttribute("viewBox"), resource);
            validateElements(root, resource);
            NodeList children = root.getElementsByTagName("*");
            for (int i = 0; i < children.getLength(); i++) {
                validateElements((Element) children.item(i), resource);
            }
        }
    }

    private static void validateElements(Element element, String resource) {
        assertFalse(element.hasAttribute("focusable"), resource);
        assertTrue(!element.hasAttribute("style") || element.getAttribute("style").isBlank(),
                resource);
        if ("style".equals(element.getTagName())) {
            assertTrue(element.getTextContent().isBlank(), resource);
        }
        for (String attribute : List.of("fill", "stroke")) {
            if (element.hasAttribute(attribute)) {
                String value = element.getAttribute(attribute).trim();
                assertTrue(value.isEmpty() || ALLOWED_PAINTS.contains(value),
                        "Hard-coded " + attribute + " in " + resource);
            }
        }
    }

    private static void requireSquareViewBox(String viewBox, String resource) {
        String[] parts = viewBox.trim().split("[\\s,]+");
        assertEquals(4, parts.length, resource);
        double width = Double.parseDouble(parts[2]);
        double height = Double.parseDouble(parts[3]);
        assertTrue(width > 0 && height > 0 && Math.abs(width - height) < 1e-9, resource);
    }

    private static void assertFollowsForeground(Icon icon) {
        assertOpaqueColor(icon, Color.RED, "red");
        assertOpaqueColor(icon, Color.GREEN, "green");
    }

    private static void assertOpaqueColor(Icon icon, Color foreground, String label) {
        JLabel component = new JLabel();
        component.setForeground(foreground);
        BufferedImage image = render(icon, component);
        int requiredRgb = foreground.getRGB() & 0x00FFFFFF;
        int opaquePixels = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                if ((argb >>> 24) == 0xFF) {
                    assertEquals(requiredRgb, argb & 0x00FFFFFF,
                            "Icon did not follow " + label + " foreground");
                    opaquePixels++;
                }
            }
        }
        assertTrue(opaquePixels > 0, "No opaque pixels for " + label);
    }

    private static boolean hasVisiblePixel(BufferedImage image) {
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    return true;
                }
            }
        }
        return false;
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
}
