# 图标

应用侧依赖 `swinglet-all` 后，统一通过 `Swinglet` 使用由 SPI 发现的图标库或直接加载 SVG：

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.icon.antd.AntdIconLibrary;

import javax.swing.Icon;
import javax.swing.JButton;

Icon home = Swinglet.icon(AntdIconLibrary.ANTD, "home-outlined", 16);
Icon star = Swinglet.icon(AntdIconLibrary.ANTD, "star-filled"); // 默认 24 逻辑像素
Icon save = Swinglet.svg("icons/save.svg", 16, 16);

JButton button = Swinglet.button("保存")
        .icon(save)
        .build();
```

- `icon(library, name[, size])` 接受类型化的图标库句柄（如 `AntdIconLibrary.ANTD`）和图标名；
  图标库由第三方模块通过 SPI 注册。`iconLibraries()` 返回已发现的库句柄，`iconNames(library)`
  返回该库支持的图标名。库定位不使用字符串，传错库会在编译期报错。
- 图标名仍是 `String`；需要逐图标编译期安全时可以直接使用 `AntdIcons` 等图标库枚举。
- `svg(...)` 支持 classpath 资源、URL 和本地文件；不传宽高时使用 SVG 固有尺寸，显式宽高按
  逻辑像素由 FlatLaf 缩放。需要自定义 `ClassLoader` 等高级能力时继续使用 `SvgIcons`。
- 颜色、尺寸、错误语义和底层 `SvgIcons` / `IconLibraries` 能力见下文及
  [swinglet-icon/README.md](../../../swinglet-icon/README.md)。

## 图标库 SPI

`swinglet-icon` 用 `IconLibrary` 表示类型化的图标库句柄，用 `ServiceLoader` 发现提供者：

```java
public interface IconLibrary {
    String id();                        // 例如 "antd"
    Set<String> iconNames();            // 例如 "home-outlined"
    Icon icon(String name, int size);   // 标准 Icon，逻辑像素边长
}

public interface IconLibraryProvider {
    IconLibrary library();              // 通常返回图标库导出的枚举常量
}
```

每个图标库导出一个实现 `IconLibrary` 的枚举常量（如 `AntdIconLibrary.ANTD`），
并提供一个 public、带 public 无参构造的 `IconLibraryProvider` 类，在
`META-INF/services/buddha.swinglet.icon.IconLibraryProvider` 中注册。ServiceLoader 不能直接
实例化枚举，因此由 Provider 返回枚举常量。提供者放入 classpath 后由 `IconLibraries` 自动发现：

```java
List<IconLibrary> libraries = IconLibraries.libraries();
Set<String> names = IconLibraries.iconNames(AntdIconLibrary.ANTD);
Icon icon = IconLibraries.icon(AntdIconLibrary.ANTD, "home-outlined", 16);
```

- 图标库实现通常调用 `SvgIcons.resource(...)` 渲染自带的 SVG 资源。库标识用于内部唯一性校验，
  不是门面的查询参数；应用直接使用枚举常量等类型化句柄定位库。
- 传入未通过 SPI 注册的句柄、未知图标名、非正尺寸抛 `IllegalArgumentException`；空参数抛
  `NullPointerException`；提供者加载失败、重复库标识或元数据错误抛 `IllegalStateException`。
- 默认尺寸为 24 逻辑像素。`IconLibraries` 只返回库句柄、图标名和标准 `Icon`，不暴露 FlatLaf
  或 JSVG 类型。发现使用当前线程上下文类加载器，提供者模块需对其可见；发现结果仅在成功后缓存。
- `SvgIcons` 继续提供独立 SVG 来源加载：`resource(...)` 读取 classpath 资源，`of(URL)` /
  `of(Path)` 读取 URL 或本地文件；classpath 资源支持 `_dark` 亮暗变体，图标中的
  `currentColor` 跟随组件前景色，非正尺寸或损坏 SVG 在创建时即报 `IllegalArgumentException`。

## Ant Design 图标库

`swinglet-icon-antd` 在 `swinglet-icon` 之上内置 Ant Design Icons 4.6.0，导出类型化库句柄
`AntdIconLibrary.ANTD`（由 `AntdIconLibraryProvider` 注册）；`swinglet-all` 默认包含它：

```java
import buddha.swinglet.icon.antd.AntdIconLibrary;
import buddha.swinglet.icon.antd.AntdIcons;

Icon viaSpi = Swinglet.icon(AntdIconLibrary.ANTD, "search-outlined", 16);
Icon typed = AntdIcons.Outlined.SEARCH.icon(16);
Icon star = AntdIcons.Filled.STAR.icon(24);
```

- SPI 图标名为 `<源名>-outlined` 或 `<源名>-filled`，共 698 个；`AntdIcons.Outlined`（447 个）
  和 `AntdIcons.Filled`（251 个）类型化枚举继续可用，常量名由上游文件名转为 `UPPER_SNAKE`。
- 图标使用 `currentColor`，颜色跟随组件前景色和 FlatLaf 主题；TwoTone 图标使用固定
  颜色，本模块暂不包含。
- 只使用图标库时可依赖 `swinglet-icon-antd`（它会导出 `swinglet-icon` API）；上游版本、
  资源归一化、重新生成和 MIT 许可说明见 [swinglet-icon-antd/README.md](../../../swinglet-icon-antd/README.md)。

## 演示

```bash
# M0 基础 demo（含图标用例）
./gradlew :swinglet-demo:run
```

---

[← 返回组件索引](../README.md)
