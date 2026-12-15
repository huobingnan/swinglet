# swinglet-icon-antd

Ant Design Icons 的 Swing 图标目录，基于 `swinglet-icon` 提供的 SVG 渲染能力。

## 上游

- 项目：[Ant Design Icons](https://github.com/ant-design/ant-design-icons)
- 包：`@ant-design/icons-svg` **4.6.0**（发布提交 `7f2516ac91226d2b41f93b35cb5197c8d94f7189`）
- 模块内置风格：`outlined` 447 个、`filled` 251 个，共 698 个图标
- 未内置 `twotone`：其 SVG 使用固定的 `#333` / `#E6E6E6` 颜色，无法随组件前景色和亮暗主题变化

图标资源经过统一归一化后放在
`src/main/resources/buddha/swinglet/icon/antd/{outlined,filled}/`；`AntdIcons.java` 由生成器维护，
不要手工修改。

## 使用

```java
import buddha.swinglet.icon.antd.AntdIcons;

import javax.swing.Icon;

Icon search = AntdIcons.Outlined.SEARCH.icon(16);
Icon star = AntdIcons.Filled.STAR.icon(24);
Icon home = AntdIcons.Outlined.HOME.icon(); // 默认 24 逻辑像素
```

- `Outlined` / `Filled` 两个枚举按风格分组；常量名是上游文件名的 `UPPER_SNAKE` 形式
  （例如 `arrow-left` → `ARROW_LEFT`）。
- `icon()` 使用归一化后的固有尺寸 24 逻辑像素；`icon(size)` 使用指定的正方形逻辑尺寸。
  实际像素由 FlatLaf UI 缩放决定。
- 图标使用根级 `fill="currentColor"`，颜色跟随绘制组件的前景色；同一图标在亮色/暗色主题和
  不同组件状态下复用。
- `AntdIcons` 的方法最终调用 `SvgIcons.resource(...)`，返回的始终是标准 `javax.swing.Icon`；
  枚举 API 中不出现 FlatLaf 或 JSVG 类型。
- 只需要图标时添加对 `swinglet-icon-antd` 的依赖即可；它会传递引入 `swinglet-icon`。

## SPI 提供者

模块导出类型化库句柄 `AntdIconLibrary.ANTD`，并让
`buddha.swinglet.icon.antd.AntdIconLibraryProvider` 在
`META-INF/services/buddha.swinglet.icon.IconLibraryProvider` 中注册：

- 库标识：`antd`
- 图标名：`<源名>-outlined`、`<源名>-filled`，共 698 个（如 `home-outlined`、`star-filled`）
- `AntdIconLibrary` 是实现了 `IconLibrary` 的单常量枚举；`AntdIconLibraryProvider` 实现了
  `IconLibraryProvider` 并返回 `AntdIconLibrary.ANTD`
- 两个模块之间的依赖是 `api`，使用方编译时可以直接访问句柄和 SPI 类型

```java
import buddha.swinglet.icon.IconLibraries;
import buddha.swinglet.icon.antd.AntdIconLibrary;

Icon icon = IconLibraries.icon(AntdIconLibrary.ANTD, "home-outlined", 16);
```

依赖 `swinglet-all` 时，`Swinglet.icon(AntdIconLibrary.ANTD, ...)`、
`Swinglet.iconNames(AntdIconLibrary.ANTD)` 等应用入口会自动发现该提供者；`AntdIcons`
类型化枚举无需经过 SPI，继续可独立使用。

## 资源归一化

生成器对 `inline-svg/{outlined,filled}` 中的每个 SVG 执行以下处理：

- 补充 XML 声明和 `xmlns="http://www.w3.org/2000/svg"`；
- 写入 `width="24"`、`height="24"`，保留上游正方形 `viewBox`；
- 根节点写入 `fill="currentColor"`，移除 `focusable`；
- 删除空的 `<style>` / `<defs>`；
- 保留所有路径几何、`fill-rule`、`fill-opacity`、`transform` 等绘制属性。

生成器会拒绝没有正方形 `viewBox`、使用硬编码的 `fill`/`stroke` 颜色、非空内联 CSS、非法文件名、
枚举名冲突或包含未支持 SVG 元素的输入，避免产出无法跟随主题的图标。

## 重新生成

生成器只在需要同步上游图标时运行，不属于正常 `build`，也不需要 Node.js。先准备解压后的
`@ant-design/icons-svg` 包，再执行：

```bash
mkdir -p /tmp/antd-icons-4.6.0
curl -L https://registry.npmjs.org/@ant-design/icons-svg/-/icons-svg-4.6.0.tgz \
  | tar -xz -C /tmp/antd-icons-4.6.0

./gradlew :swinglet-icon-antd:generateAntdIcons \
  -PupstreamDir=/tmp/antd-icons-4.6.0/package
```

生成器会重写两个风格目录、`AntdIcons.java` 和 `META-INF/licenses/ant-design-icons-LICENSE.txt`。
发布包不包含上游 `LICENSE` 文件，MIT 许可文本取自上游仓库同一提交并保存在
`src/tools/resources/ant-design-icons-LICENSE.txt` 作为生成模板。

生成后运行 `./gradlew :swinglet-icon-antd:test`，测试会检查目录数量、全部资源的归一化结果、
每个图标的加载与绘制，以及 foreground 取色。

## 许可

Ant Design Icons 使用 [MIT License](https://github.com/ant-design/ant-design-icons/blob/7f2516ac91226d2b41f93b35cb5197c8d94f7189/LICENSE)，
许可文本随 jar 放在 `META-INF/licenses/ant-design-icons-LICENSE.txt`。图标中包含的品牌标识
仍属于各自权利人，使用时需遵守相应商标要求。
