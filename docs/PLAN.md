# swinglet 框架规划（草案）

> 状态：M0 已落地 · 2026-12-11；JImageViewer 见专项规划
>
> 本文是架构与 API 草案，确认后再进入编码。文中 API 仅用于表达设计意图，最终签名可能调整。
>
> 图片查看器的专项规划见 [PLAN_IMAGE_VIEWER.md](PLAN_IMAGE_VIEWER.md)。
>
> 事件总线与 `JEventPanel` 生命周期规划见 [PLAN_EVENT_BUS.md](PLAN_EVENT_BUS.md)。
>
> 多选 ComboBox 规划见 [PLAN_MULTI_SELECT_COMBOBOX.md](PLAN_MULTI_SELECT_COMBOBOX.md)。
>
> 音频播放组件规划见 [PLAN_AUDIO_PLAYER.md](PLAN_AUDIO_PLAYER.md)。
>
> 日期时间选择器规划见 [PLAN_DATE_TIME_PICKER.md](PLAN_DATE_TIME_PICKER.md)。
>
> 确认 Popover 规划见 [PLAN_CONFIRM_POPOVER.md](PLAN_CONFIRM_POPOVER.md)。
>
> JSwitch 开关规划见 [PLAN_SWITCH.md](PLAN_SWITCH.md)。
>
> 只读描述列表规划见 [PLAN_DESCRIPTION.md](PLAN_DESCRIPTION.md)。
>
> 全局 Loading 规划见 [PLAN_LOADING.md](PLAN_LOADING.md)。
>
> JForm 与 JModal 规划见 [PLAN_MODAL.md](PLAN_MODAL.md)。
>
> 通知规划见 [PLAN_NOTIFICATION.md](PLAN_NOTIFICATION.md)。
>
> 轻量消息规划见 [PLAN_MESSAGE.md](PLAN_MESSAGE.md)。
>
> 抽屉规划见 [PLAN_DRAWER.md](PLAN_DRAWER.md)。
>
> 步骤条规划见 [PLAN_STEPS.md](PLAN_STEPS.md)。
>
> 面包屑规划见 [PLAN_BREADCRUMB.md](PLAN_BREADCRUMB.md)。
>
> 穿梭框规划见 [PLAN_TRANSFER.md](PLAN_TRANSFER.md)。
>
> 分页器规划见 [PLAN_PAGINATION.md](PLAN_PAGINATION.md)。
>
> 树选择器规划见 [PLAN_TREE_SELECT.md](PLAN_TREE_SELECT.md)。
>
> 包结构约定见 [PACKAGE_STRUCTURE.md](PACKAGE_STRUCTURE.md)。

---

## 1. 探索结论

### 1.1 项目现状

| 项 | 现状 |
| :--- | :--- |
| 工程 | Gradle 8.14.8，`swinglet-core` + `swinglet-demo`，已提供 Gradle Wrapper |
| JDK | 本机默认 JDK 17（IntelliJ Project SDK 为 liberica-17），另有 JDK 21 可用 |
| 源码 | `swinglet-core/src/main/java` 与 `src/test/java` 均为空 |
| 依赖 | FlatLaf 3.8、MigLayout 11.5.2、modal-dialog 2.6.2 |
| 构建 | `gradle build` 当前可通过（无源码，仅打空包） |
| 定位 | README：渐进式、零侵入、融合的 Swing UI 增强框架 |

### 1.2 依赖能力盘点（可复用的部分）

**FlatLaf 3.8（Apache 2.0）**
- 现代 Look & Feel，内置 Light / Dark / IntelliJ / Darcula 等主题。
- 大量客户端属性可直接增强原生组件，不需要自定义组件：
  - `JTextField.placeholderText`、`JTextField.showClearButton`
  - `JTextField.leadingComponent` / `trailingComponent`、`leadingIcon` / `trailingIcon`、
    `padding`、`selectAllOnFocusPolicy`
  - `JButton.buttonType`（roundRect / borderless / toolbar / help / tab）
  - `JComponent.style`、`styleClass`（用类 CSS 的方式定义颜色、圆角、边框）
  - `JTabbedPane.tabClosable`、`tabCloseCallback`
  - `JComponent.outline`（error / warning / success，做校验态非常合适）
