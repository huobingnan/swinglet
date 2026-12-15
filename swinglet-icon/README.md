# swinglet-icon

Swinglet 的图标基础设施模块：把 SVG 渲染为标准 `javax.swing.Icon`，并通过 SPI 发现第三方图标库。
该模块不依赖 `swinglet-core`。

## 公开 API

### SvgIcons

直接加载 SVG 来源，返回标准 `Icon`：

```java
import buddha.swinglet.icon.SvgIcons;

Icon resource = SvgIcons.resource("icons/custom/save.svg", 16, 16);
java.net.URL url = new java.net.URL("https://example.com/logo.svg");
Icon remote = SvgIcons.of(url);
Icon local = SvgIcons.of(java.nio.file.Path.of("assets/logo.svg"));
```

- `resource` 读取 classpath 资源，默认使用模块类加载器，也可显式传入 `ClassLoader`。
- 不传宽高时使用 SVG 固有尺寸；显式宽高按逻辑像素由 FlatLaf 缩放。
- classpath 资源支持 `_dark` 亮暗变体；SVG 的 `currentColor` 跟随绘制组件前景色。
- 公共 API 不暴露 FlatLaf/JSVG 类型。

### IconLibrary SPI

第三方图标库实现以下接口：

```java
public interface IconLibrary {
    String id();                        // 稳定的全局唯一标识，如 "antd"
    Set<String> iconNames();            // 该库的全部图标名
    Icon icon(String name, int size);   // 标准 Icon，size 为逻辑像素
}
```

实现类及注册步骤：

1. 实现为 public、具有 public 无参构造的类；实例应无状态或线程安全。
2. 用 `SvgIcons` 或自有 SVG 目录生成标准 `Icon`。
3. 在 `META-INF/services/buddha.swinglet.icon.IconLibrary` 中写入实现类全限定名，每行一个。
4. 保证实现类和资源对应用线程上下文类加载器可见。`ServiceLoader` 会使用上下文类加载器。

示例：

```java
public final class MyIconLibrary implements IconLibrary {
    @Override
    public String id() {
        return "my";
    }

    @Override
    public Set<String> iconNames() {
        return Set.of("home");
    }

    @Override
    public Icon icon(String name, int size) {
        if (!"home".equals(name)) {
            throw new IllegalArgumentException("Unknown icon: " + name);
        }
        return SvgIcons.resource(
                "icons/my/home.svg", size, size, MyIconLibrary.class.getClassLoader());
    }
}
```

```text
META-INF/services/buddha.swinglet.icon.IconLibrary
└── com.example.MyIconLibrary
```

库标识和图标名不能为空白；库标识全局唯一。提供者的 `icon` 必须支持正数尺寸，对未知名称或
非法尺寸抛出 `IllegalArgumentException`。默认尺寸由门面统一为 24 逻辑像素。

### IconLibraries

`IconLibraries` 通过 `ServiceLoader` 校验并索引提供者：

```java
import buddha.swinglet.icon.IconLibraries;

List<String> libraries = IconLibraries.libraries();       // 按库标识排序
Set<String> names = IconLibraries.iconNames("antd");      // 按图标名排序
Icon home = IconLibraries.icon("antd", "home-outlined");  // 默认 24 逻辑像素
Icon star = IconLibraries.icon("antd", "star-filled", 16);
```

行为约定：

- 发现结果只在成功时缓存，门面线程安全；元数据会被复制为不可变集合。
- 重复库标识、空白标识/图标名、提供者返回 null 元数据或图标、`ServiceLoader` 实例化失败都会
  抛 `IllegalStateException`，不会静默跳过。
- 未知库、未知图标抛 `IllegalArgumentException`；空参数抛 `NullPointerException`；
  `size <= 0` 抛 `IllegalArgumentException`。
- 门面只返回库标识、图标名和标准 `Icon`，不暴露提供者实例。

## 与 swinglet-all 的关系

应用侧通常依赖 `swinglet-all`，通过 `Swinglet.icon(...)`、`Swinglet.svg(...)` 使用同样能力。
`Swinglet` 只是对 `IconLibraries` 和 `SvgIcons` 的应用层封装；图标库提供者应只依赖本模块，
不要依赖 `swinglet-all`，以免形成模块循环。

Ant Design 图标库的参考提供者见
[`swinglet-icon-antd`](../swinglet-icon-antd/README.md)。
