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

### IconLibrary 与 IconLibraryProvider

`IconLibrary` 既是图标库实现契约，也是应用侧使用的类型化库句柄：

```java
public interface IconLibrary {
    String id();                        // 内部唯一性校验与展示，如 "antd"
    Set<String> iconNames();            // 该库的全部图标名
    Icon icon(String name, int size);   // 标准 Icon，size 为逻辑像素
}
```

图标库模块应导出一个枚举常量作为库句柄（也可以提供普通类常量，但枚举最直观）：

```java
public enum MyIconLibrary implements IconLibrary {
    MY;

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

ServiceLoader 不能直接实例化枚举，因此 SPI 服务类型是 `IconLibraryProvider`：

```java
public interface IconLibraryProvider {
    IconLibrary library();   // 返回 MyIconLibrary.MY 这样的库句柄
}
```

一个注册示例：

```java
public final class MyIconLibraryProvider implements IconLibraryProvider {
    public MyIconLibraryProvider() {
    }

    @Override
    public IconLibrary library() {
        return MyIconLibrary.MY;
    }
}
```

```text
META-INF/services/buddha.swinglet.icon.IconLibraryProvider
└── com.example.MyIconLibraryProvider
```

- Provider 类必须 public、具有 public 无参构造；`library()` 返回的句柄和图标名元数据不能为空。
- 库标识全局唯一，仅用于发现时校验和展示，不作为门面查询参数；应用通过 `MyIconLibrary.MY`
  这类句柄定位库，库写错时编译期即报错。
- 图标实现应支持任意正数尺寸，对未知名称或非法尺寸抛出 `IllegalArgumentException`。
- 实现应无状态或线程安全，保证 Provider 类、库句柄及资源对应用线程上下文类加载器可见。
- 默认尺寸由门面统一为 24 逻辑像素。

### IconLibraries

`IconLibraries` 通过 `ServiceLoader` 校验并索引提供者：

```java
import buddha.swinglet.icon.IconLibraries;
import com.example.MyIconLibrary;

List<IconLibrary> libraries = IconLibraries.libraries();       // 已发现的库句柄，按 id 排序
Set<String> names = IconLibraries.iconNames(MyIconLibrary.MY); // 按图标名排序
Icon home = IconLibraries.icon(MyIconLibrary.MY, "home");      // 默认 24 逻辑像素
```

行为约定：

- 发现结果只在成功时缓存，门面线程安全；元数据会被复制为不可变集合。
- 重复库标识、空白标识/图标名、提供者返回 null 元数据或图标、`ServiceLoader` 实例化失败都会
  抛 `IllegalStateException`，不会静默跳过。
- 传入的库句柄未通过 SPI 注册、未知图标抛 `IllegalArgumentException`；空参数抛
  `NullPointerException`；`size <= 0` 抛 `IllegalArgumentException`。
- `libraries()` 返回不可变的 `IconLibrary` 句柄列表；不暴露 `IconLibraryProvider` 实例。

## 与 swinglet-all 的关系

应用侧通常依赖 `swinglet-all`，通过 `Swinglet.icon(...)`、`Swinglet.svg(...)` 使用同样能力。
`Swinglet` 只是对 `IconLibraries` 和 `SvgIcons` 的应用层封装；图标库提供者应只依赖本模块，
不要依赖 `swinglet-all`，以免形成模块循环。

Ant Design 图标库的参考提供者见
[`swinglet-icon-antd`](../swinglet-icon-antd/README.md)。