- `FlatSVGIcon`（flatlaf-extras）可直接加载 SVG 图标。
- `UIScale` 处理 HiDPI。

**MigLayout 11.x（BSD）**
- 目前最强的 Swing 布局管理器之一，`LC / CC / RC` 三段式约束。
- 适合做“薄封装”：框架只提供常用预设和链式 `add`，约束字符串原样透传。
- 注意：11.5.x 的字节码是 Java 21，11.4.x 是 Java 11（详见 1.3）。

**modal-dialog 2.6.2（MIT）**
- `ModalDialog` + `SimpleModalBorder`：带阴影、圆角、动画的现代弹框，支持自定义按钮。
- `Toast`：成功 / 信息 / 警告 / 错误 / Promise 类型通知。
- `DrawerBuilder` / `SimpleDrawerBuilder`：侧边栏 / 抽屉导航，适合做应用外壳。
- 本身基于 FlatLaf + MigLayout，和我们的技术栈天然一致。
- 弹框是异步/动画式的，不是 `JDialog.setVisible(true)` 的阻塞语义，API 要按回调设计。

### 1.3 兼容性发现（需要先决策）

当前依赖组合存在一个硬冲突：

| 依赖 | 版本 | class 文件版本 | 运行时要求 |
| :--- | :--- | :--- | :--- |
| FlatLaf | 3.8 | 52 | Java 8+ |
| flatlaf-extras | 3.8 | 52 | Java 8+ |
| modal-dialog | 2.6.2 | 52 | Java 8+ |
| MigLayout | **11.5.2（当前）** | **65** | **Java 21+** |
| MigLayout | 11.4.3 | 55 | Java 11+ |
| MigLayout | 11.4.2 | 55 | Java 11+ |

结论：**当前 JDK 17 + MigLayout 11.5.2 无法编译**（实测 `javac` 报 `class file has wrong version 65.0, should be 61.0`）。必须二选一：

| 方案 | JDK | MigLayout | 优点 | 代价 |
| :--- | :--- | :--- | :--- | :--- |
| A（推荐） | 17 | 11.4.3 | 与现有工程一致；兼容大多数企业环境；可用 record/sealed | 放弃 11.5 的新特性（本项目基本用不到） |
| B | 21 | 11.5.2 | 保持当前依赖版本，使用最新 MigLayout | 框架消费者必须 Java 21+；IntelliJ SDK 需切换 |
| C | 11 | 11.4.3 | 最大兼容面（老 Swing 系统较多） | 不能用 record/sealed；收益有限 |

> 推荐 A：Swing 框架的价值恰恰在于能进入存量系统，Java 17 是当前比较稳妥的平衡点。

### 1.4 开发环境备注

- 当前沙箱内 `GRADLE_USER_HOME` 指向工作区外，直接执行 `gradle` 会因权限失败；构建时使用 `GRADLE_USER_HOME=$PWD/.gradle-home ./gradlew ...`。
- 已提交 Gradle Wrapper，并把 `.gradle-home/` 加入 `.gitignore`，统一用 `./gradlew` 构建。
- 无 Git 仓库；是否 `git init` 由你决定。

---

## 2. 定位与设计原则

**一句话定位**：以 Builder 为入口、以原生 Swing 为落点的渐进式快速开发框架。

| 原则 | 含义 | 落地方式 |
| :--- | :--- | :--- |
| 原生优先 | 所有构建结果都是 JDK 原生组件 | `build()` 返回 `JButton` / `JPanel` / `JFrame`，不继承、不包装 |
| 增强优先，必要时才自研 | 优先在原生组件上「注册」增强，而不是继承出新组件类 | `Swinglet.checkBox(...)` 返回原生 `JCheckBox`；只有需要自绘或自管内部状态机的复合控件才建 `J*` 组件 |
| 渐进增强 | 任意一步都能退回原生 Swing | 原生组件可直接混用；`customize(Consumer<T>)` 可访问构建中的原生对象 |
| 单一入口 | 组件工厂不分散 | 所有构建型 API 收口到 `Swinglet`，子包只放 Builder 类型 |
| 约定优于配置 | 80% 场景不需要写样式和布局参数 | 主题、间距、字号、按钮语义、表单布局内置默认值 |
| 组合优于继承 | 用组合表达界面，而不是层层继承组件 | 容器同时接受 `Component` 和 `Builder<? extends Component>` |
| 薄封装 | 不重复造轮子 | MigLayout 约束、FlatLaf 客户端属性、modal-dialog 能力原样透出 |
| EDT 安全 | 构建与显示遵循 Swing 单线程模型 | 提供 `Swinglet.onEdt(...)`；窗口显示统一调度到 EDT |

