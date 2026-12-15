package buddha.swinglet.icon.antd.tools;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 从解压后的 {@code @ant-design/icons-svg} 包生成 Ant Design 图标资源与 {@code AntdIcons}。
 */
public final class AntdIconGenerator {

    private static final String UPSTREAM_PACKAGE = "@ant-design/icons-svg";
    private static final String SVG_NAMESPACE = "http://www.w3.org/2000/svg";
    private static final String RESOURCE_ROOT = "buddha/swinglet/icon/antd";
    private static final String LICENSE_RESOURCE = "META-INF/licenses/ant-design-icons-LICENSE.txt";
    private static final int ICON_SIZE = 24;
    private static final Pattern PACKAGE_NAME = Pattern.compile(
            "\"name\"\\s*:\\s*\"@ant-design/icons-svg\"");
    private static final Pattern PACKAGE_VERSION = Pattern.compile(
            "\"version\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern ICON_NAME = Pattern.compile(
            "[a-z][a-z0-9]*(?:-[a-z0-9]+)*");
    private static final Pattern ENUM_NAME = Pattern.compile("[A-Z][A-Z0-9_]*");
    private static final Set<String> ALLOWED_ELEMENTS = Set.of(
            "svg", "g", "path", "circle", "ellipse", "rect", "line", "polyline",
            "polygon", "defs", "style");
    private static final Set<String> ALLOWED_PAINT_VALUES = Set.of(
            "none", "currentColor", "transparent", "inherit");
    private static final List<Style> STYLES = List.of(
            new Style("outlined", "Outlined"),
            new Style("filled", "Filled"));