### 2.1 增强的实现层级

新增一项能力时，**从上往下逐级检查，能停在上一级就不下沉**：

| 层级 | 手段 | 说明 | 例子 |
| :--- | :--- | :--- | :--- |
| **L1** 客户端属性 | `putClientProperty` / `style(...)` | FlatLaf 认得的属性直接决定外观与行为 | `SELECTED_STATE = "indeterminate"` 决定复选框半选绘制 |
| **L2** 监听器注册 | `addActionListener` / `addItemListener` / `addChangeListener` | 回调、状态联动 | `onChange` 回调 |
| **L3** 原生能力组合 | `ButtonGroup` / `MigLayout` / 组件组合 | 用 JDK 已有机制拼装，不自己实现 | 单选互斥用 `javax.swing.ButtonGroup` |
| **L4** 自研组件 | 新建 `J*` 类 | 仅当 L1–L3 都不够 | `JImageViewer`（需自绘画布）、`JPagination`（需自管分页状态） |

**判定规则**：

1. 能用 L1 解决的，不写监听器；能用 L2 解决的，不组合控件。
2. 走 L4 必须在 PLAN 中写明「为什么 L1–L3 都不够」。
3. L4 产出的组件应尽量薄：只承载「自绘」或「内部状态机」，其余能力仍走 L1–L3。
4. 数据载体（如 `options` 的 `{label, value, disabled}`）**不算**组件，可以用 record 表达。

**反例（2026-12-27 修正）**：早期曾为复选框设计 `JCheckBox extends javax.swing.JCheckBox` 自研组件，
属于不必要的 L4 —— 实测 FlatLaf 通过 `FlatClientProperties.SELECTED_STATE` 客户端属性即可
渲染半选态，`JCheckBox` 本身不需要任何新增方法。已改为 Builder 直接返回原生 `JCheckBox`。

---

## 3. 四层能力模型

```
┌───────────────────────────────────────────────┐
│  Convenience  主题 / 图标 / 弹框 / Toast / 外壳 │
├───────────────────────────────────────────────┤
│  Connect      事件 / 绑定 / 校验 / 异步任务      │
├───────────────────────────────────────────────┤
│  Compose      布局 / 表单 / 菜单 / 表格 / 导航   │
├───────────────────────────────────────────────┤
│  Build        Button / Label / TextField / ... │
└───────────────────────────────────────────────┘
```

- **Build**：组件级 Builder，统一从 `Swinglet` 工厂进入，解决“创建和配置一个组件很啰嗦”的问题。
- **Compose**：用 Builder 组合出页面，解决“布局和表单样板代码多”的问题。
- **Connect**：事件、数据、校验、异步，解决“界面和逻辑粘合代码多”的问题。
- **Convenience**：主题、图标、弹框、Toast、应用外壳，解决“开箱即用”的问题。

v0.0.1 聚焦 Build + Compose + 最基础的 Convenience；Connect 和数据组件放到后续里程碑。

---

## 4. 核心抽象

### 4.1 `Builder<T>`

```java
@FunctionalInterface
public interface Builder<T> {
    T build();
}
```

整个框架只有一个构建契约：**你给我一个原生对象**。这样容器、弹框、测试都可以面向 `Builder` 编程。

### 4.2 构建生命周期

```java
public abstract class AbstractBuilder<T, B extends AbstractBuilder<T, B>>
        implements Builder<T> {

    private Consumer<? super T> customizer;
    private boolean built;

    protected abstract T create();          // 1. new 原生组件
    protected void apply(T target) {}       // 2. 应用 Builder 上收集的配置

    @Override
    public final T build() {                // 3. 模板方法，子类不可重写
        if (built) {
            throw new IllegalStateException("Builder 是一次性的，请创建新的 Builder");
        }
        built = true;
        T target = create();
        apply(target);
        if (customizer != null) {
            customizer.accept(target);      // 4. 最后执行，允许覆盖一切
        }
        return target;
    }

    public final B customize(Consumer<? super T> customizer) {
        this.customizer = (this.customizer == null)
                ? customizer
                : this.customizer.andThen(customizer);
        return self();
    }

    @SuppressWarnings("unchecked")
    protected final B self() {
        return (B) this;
    }
}
```

设计取舍：

- **一次性**：避免同一个 Builder 构建两次时，容器子组件“被搬到第二个面板”的隐蔽 bug。需要模板时后续提供 `copy()` / `toBuilder()`。
- **`customize` 最后执行**：保证零侵入，任何框架没覆盖到的属性都可以在这里设置。
- **无隐藏状态**：Builder 只保存配置，不提前创建组件。

### 4.3 组合

```java
JPanel panel = Swinglet.panel("fill, insets 20", "[][grow,fill]", "[]12[]")
        .add(Swinglet.label("名称"))
        .add(Swinglet.textField().placeholder("请输入").build(), "growx, wrap")
        .add(Swinglet.button("保存").primary().onClick(e -> save()).build(), "span 2, right")
        .build();
```

- `add(Component)`：原生组件直接加。
- `add(Builder<? extends Component>)`：Builder 直接加，内部调用 `build()`。
- 两种写法可以混用，不强制“全 Builder”或“全原生”。

### 4.4 默认值与主题

- `Swinglet.install()`：安装 FlatLaf、设置全局字体/圆角/焦点宽度/滚动条等默认值。
- `Swinglet.setTheme(Theme.DARK)`：切换主题并刷新已有窗口。
- 组件 Builder 不重复设置主题相关的值，统一由 UI 默认值兜底；Builder 只表达“这一次的差异”。

### 4.5 线程模型

- 约定：`build()` 和 `setVisible(true)` 在 EDT 上执行。
- 提供 `Swinglet.onEdt(Runnable)`、`Swinglet.onEdt(Callable<T>)`。
- 异步任务用 `Tasks`（SwingWorker 薄封装）:
  ```java
  Tasks.run(
      () -> userService.loadAll(),
      users -> table.setModel(...),
      error -> Swinglet.toast(frame, ToastType.ERROR, "加载失败", error)
  );
  ```
- 是否在非 EDT 构建时抛异常：默认只输出告警（避免测试环境误伤），可通过系统属性开启严格模式。

---

## 5. API 草案

> 统一入口：所有构建型 API 都收口到 `Swinglet`，不再为每类组件提供独立工厂类。
> 具体 Builder 类（`ButtonBuilder`、`PanelBuilder` 等）仍然公开；需要精细控制时可以直接 `new XxxBuilder(...)`。

### 5.1 启动

```java
public static void main(String[] args) {
    Swinglet.install();                    // FlatLaf + 全局默认值

    Swinglet.frame("Swinglet Demo")
          .size(1080, 720)
          .center()
          .content(Swinglet.panel("fill, insets 24")
                  .add(Swinglet.label("Hello, swinglet").title())
                  .add(Swinglet.button("开始").primary().onClick(e -> ...).build())
                  .build())
          .show();                          // 内部 build() + EDT setVisible
}
```

### 5.2 组件

```java
JButton save = Swinglet.button("保存")
        .primary()
        .icon(Swinglet.icon("save.svg", 16).build())
        .tooltip("保存当前修改")
        .onClick(e -> save())
        .build();

JTextField name = Swinglet.textField()
        .placeholder("请输入名称")
        .clearButton(true)
        .onChange(text -> preview.setText(text))
        .onEnter(e -> submit())
        .build();

JComboBox<Role> role = Swinglet.comboBox(Role.values())
        .renderer(r -> r.label())
        .selected(Role.ADMIN)
        .onSelect(r -> ...)
        .build();

JCheckBox remember = Swinglet.checkBox("记住我")
        .selected(true)
        .onChange(selected -> ...)
        .build();
```

第一批组件（v0.0.1）：