    private AntdIconGenerator() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 2) {
            throw new IllegalArgumentException(
                    "Usage: AntdIconGenerator <unpacked @ant-design/icons-svg dir> "
                            + "<swinglet-icon-antd module dir>");
        }
        Path upstream = Path.of(args[0]).toAbsolutePath().normalize();
        Path module = Path.of(args[1]).toAbsolutePath().normalize();
        generate(upstream, module);
    }

    private static void generate(Path upstream, Path module) throws Exception {
        Path packageJson = requireFile(upstream.resolve("package.json"), "package.json");
        Path inlineSvg = upstream.resolve("inline-svg");
        if (!Files.isDirectory(inlineSvg)) {
            throw new IllegalArgumentException("Not an unpacked " + UPSTREAM_PACKAGE
                    + " package: missing " + inlineSvg);
        }

        String packageText = Files.readString(packageJson, StandardCharsets.UTF_8);
        if (!PACKAGE_NAME.matcher(packageText).find()) {
            throw new IllegalArgumentException("Expected upstream package " + UPSTREAM_PACKAGE);
        }
        Matcher versionMatcher = PACKAGE_VERSION.matcher(packageText);
        if (!versionMatcher.find()) {
            throw new IllegalArgumentException("Cannot find version in " + packageJson);
        }
        String version = versionMatcher.group(1);

        Map<Style, List<GeneratedIcon>> generated = new LinkedHashMap<>();
        for (Style style : STYLES) {
            generated.put(style, readIcons(inlineSvg.resolve(style.name()), style));
        }

        Path resourcesRoot = module.resolve("src/main/resources");
        Path generatedResources = resourcesRoot.resolve(RESOURCE_ROOT);
        for (Style style : STYLES) {
            Path styleDir = generatedResources.resolve(style.name());
            deleteRecursively(styleDir);
            Files.createDirectories(styleDir);
            for (GeneratedIcon icon : generated.get(style)) {
                Files.writeString(
                        styleDir.resolve(icon.sourceName() + ".svg"),
                        icon.svg(),
                        StandardCharsets.UTF_8);
            }
        }

        Path licenseTarget = resourcesRoot.resolve(LICENSE_RESOURCE);
        writeBundledLicense(licenseTarget);

        Path javaTarget = module.resolve(
                "src/main/java/buddha/swinglet/icon/antd/AntdIcons.java");
        Files.createDirectories(javaTarget.getParent());
        Files.writeString(javaTarget, generateJava(version, generated), StandardCharsets.UTF_8);

        System.out.printf(
                "Generated Ant Design Icons %s: %d outlined, %d filled%n",
                version,
                generated.get(STYLES.get(0)).size(),
                generated.get(STYLES.get(1)).size());
    }

    private static List<GeneratedIcon> readIcons(Path styleDir, Style style) throws Exception {
        if (!Files.isDirectory(styleDir)) {
            throw new IllegalArgumentException("Missing upstream style directory: " + styleDir);
        }

        List<Path> files;
        try (Stream<Path> paths = Files.list(styleDir)) {
            files = paths.filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(path -> path.getFileName().toString()))
                    .toList();
        }
        if (files.isEmpty()) {
            throw new IllegalArgumentException("No SVG icons in " + styleDir);
        }

        DocumentBuilder builder = newDocumentBuilder();
        List<GeneratedIcon> icons = new ArrayList<>();
        Set<String> enumNames = new HashSet<>();
        for (Path file : files) {
            String fileName = file.getFileName().toString();
            if (!fileName.endsWith(".svg")) {
                throw new IllegalArgumentException("Unexpected non-SVG file: " + file);
            }
            String sourceName = fileName.substring(0, fileName.length() - ".svg".length());
            if (!ICON_NAME.matcher(sourceName).matches()) {
                throw new IllegalArgumentException("Unsupported icon name: " + sourceName);
            }
            String enumName = sourceName.replace('-', '_').toUpperCase(Locale.ROOT);
            if (!ENUM_NAME.matcher(enumName).matches()) {
                throw new IllegalArgumentException("Unsupported Java enum name: " + enumName);
            }
            if (!enumNames.add(enumName)) {
                throw new IllegalArgumentException(
                        "Duplicate enum name in " + style.name() + ": " + enumName);
            }

            Document document;
            try {
                document = builder.parse(file.toFile());
            } catch (SAXException ex) {
                throw new IllegalArgumentException("Invalid SVG: " + file, ex);
            }
            normalize(document, file);
            icons.add(new GeneratedIcon(sourceName, enumName, serialize(document)));
        }
        return icons;
    }

    private static DocumentBuilder newDocumentBuilder() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setExpandEntityReferences(false);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setErrorHandler(new ErrorHandler() {
            @Override
            public void warning(SAXParseException exception) {
            }

            @Override
            public void error(SAXParseException exception) throws SAXException {
                throw exception;
            }

            @Override
            public void fatalError(SAXParseException exception) throws SAXException {
                throw exception;
            }
        });
        return builder;
    }

    private static void normalize(Document document, Path file) {
        Element root = document.getDocumentElement();
        if (!"svg".equals(root.getTagName())) {
            throw new IllegalArgumentException("Root element is not svg: " + file);
        }
        requireSquareViewBox(root.getAttribute("viewBox"), file);

        removeEmptyElements(document, "style");
        removeEmptyElements(document, "defs");

        root.setAttribute("xmlns", SVG_NAMESPACE);
        root.setAttribute("width", Integer.toString(ICON_SIZE));
        root.setAttribute("height", Integer.toString(ICON_SIZE));
        root.setAttribute("fill", "currentColor");
        root.removeAttribute("focusable");

        validateElementsAndPaints(root, file);
    }

    private static void requireSquareViewBox(String viewBox, Path file) {
        if (viewBox == null || viewBox.isBlank()) {
            throw new IllegalArgumentException("Missing viewBox: " + file);
        }
        String[] parts = viewBox.trim().split("[\\s,]+");
        if (parts.length != 4) {
            throw new IllegalArgumentException("Unsupported viewBox '" + viewBox + "': " + file);
        }
        try {
            double width = Double.parseDouble(parts[2]);
            double height = Double.parseDouble(parts[3]);
            if (width <= 0 || height <= 0 || Math.abs(width - height) > 1e-9) {
                throw new IllegalArgumentException(
                        "Icon viewBox must be square: " + viewBox + " (" + file + ")");
            }
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid viewBox '" + viewBox + "': " + file, ex);
        }
    }

    private static void removeEmptyElements(Document document, String tagName) {
        NodeList nodes = document.getElementsByTagName(tagName);
        List<Element> empty = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Element element = (Element) nodes.item(i);
            if (!hasElementChild(element) && element.getTextContent().isBlank()) {
                empty.add(element);
            }
        }
        for (Element element : empty) {
            Node parent = element.getParentNode();
            if (parent != null) {
                parent.removeChild(element);
            }
        }
    }

    private static boolean hasElementChild(Element element) {
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i).getNodeType() == Node.ELEMENT_NODE) {
                return true;
            }
        }
        return false;
    }

    private static void validateElementsAndPaints(Element root, Path file) {
        validateElement(root, file);
        NodeList children = root.getElementsByTagName("*");
        for (int i = 0; i < children.getLength(); i++) {
            validateElement((Element) children.item(i), file);
        }
    }

    private static void validateElement(Element element, Path file) {
        String tag = element.getTagName().toLowerCase(Locale.ROOT);
        if (!ALLOWED_ELEMENTS.contains(tag)) {
            throw new IllegalArgumentException(
                    "Unsupported SVG element <" + tag + ">: " + file);
        }
        validatePaintAttribute(element, "fill", file);
        validatePaintAttribute(element, "stroke", file);
        if (!"style".equals(tag) && element.hasAttribute("style")
                && !element.getAttribute("style").isBlank()) {
            throw new IllegalArgumentException("Inline CSS is not supported: " + file);
        }
        if ("style".equals(tag) && !element.getTextContent().isBlank()) {
            throw new IllegalArgumentException("Non-empty <style> is not supported: " + file);
        }
    }

    private static void validatePaintAttribute(
            Element element, String attribute, Path file) {
        if (!element.hasAttribute(attribute)) {
            return;
        }
        String value = element.getAttribute(attribute).trim();
        if (!value.isEmpty() && !ALLOWED_PAINT_VALUES.contains(value)) {
            throw new IllegalArgumentException(
                    "Hard-coded " + attribute + " value '" + value + "' in " + file);
        }
    }

    private static String serialize(Document document) throws TransformerException {
        TransformerFactory factory = TransformerFactory.newInstance();
        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
        transformer.setOutputProperty(
                "{http://xml.apache.org/xslt}indent-amount", "2");
        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(writer));
        String xml = writer.toString();
        return xml.endsWith("\n") ? xml : xml + "\n";
    }

    private static String generateJava(
            String upstreamVersion, Map<Style, List<GeneratedIcon>> generated) {
        StringBuilder out = new StringBuilder();
        out.append("// Generated by AntdIconGenerator from ")
                .append(UPSTREAM_PACKAGE)
                .append(' ')
                .append(upstreamVersion)
                .append(". Do not edit.\n");
        out.append("package buddha.swinglet.icon.antd;\n\n");
        out.append("import javax.swing.Icon;\n\n");
        out.append("/**\n");
        out.append(" * Ant Design Icons 图标目录。\n");
        out.append(" *\n");
        out.append(" * <p>图标资源来自 {@code ")
                .append(UPSTREAM_PACKAGE)
                .append("} ")
                .append(upstreamVersion)
                .append("，按 MIT 许可使用。\n");
        out.append(" * 每个常量的 {@code icon(...)} 方法都返回标准的 {@link Icon}，颜色跟随绘制组件的\n");
        out.append(" * 前景色，尺寸按逻辑像素由 FlatLaf 缩放。</p>\n");
        out.append(" */\n");
        out.append("public final class AntdIcons {\n\n");
        out.append("    private AntdIcons() {\n");
        out.append("    }\n");

        for (Style style : STYLES) {
            List<GeneratedIcon> icons = generated.get(style);
            out.append("\n    /**\n");
            out.append("     * Ant Design Icons ")
                    .append(style.enumName())
                    .append(" 风格，共 ")
                    .append(icons.size())
                    .append(" 个图标。\n");
            out.append("     */\n");
            out.append("    public enum ")
                    .append(style.enumName())
                    .append(" {\n");
            for (int i = 0; i < icons.size(); i++) {
                GeneratedIcon icon = icons.get(i);
                out.append("        ")
                        .append(icon.enumName())
                        .append("(\"")
                        .append(icon.sourceName())
                        .append("\")")
                        .append(i + 1 == icons.size() ? ";" : ",")
                        .append('\n');
            }
            out.append("\n        private final String sourceName;\n\n");
            out.append("        ")
                    .append(style.enumName())
                    .append("(String sourceName) {\n");
            out.append("            this.sourceName = sourceName;\n");
            out.append("        }\n\n");
            out.append("        /**\n");
            out.append("         * 以归一化后的默认尺寸 24 创建图标。\n");
            out.append("         *\n");
            out.append("         * @return 标准图标\n");
            out.append("         */\n");
            out.append("        public Icon icon() {\n");
            out.append("            return AntdIconSupport.load(\"")
                    .append(style.name())
                    .append("\", sourceName);\n");
            out.append("        }\n\n");
            out.append("        /**\n");
            out.append("         * 以指定逻辑边长创建正方形图标。\n");
            out.append("         *\n");
            out.append("         * @param size 边长，必须大于 0\n");
            out.append("         * @return 标准图标\n");
            out.append("         * @throws IllegalArgumentException 尺寸不大于 0\n");
            out.append("         */\n");
            out.append("        public Icon icon(int size) {\n");
            out.append("            return AntdIconSupport.load(\"")
                    .append(style.name())
                    .append("\", sourceName, size);\n");
            out.append("        }\n\n");
            out.append("        String sourceName() {\n");
            out.append("            return sourceName;\n");
            out.append("        }\n");
            out.append("    }\n");
        }
        out.append("}\n");
        return out.toString();
    }

    private static Path requireFile(Path path, String label) {
        if (!Files.isRegularFile(path)) {
            throw new IllegalArgumentException("Missing upstream " + label + ": " + path);
        }
        return path;
    }

    private static void writeBundledLicense(Path target) throws IOException {
        try (InputStream input = AntdIconGenerator.class.getResourceAsStream(
                "/ant-design-icons-LICENSE.txt")) {
            if (input == null) {
                throw new IllegalStateException(
                        "Missing bundled license template ant-design-icons-LICENSE.txt");
            }
            Files.createDirectories(target.getParent());
            try (OutputStream output = Files.newOutputStream(target)) {
                input.transferTo(output);
            }
        }
    }

    private static void deleteRecursively(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
    }

    private record Style(String name, String enumName) {
    }

    private record GeneratedIcon(String sourceName, String enumName, String svg) {
    }
}