`JButton`、`JLabel`、`JTextField`、`JPasswordField`、`JTextArea`、`JCheckBox`、`JRadioButton`、`JComboBox`、`JSpinner`、`JSlider`、`JProgressBar`、`JSeparator`、`JList`、`JScrollPane`、`JTabbedPane`、`JSplitPane`（✅ 已落地 `SplitPaneBuilder`）、`JToolBar`、`JMenuBar`。

### 5.3 布局

薄封装 + 预设，不发明新布局语言：

```java
JPanel form = Swinglet.panel("fillx, insets 16", "[right]12[grow,fill]", "[]10[]")
        .add(Swinglet.label("用户名"))
        .add(usernameField, "growx, wrap")
        .add(Swinglet.label("密码"))
        .add(passwordField, "growx, wrap")
        .build();

JPanel row = Swinglet.hBox(8)      // 常用预设，内部仍是 MigLayout
        .add(cancelButton)
        .add(saveButton)
        .build();

JScrollPane scroll = Swinglet.scrollPane(content)
        .borderless()
        .smoothScrolling()
        .build();
```

- `Swinglet.panel(lc[, cc[, rc]])`：完整透传 MigLayout 约束。
- `Swinglet.vBox(gap)` / `Swinglet.hBox(gap)` / `Swinglet.page()`：常用预设。
- 需要复杂布局时直接写 MigLayout 字符串，框架不挡路。

### 5.4 表单（M3）

```java
JPanel form = Swinglet.form()
        .section("基本信息")
        .field("用户名", Swinglet.textField().required().build())
        .field("邮箱", Swinglet.textField().validator(Validators.email()).build())
        .field("启用", Swinglet.checkBox("允许登录").build())
        .build();

// 校验态使用 1px 错误色边框 + 错误文案
form.validate();
```

- `required()`、`minLength()`、`regex()`、`email()`、`custom()` 等校验器。
- `FormBuilder` 负责 label / input / error text 的栅格布局与校验反馈。
- 与弹框结合：OK 时先 `validate()`，不通过则不关闭。

### 5.5 窗口与菜单

```java
JMenuBar menuBar = Swinglet.menuBar()
        .menu("文件", m -> m
                .item("新建", KeyStroke.getKeyStroke("meta N"), e -> newFile())
                .separator()
                .item("退出", e -> System.exit(0)))
        .menu("帮助", m -> m.item("关于", e -> showAbout()))
        .build();

JFrame frame = Swinglet.frame("用户管理")
        .size(1024, 700)
        .center()
        .menuBar(menuBar)
        .content(content)
        .onClose(e -> confirmExit())
        .build();
```

### 5.6 弹框与 Toast

弹框采用**回调式**，贴合 modal-dialog 的动画语义：

```java
Swinglet.dialog(frame, "编辑用户")
        .content(form)
        .okCancel("保存", "取消")
        .onOk(() -> userService.save(formData()))
        .show();

Swinglet.toast(frame, ToastType.SUCCESS, "保存成功");
Swinglet.toast(frame, ToastType.ERROR, "保存失败", ex);
```

- 底层：`SimpleModalBorder` + `ModalDialog.showModal(...)`；框架负责默认样式、按钮语义、滚动、校验拦截。
- 后续可提供 `Swinglet.confirm(...)`、`Swinglet.input(...)` 等快捷方法。
- 不提供阻塞式 `showAndWait()`（避免二次事件循环），统一用回调 / `CompletableFuture`。

### 5.7 表格（M4）

已落地（2026-12-27）：

```java
// 纯表格：FlatLaf 外观 + 常用开关
JTable table = Swinglet.table(sourceModel)
        .rowHeight(40)
        .roundedSelection(true)
        .build();

// 分页表格：表格 + 分页条一体，默认跨页排序
JPagedTable paged = Swinglet.pagedTable(sourceModel)
        .pageSize(8)
        .showSizeChanger(true)
        .table(t -> t.rowHeight(32))
        .build();
```

- 排序器装在源模型上，表头点击排序**跨页生效**，排序后回到第 1 页。
- 外观走 FlatLaf 的 `style` 客户端属性，用户自定义优先级更高。
- 详见 `docs/PLAN_PAGINATION.md` 第 7 节。

待补（类型安全列定义）：

```java
JTable table = Swinglet.table(User.class)
        .column("姓名", User::name)
        .column("邮箱", User::email)
        .column("角色", User::role, new RoleRenderer())
        .rows(users)
        .onDoubleClick(user -> edit(user))
        .build();
```

- 显式列定义（方法引用），不用反射猜字段。
- 内置渲染器、选择模式、空数据占位。
- 搜索/过滤后续再加。

### 5.8 应用外壳（M5）

```java
JFrame frame = Swinglet.shell()
        .title("Swinglet Admin")
        .size(1280, 800)
        .sidebar(sidebar -> sidebar
                .header("Swinglet")
                .item("仪表盘", Swinglet.icon("dashboard.svg").build(), () -> new DashboardView())
                .item("用户", Swinglet.icon("users.svg").build(), () -> new UsersView()))
        .status("就绪")
        .build();
```

- 基于 modal-dialog 的 `DrawerBuilder` + `CardLayout` 内容区。
- 可折叠侧边栏、菜单选中态、主题切换入口、状态栏。
- 这是“快速开发”最有感知的一层，但依赖前面稳定后再做。

### 5.9 主题与图标

```java
Swinglet.install();                    // 默认亮色
Swinglet.setTheme(Theme.DARK);         // 运行时切换

Icon icon = Swinglet.icon("icons/user.svg", 20)
        .color(Color.WHITE)             // 可选：着色
        .build();
```

- 主题色、圆角、字号、间距做成 token，后续支持自定义主题。
- 图标基于 `FlatSVGIcon`，classpath 加载并缓存。

---

## 6. 模块与包结构

```text
swinglet/
├── settings.gradle
├── build.gradle
├── gradle.properties
├── gradlew / gradlew.bat / gradle/wrapper/
├── docs/
│   ├── PLAN.md
│   ├── PACKAGE_STRUCTURE.md
│   └── guide/...
├── swinglet-core/
│   └── src/
│       ├── main/java/buddha/swinglet/
│       │   ├── Swinglet.java       统一工厂入口 + 外观安装
│       │   ├── builder/             扁平：Builder 契约 + 所有 Builder + 构建期样式
│       │   │   ├── Builder.java / AbstractBuilder.java / ComponentBuilder.java
│       │   │   ├── ButtonBuilder.java / LabelBuilder.java / TextFieldBuilder.java
│       │   │   ├── PanelBuilder.java / FrameBuilder.java
│       │   │   ├── TableBuilder.java / PagedTableBuilder.java
│       │   │   ├── JImageViewerBuilder.java
│       │   │   └── MultiSelectComboBoxBuilder.java
│       │   ├── component/           扁平：自定义组件 + 私有运行时依赖
│       │   │   ├── JEventPanel.java
│       │   │   ├── JImageViewer.java / ImageCanvas.java / ImageTransform.java / ...
│       │   │   └── JMultiSelectComboBox.java / MultiSelectPopup.java / MultiSelectModel.java / ...
│       │   ├── event/               Events
│       │   └── util/                Edt
│       └── test/java/...
└── swinglet-demo/
    └── src/main/java/...             Gallery + 示例应用
```

- `component` 放自定义组件及其私有依赖，不依赖 `builder`。
- `builder` 放构建契约、所有 Builder 和构建期支撑，可依赖 `component`。
- `Swinglet` 根包只做统一门面和工厂。
- 详细约定见 [PACKAGE_STRUCTURE.md](PACKAGE_STRUCTURE.md)。

---

## 7. 里程碑

| 阶段 | 内容 | 验收标准 |
| :--- | :--- | :--- |
| **M0 基础设施** ✅ | Wrapper、toolchain、JUnit 5、demo 模块、`Swinglet.install()`、`Builder`/`AbstractBuilder`、最小 `Swinglet` 工厂（button/label/textField/panel/frame） | `./gradlew build` 通过；`./gradlew :swinglet-demo:run` 弹出一个用 Builder 写的窗口 |
| **M1 组件与布局** | 5.2 / 5.3 的组件与容器、按钮/文本/标签语义变体、Scroll/Tabs/Split/ToolBar/Menu，全部走 `Swinglet` 工厂 | 组件画廊 demo；每个 Builder 有单测；所有 `build()` 返回原生类型 |
| **M2 窗口/弹框/Toast/主题** | `Swinglet.frame` / `menuBar` / `dialog` / `toast`、亮暗主题切换 | demo 中能打开表单弹框、弹出成功/失败 Toast、切换主题不重启 |
| **M3 表单/校验/绑定** | `Swinglet.form`、`Validators`、`Property`/`Bindings`、弹框 OK 校验拦截 | 登录表单 demo：必填/格式校验、错误提示、提交按钮联动 |
| **M4 表格** | `Swinglet.table`/`Swinglet.pagedTable`、跨页排序、FlatLaf 外观 ✅；列定义、渲染器、选择、双击、空状态 | 用户列表 demo：排序、渲染、双击编辑 |
| **M5 应用外壳** | `Swinglet.shell`、Drawer 侧边栏、内容路由、状态栏、窗口状态记忆 | 一个可导航的 Admin Shell demo |
| **M6 文档与发布** | Quickstart、指南、Javadoc、示例、Maven 发布配置、CI | 新用户按 README 10 分钟内跑起来 |

> M0–M2 是 v0.0.1 的最小可用范围；M3 以后按反馈迭代。

---

## 8. 测试、文档与发布

**测试**
- JUnit 5；组件 Builder 的属性/类型/监听器单测。
- 无头渲染：把面板画到 `BufferedImage` 做视觉快照（用于文档和人工检查，不做脆弱的像素断言）。
- 窗口/弹框无法无头测试的部分，用 demo 做人工验收；必要时在 CI 上跑 xvfb。

**文档**
- 中文为主（与 README 一致），Javadoc 中文。
- `README.md` 只保留定位、安装、5 分钟 Quickstart；细节放 `docs/guide/`。
- demo 画廊兼当活文档，README 放截图。

**发布**
- 版本 `0.0.1-SNAPSHOT` 起步；稳定后 `0.1.0`。
- 坐标、许可证待定（建议 Apache 2.0，与 FlatLaf 一致；modal-dialog 是 MIT，MigLayout 是 BSD，均兼容）。
- 是否发布到 Maven Central 取决于你是否开源。

---

## 9. 风险与对策

| 风险 | 影响 | 对策 |
| :--- | :--- | :--- |
| MigLayout / JDK 版本冲突 | 无法编译或抬高用户 JDK 门槛 | 先按 1.3 决策，锁死版本 |
| API 面无限膨胀 | 学习成本上升、维护困难 | v0.0.1 冻结组件清单；新能力走扩展方法/后续版本 |
| 把 Swing 封装得太厚 | 违背“零侵入”，用户遇到问题无法排查 | 所有 Builder 必须暴露 `build()` 和 `customize()`，约束字符串透传 |
| modal-dialog 异步语义 | 用户误以为 `show()` 阻塞 | API 命名用 `show()` + 回调，文档明确；不提供 `showAndWait()` |
| EDT 误用 | 随机死锁/界面卡顿 | 统一 `Swinglet.onEdt` / `Tasks`；demo 示范正确写法 |
| FlatLaf 样式耦合 | 换 LAF 时样式失效 | 语义变体集中在 `theme/Styles`，不散落在 Builder 里 |
| HiDPI / 中文字体 | 不同平台显示不一致 | 在 macOS / Windows 各跑一遍 demo；字体走 UI 默认值 |
| 无头测试覆盖不足 | 回归发现晚 | 组件单测 + demo 截图 + 后续引入 xvfb |

---

## 10. 已确认决策（2026-12-11）

| 决策 | 结果 |
| :--- | :--- |
| JDK 基线 | **Java 17** |
| MigLayout | **11.4.3**（Java 11 字节码，兼容 JDK 17） |
| 包名 | **`buddha.swinglet`** |
| API 风格 | **统一 `Swinglet` 工厂 + 链式 Builder + `build()`** |
| 工厂入口 | **单一 `Swinglet`**，移除 `Buttons` / `Panels` 等分散工厂 |
| v0.0.1 范围 | **M0–M2**：组件/布局 + 窗口/弹框/Toast/主题 |
| 待定 | 是否开源 / 发布 Maven Central、许可证 |

下一步：M0 已按上述决策落地，见第 11 节；继续 M1/M2。

### 10.1 已确认决策（2026-12-27）

| 决策 | 结果 |
| :--- | :--- |
| 组件增强的实现层级 | **按 §2.1 的 L1 → L4 逐级下沉**，走 L4 自研组件必须在 PLAN 写明 L1–L3 为何不够 |
| 复选框 / 单选框 | **零新组件类**：`Swinglet.checkBox(...)` 返回原生 `JCheckBox`，`Swinglet.radioButton(...)` 返回原生 `JRadioButton` |
| 半选态（indeterminate） | 走 **L1**：`FlatClientProperties.SELECTED_STATE` 客户端属性（公开常量），**不引入 `FlatTriStateCheckBox`** |
| `onChange` 触发时机 | 走 **L2**：`addActionListener`，**仅用户交互时触发**，与 Ant Design 语义一致（`ItemListener` 会同时响应程序化赋值，不用） |
| 单选互斥 | 走 **L3**：`javax.swing.ButtonGroup`，不自实现互斥逻辑 |
| 分组（Group） | 返回原生 `JPanel`（MigLayout 容器），`options` 用不可变 record 承载；**本轮不提供 `getValues()` 反向读取** |
| 分段式单选（AntD `Radio.Button`） | **不做**：FlatLaf 3.8 无 ButtonGroup 合并边框支持，需自绘 UI（属 L4，成本高收益低） |
| 面板滚动 | 走 **L3**（JDK 原生机制组合）：`PanelBuilder.scrollable(true)` 只是把结构换成「外层面板 → `JScrollPane` → 内容面板」，滚动由 JDK 提供；内容面板实现 `Scrollable` 契约（宽度跟随视口、高度按内容撑开），因为 `JViewport` 没有「宽度跟随视口」的开关，只有视图实现 `Scrollable` 才有 |
| 折叠面板 | 走 **L3**（JDK 原生机制组合）：`JCollapsePanel` = 头部容器 + 内容容器（`BorderLayout`），箭头用 Graphics2D 自绘（与 `MessageIcons` 同风格）；`JCollapse` 只做分组与手风琴联动，不自绘；**展开/折叠瞬时完成，不引入动画定时器**；手风琴联动用守卫标志避免折叠其它面板时反向触发；尺寸分大/中/小三级（`CollapseSize`），只影响内边距、字号与箭头尺寸 |
| 分割面板 | **零新组件类**：`Swinglet.splitPane(...)` 返回原生 `JSplitPane`，FlatLaf 自带 `FlatSplitPaneUI`（L1）；方向只能在构造期确定，故 Builder 收集后在 `create()` 传给构造器；原生 `setDividerLocation(double)` 在无尺寸时算成 `-1`，比例模式改为首次拿到尺寸后套用（L2） |
| 许可证 | **Apache License 2.0**；SwingX（LGPL 2.1）已整体移除 |

---

## 11. M0 实现记录（2026-12-11）

已落地：

- Gradle Wrapper 8.14.8；Java 17；MigLayout 11.4.3；FlatLaf Extras 3.8。
- 核心抽象：`Builder`、`AbstractBuilder`、`ComponentBuilder`、`Swinglet`（统一工厂入口）。
- 组件：`Swinglet.button` / `label` / `textField`；`ButtonBuilder` 等类型公开。
- 容器：`Swinglet.panel` / `vBox` / `hBox` / `page`（MigLayout 约束透传）。
- 窗口：`Swinglet.frame`（size / center / content / menuBar / onClose / show）。
- Demo：`DemoApp` + `Snapshot`；截图见 `docs/images/m0-demo.png`。
- 测试：11 个 JUnit 5 用例，全部通过。
- 构建：`./gradlew build` 通过。

与草案的差异：

- 按反馈将工厂统一收口到 `Swinglet`，移除 `Buttons` / `Labels` / `TextFields` / `Panels` / `Frames` 独立工厂。
- `FrameBuilder.content(...)` 接收 `Container`（`JFrame.setContentPane` 的要求），不是 `Component`。
- `customize(...)` 支持多次注册，按注册顺序执行。
- Builder 一次性；重复 `build()` 抛 `IllegalStateException`。

下一步：M1 组件/布局，M2 窗口/弹框/Toast/主题。
