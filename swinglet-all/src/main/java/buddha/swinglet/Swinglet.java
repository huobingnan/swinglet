package buddha.swinglet;

import buddha.swinglet.builder.AudioPlayerBuilder;
import buddha.swinglet.component.AudioTrack;
import buddha.swinglet.component.ErrorHandler;
import buddha.swinglet.component.JLoading;
import buddha.swinglet.builder.Builder;
import buddha.swinglet.builder.ButtonBuilder;
import buddha.swinglet.builder.BreadcrumbBuilder;
import buddha.swinglet.builder.CheckBoxBuilder;
import buddha.swinglet.builder.CheckBoxGroupBuilder;
import buddha.swinglet.builder.ConfirmPopoverBuilder;
import buddha.swinglet.builder.DateTimePickerBuilder;
import buddha.swinglet.builder.DescriptionBuilder;
import buddha.swinglet.builder.DrawerBuilder;
import buddha.swinglet.builder.DropdownBuilder;
import buddha.swinglet.builder.ErrorDialogBuilder;
import buddha.swinglet.builder.JCollapseBuilder;
import buddha.swinglet.builder.JCollapsePanelBuilder;
import buddha.swinglet.builder.JImageViewerBuilder;
import buddha.swinglet.builder.LabelBuilder;
import buddha.swinglet.builder.LogViewBuilder;
import buddha.swinglet.builder.FormBuilder;
import buddha.swinglet.builder.MessageBuilder;
import buddha.swinglet.builder.ModalBuilder;
import buddha.swinglet.builder.NotificationBuilder;
import buddha.swinglet.builder.PaginationBuilder;
import buddha.swinglet.builder.RadioButtonBuilder;
import buddha.swinglet.builder.RadioGroupBuilder;
import buddha.swinglet.builder.PagedTableBuilder;
import buddha.swinglet.builder.SplitPaneBuilder;
import buddha.swinglet.builder.TableBuilder;
import buddha.swinglet.builder.MultiSelectComboBoxBuilder;
import buddha.swinglet.builder.StepsBuilder;
import buddha.swinglet.builder.SkeletonBuilder;
import buddha.swinglet.builder.SwitchBuilder;
import buddha.swinglet.builder.TextAreaBuilder;
import buddha.swinglet.builder.TransferBuilder;
import buddha.swinglet.builder.TreeSelectBuilder;
import buddha.swinglet.builder.TextFieldBuilder;
import buddha.swinglet.builder.PanelBuilder;
import buddha.swinglet.builder.PasswordFieldBuilder;
import buddha.swinglet.builder.FrameBuilder;
import buddha.swinglet.builder.WatermarkBuilder;
import buddha.swinglet.icon.IconLibrary;
import buddha.swinglet.icon.IconLibraries;
import buddha.swinglet.icon.SvgIcons;
import buddha.swinglet.util.BackgroundTask;
import buddha.swinglet.util.Edt;
import com.formdev.flatlaf.FlatDarculaLaf;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;
import com.formdev.flatlaf.ui.FlatHTML;

import javax.swing.Icon;
import javax.swing.UIManager;
import javax.swing.table.TableModel;
import java.io.File;
import java.net.URL;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;

/**
 * 框架统一入口：组件工厂、图标使用、外观安装、EDT 调度。
 */
public final class Swinglet {

    private Swinglet() {
    }

    /**
     * 安装 FlatLaf 与框架默认外观。应在创建任何 Swing 组件之前调用。
     */
    public static void install() {
        onEdt(() -> {
            installLookAndFeel();
            return null;
        });
    }

    // ---------------------------------------------------------------------
    // 统一组件工厂
    // ---------------------------------------------------------------------

    /**
     * 创建按钮 Builder。
     *
     * @param text 按钮文字
     * @return 按钮 Builder
     */
    public static ButtonBuilder button(String text) {
        return new ButtonBuilder(text);
    }

    /**
     * 创建只读描述列表 Builder。
     *
     * @return 描述列表 Builder
     */
    public static DescriptionBuilder description() {
        return new DescriptionBuilder();
    }

    /**
     * 创建 Bean 表单 Builder。
     *
     * @param bean Bean 对象
     * @param <T>  Bean 类型
     * @return 表单 Builder
     */
    public static <T> FormBuilder<T> form(T bean) {
        return new FormBuilder<>(bean);
    }

    /**
     * 创建模态框 Builder。
     *
     * @param form 表单
     * @param <T>  Bean 类型
     * @return 模态框 Builder
     */
    public static ModalBuilder modal(javax.swing.JComponent content) {
        return new ModalBuilder(content);
    }

    /**
     * 创建抽屉 Builder。
     *
     * @param content 抽屉内容
     * @return 抽屉 Builder
     */
    public static DrawerBuilder drawer(javax.swing.JComponent content) {
        return new DrawerBuilder(content);
    }

    /**
     * 创建空抽屉 Builder。
     *
     * @return 抽屉 Builder
     */
    public static DrawerBuilder drawer() {
        return new DrawerBuilder(new javax.swing.JPanel());
    }

    /**
     * 创建步骤条 Builder。
     *
     * @return 步骤条 Builder
     */
    public static StepsBuilder steps() {
        return new StepsBuilder();
    }

    /**
     * 创建面包屑 Builder。
     *
     * <p>面包屑展示当前位置的层级路径，末项为当前项，其余层级可点击导航：</p>
     *
     * <pre>{@code
     * JBreadcrumb breadcrumb = Swinglet.breadcrumb()
     *         .item("首页", "/")
     *         .item("商品列表", "/products")
     *         .item("商品详情", "/products/1001")
     *         .onNavigate(item -> router.push(item.getValue()))
     *         .build();
     * }</pre>
     *
     * @return 面包屑 Builder
     */
    public static BreadcrumbBuilder breadcrumb() {
        return new BreadcrumbBuilder();
    }

    /**
     * 创建树选择器 Builder。
     *
     * @param items 树节点
     * @param <T>   值类型
     * @return 树选择器 Builder
     */
    public static <T> TreeSelectBuilder<T> treeSelect(
            java.util.Collection<buddha.swinglet.component.TreeSelectNode<T>> items) {
        return new TreeSelectBuilder<>(items);
    }

    /**
     * 创建空树选择器 Builder。
     *
     * @param <T> 值类型
     * @return 树选择器 Builder
     */
    public static <T> TreeSelectBuilder<T> treeSelect() {
        return new TreeSelectBuilder<>();
    }

    /**
     * 创建分页器 Builder。
     *
     * @return 分页器 Builder
     */
    public static PaginationBuilder pagination() {
        return new PaginationBuilder();
    }

    /**
     * 创建绑定 JTable 分页模型的分页器 Builder。
     *
     * @param model 分页表格模型
     * @return 分页器 Builder
     */
    public static PaginationBuilder pagination(
            buddha.swinglet.component.PagedTableModel model) {
        return new PaginationBuilder().model(model);
    }

    /**
     * 创建表格 Builder。
     *
     * @return 表格 Builder
     */
    public static TableBuilder table() {
        return new TableBuilder();
    }

    /**
     * 创建带数据模型的表格 Builder。
     *
     * @param model 数据模型
     * @return 表格 Builder
     */
    public static TableBuilder table(javax.swing.table.TableModel model) {
        return new TableBuilder(model);
    }

    /**
     * 创建分页表格 Builder（表格 + 分页条一体，默认开启跨页排序）。
     *
     * @return 分页表格 Builder
     */
    public static PagedTableBuilder pagedTable() {
        return new PagedTableBuilder();
    }

    /**
     * 创建分页表格 Builder（表格 + 分页条一体，默认开启跨页排序）。
     *
     * @param model 源数据模型
     * @return 分页表格 Builder
     */
    public static PagedTableBuilder pagedTable(javax.swing.table.TableModel model) {
        return new PagedTableBuilder(model);
    }

    /**
     * 创建穿梭框 Builder。
     *
     * @param items 数据项
     * @param <T>   值类型
     * @return 穿梭框 Builder
     */
    public static <T> TransferBuilder<T> transfer(
            java.util.Collection<buddha.swinglet.component.TransferItem<T>> items) {
        return new TransferBuilder<>(items);
    }

    /**
     * 创建空穿梭框 Builder。
     *
     * @param <T> 值类型
     * @return 穿梭框 Builder
     */
    public static <T> TransferBuilder<T> transfer() {
        return new TransferBuilder<>();
    }

    /**
     * 创建轻量消息 Builder。
     *
     * @param text 消息文本
     * @return 消息 Builder
     */
    public static MessageBuilder message(String text) {
        return new MessageBuilder(text);
    }

    /**
     * 创建运行时异常对话框 Builder。
     *
     * <p>对话框显示异常摘要，并可展开完整堆栈：</p>
     *
     * <pre>{@code
     * Swinglet.errorDialog(ex)
     *         .owner(frame)
     *         .title("保存失败")
     *         .showAndWait();
     * }</pre>
     *
     * @param throwable 要展示的异常，允许为 null
     * @return 错误对话框 Builder
     */
    public static ErrorDialogBuilder errorDialog(Throwable throwable) {
        return new ErrorDialogBuilder(throwable);
    }

    /**
     * 创建运行时异常对话框 Builder，并指定自定义摘要。
     *
     * @param message   自定义摘要文字
     * @param throwable 要展示的异常，允许为 null
     * @return 错误对话框 Builder
     */
    public static ErrorDialogBuilder errorDialog(String message, Throwable throwable) {
        return new ErrorDialogBuilder(throwable).message(message);
    }

    /**
     * 创建通知 Builder。
     *
     * @return 通知 Builder
     */
    public static NotificationBuilder notification() {
        return new NotificationBuilder();
    }

    /**
     * 创建带标题的通知 Builder。
     *
     * @param title 标题
     * @return 通知 Builder
     */
    public static NotificationBuilder notification(String title) {
        return new NotificationBuilder().title(title);
    }

    /**
     * 创建模态框 Builder。
     *
     * @param owner 父窗口
     * @param form  表单
     * @param <T>   Bean 类型
     * @return 模态框 Builder
     */
    public static ModalBuilder modal(java.awt.Window owner,
                                     javax.swing.JComponent content) {
        return new ModalBuilder(content).owner(owner);
    }

    /**
     * 创建开关 Builder。
     *
     * @return 开关 Builder
     */
    public static SwitchBuilder switchButton() {
        return new SwitchBuilder("");
    }

    /**
     * 创建带标题的开关 Builder。
     *
     * @param text 标题文字
     * @return 开关 Builder
     */
    public static SwitchBuilder switchButton(String text) {
        return new SwitchBuilder(text);
    }

    /**
     * 创建复选框 Builder，构建原生 {@link javax.swing.JCheckBox}。
     *
     * @return 复选框 Builder
     */
    public static CheckBoxBuilder checkBox() {
        return new CheckBoxBuilder("");
    }

    /**
     * 创建带文字的复选框 Builder，构建原生 {@link javax.swing.JCheckBox}。
     *
     * @param text 复选框文字
     * @return 复选框 Builder
     */
    public static CheckBoxBuilder checkBox(String text) {
        return new CheckBoxBuilder(text);
    }

    /**
     * 创建单选框 Builder，构建原生 {@link javax.swing.JRadioButton}。
     *
     * @return 单选框 Builder
     */
    public static RadioButtonBuilder radioButton() {
        return new RadioButtonBuilder("");
    }

    /**
     * 创建带文字的单选框 Builder，构建原生 {@link javax.swing.JRadioButton}。
     *
     * @param text 单选框文字
     * @return 单选框 Builder
     */
    public static RadioButtonBuilder radioButton(String text) {
        return new RadioButtonBuilder(text);
    }

    /**
     * 创建复选框组 Builder，构建原生 {@link javax.swing.JPanel}。
     *
     * @return 复选框组 Builder
     */
    public static CheckBoxGroupBuilder checkBoxGroup() {
        return new CheckBoxGroupBuilder();
    }

    /**
     * 创建单选组 Builder，构建原生 {@link javax.swing.JPanel}。
     *
     * @return 单选组 Builder
     */
    public static RadioGroupBuilder radioGroup() {
        return new RadioGroupBuilder();
    }

    /**
     * 创建标签 Builder。
     *
     * @param text 标签文字
     * @return 标签 Builder
     */
    public static LabelBuilder label(String text) {
        return new LabelBuilder(text);
    }

    /**
     * 创建文本框 Builder。
     *
     * @return 文本框 Builder
     */
    public static TextFieldBuilder textField() {
        return new TextFieldBuilder();
    }

    /**
     * 创建带初始文本的文本框 Builder。
     *
     * @param text 初始文本
     * @return 文本框 Builder
     */
    public static TextFieldBuilder textField(String text) {
        return new TextFieldBuilder(text);
    }

    /**
     * 创建密码框 Builder。
     *
     * @return 密码框 Builder
     */
    public static PasswordFieldBuilder passwordField() {
        return new PasswordFieldBuilder();
    }

    /**
     * 创建带初始密码的密码框 Builder。
     *
     * @param text 初始密码
     * @return 密码框 Builder
     */
    public static PasswordFieldBuilder passwordField(String text) {
        return new PasswordFieldBuilder(text);
    }

    /**
     * 创建多行文本域 Builder。
     *
     * <p>文本域自带滚动：内容超出可视高度时出现纵向滚动条；内部仍然是原生
     * {@code JTextArea}，通过 {@code getTextArea()} 获取。</p>
     *
     * <pre>{@code
     * JTextAreaPane area = Swinglet.textArea()
     *         .rows(6)
     *         .maxLength(200)
     *         .build();
     * }</pre>
     *
     * @return 文本域 Builder
     */
    public static TextAreaBuilder textArea() {
        return new TextAreaBuilder();
    }

    /**
     * 创建带初始文本的多行文本域 Builder。
     *
     * @param text 初始文本
     * @return 文本域 Builder
     */
    public static TextAreaBuilder textArea(String text) {
        return new TextAreaBuilder(text);
    }

    /**
     * 创建音频播放器 Builder。
     *
     * @return 音频播放器 Builder
     */
    public static AudioPlayerBuilder audioPlayer() {
        return new AudioPlayerBuilder();
    }

    /**
     * 创建音频播放器 Builder，并打开指定文件。
     *
     * @param file 音频文件
     * @return 音频播放器 Builder
     */
    public static AudioPlayerBuilder audioPlayer(File file) {
        return new AudioPlayerBuilder().track(file);
    }

    /**
     * 创建音频播放器 Builder，并设置初始曲目。
     *
     * @param track 曲目
     * @return 音频播放器 Builder
     */
    public static AudioPlayerBuilder audioPlayer(AudioTrack track) {
        return new AudioPlayerBuilder().track(track);
    }

    /**
     * 创建日期选择器 Builder。
     *
     * @return 日期选择器 Builder
     */
    public static DateTimePickerBuilder datePicker() {
        return new DateTimePickerBuilder(buddha.swinglet.component.DateTimePickerMode.DATE);
    }

    /**
     * 创建带初始值的日期选择器 Builder。
     *
     * @param date 初始日期
     * @return 日期选择器 Builder
     */
    public static DateTimePickerBuilder datePicker(java.time.LocalDate date) {
        return datePicker().date(date);
    }

    /**
     * 创建日期时间选择器 Builder。
     *
     * @return 日期时间选择器 Builder
     */
    public static DateTimePickerBuilder dateTimePicker() {
        return new DateTimePickerBuilder(buddha.swinglet.component.DateTimePickerMode.DATE_TIME);
    }

    /**
     * 创建带初始值的日期时间选择器 Builder。
     *
     * @param dateTime 初始日期时间
     * @return 日期时间选择器 Builder
     */
    public static DateTimePickerBuilder dateTimePicker(java.time.LocalDateTime dateTime) {
        return dateTimePicker().dateTime(dateTime);
    }

    /**
     * 创建时间选择器 Builder。
     *
     * @return 时间选择器 Builder
     */
    public static DateTimePickerBuilder timePicker() {
        return new DateTimePickerBuilder(buddha.swinglet.component.DateTimePickerMode.TIME);
    }

    /**
     * 创建带初始值的时间选择器 Builder。
     *
     * @param time 初始时间
     * @return 时间选择器 Builder
     */
    public static DateTimePickerBuilder timePicker(java.time.LocalTime time) {
        return timePicker().time(time);
    }

    /**
     * 创建确认 Popover Builder。
     *
     * @return 确认 Popover Builder
     */
    public static ConfirmPopoverBuilder confirmPopover() {
        return new ConfirmPopoverBuilder();
    }

    /**
     * 创建带标题和说明的确认 Popover Builder。
     *
     * @param title   标题
     * @param message 说明
     * @return 确认 Popover Builder
     */
    public static ConfirmPopoverBuilder confirmPopover(String title, String message) {
        return new ConfirmPopoverBuilder().title(title).message(message);
    }

    /**
     * 创建 Dropdown Builder。
     *
     * @return Dropdown Builder
     */
    public static DropdownBuilder dropdown() {
        return new DropdownBuilder();
    }

    /**
     * 创建绑定到指定触发组件的 Dropdown Builder。
     *
     * @param trigger 触发组件
     * @return Dropdown Builder
     */
    public static DropdownBuilder dropdown(java.awt.Component trigger) {
        return dropdown().trigger(trigger);
    }

    /**
     * 创建只读日志展示组件 Builder。
     *
     * @return 日志组件 Builder
     */
    public static LogViewBuilder logView() {
        return new LogViewBuilder();
    }

    /**
     * 创建使用 MigLayout 的面板 Builder。
     *
     * @param layoutConstraints MigLayout 布局约束
     * @return 面板 Builder
     */
    public static PanelBuilder panel(String layoutConstraints) {
        return new PanelBuilder(layoutConstraints, "", "");
    }

    /**
     * 创建使用 MigLayout 的面板 Builder。
     *
     * @param layoutConstraints MigLayout 布局约束
     * @param columnConstraints MigLayout 列约束
     * @return 面板 Builder
     */
    public static PanelBuilder panel(String layoutConstraints, String columnConstraints) {
        return new PanelBuilder(layoutConstraints, columnConstraints, "");
    }

    /**
     * 创建使用 MigLayout 的面板 Builder。
     *
     * @param layoutConstraints MigLayout 布局约束
     * @param columnConstraints MigLayout 列约束
     * @param rowConstraints    MigLayout 行约束
     * @return 面板 Builder
     */
    public static PanelBuilder panel(String layoutConstraints, String columnConstraints,
                                     String rowConstraints) {
        return new PanelBuilder(layoutConstraints, columnConstraints, rowConstraints);
    }

    /**
     * 纵向排列的常用面板预设。
     *
     * @param gap 行间距（像素）
     * @return 面板 Builder
     */
    public static PanelBuilder vBox(int gap) {
        return new PanelBuilder(
                "fillx, wrap 1, gapy " + nonNegativeGap(gap),
                "[grow,fill]",
                "[]");
    }

    /**
     * 横向排列的常用面板预设。
     *
     * @param gap 列间距（像素）
     * @return 面板 Builder
     */
    public static PanelBuilder hBox(int gap) {
        return new PanelBuilder(
                "fillx, gapx " + nonNegativeGap(gap),
                "[]",
                "[]");
    }

    /**
     * 页面级面板：填满父容器，默认 24px 内边距。
     *
     * @return 面板 Builder
     */
    public static PanelBuilder page() {
        return new PanelBuilder("fill, insets 24", "[grow,fill]", "[grow,fill]");
    }

    /**
     * 创建水印 Builder。
     *
     * <p>水印可以挂到面板上，也可以单独放进任意容器：</p>
     *
     * <pre>{@code
     * JWatermark mark = Swinglet.watermark("内部资料")
     *         .direction(WatermarkDirection.DIAGONAL)
     *         .density(WatermarkDensity.DENSE)
     *         .build();
     *
     * JPanel panel = Swinglet.panel("fill").watermark(mark).build();
     * }</pre>
     *
     * @return 水印 Builder
     */
    public static WatermarkBuilder watermark() {
        return new WatermarkBuilder();
    }

    /**
     * 创建带文字的水印 Builder。
     *
     * @param text 水印文字
     * @return 水印 Builder
     */
    public static WatermarkBuilder watermark(String text) {
        return new WatermarkBuilder().text(text);
    }

    /**
     * 创建骨架屏 Builder。
     *
     * <p>骨架屏是面板的一个选项：面板刷新或等待数据时展示默认骨架框。</p>
     *
     * <pre>{@code
     * JSkeleton skeleton = Swinglet.skeleton()
     *         .rows(3)
     *         .build();
     *
     * JEventPanel panel = Swinglet.panel("fill")
     *         .add(Swinglet.label("名称"))
     *         .skeleton(skeleton)
     *         .build();
     *
     * skeleton.showSkeleton();   // 展示骨架框
     * skeleton.hideSkeleton();   // 恢复内容
     * }</pre>
     *
     * @return 骨架屏 Builder
     */
    public static SkeletonBuilder skeleton() {
        return new SkeletonBuilder();
    }

    /**
     * 创建窗口 Builder。
     *
     * @param title 窗口标题
     * @return 窗口 Builder
     */
    public static FrameBuilder frame(String title) {
        return new FrameBuilder(title);
    }

    /**
     * 创建分割面板 Builder，构建原生 {@link javax.swing.JSplitPane}。
     *
     * @return 分割面板 Builder
     */
    public static SplitPaneBuilder splitPane() {
        return new SplitPaneBuilder();
    }

    /**
     * 创建分割面板 Builder，构建原生 {@link javax.swing.JSplitPane}。
     *
     * <pre>{@code
     * JSplitPane split = Swinglet.splitPane(left, right)
     *         .horizontal()
     *         .dividerLocation(240)
     *         .build();
     * }</pre>
     *
     * @param first  第一块内容（水平分割时为左侧，垂直分割时为上侧）
     * @param second 第二块内容
     * @return 分割面板 Builder
     */
    public static SplitPaneBuilder splitPane(java.awt.Component first, java.awt.Component second) {
        return new SplitPaneBuilder().first(first).second(second);
    }

    /**
     * 创建分割面板 Builder，构建原生 {@link javax.swing.JSplitPane}。
     *
     * @param first  第一块内容 Builder
     * @param second 第二块内容 Builder
     * @return 分割面板 Builder
     */
    public static SplitPaneBuilder splitPane(Builder<? extends java.awt.Component> first,
                                             Builder<? extends java.awt.Component> second) {
        return new SplitPaneBuilder().first(first).second(second);
    }

    /**
     * 创建图片查看器 Builder。
     *
     * @return 图片查看器 Builder
     */
    public static JImageViewerBuilder imageViewer() {
        return new JImageViewerBuilder();
    }

    /**
     * 创建图片查看器 Builder，并打开指定文件。
     *
     * @param file 图片文件
     * @return 图片查看器 Builder
     */
    public static JImageViewerBuilder imageViewer(File file) {
        return new JImageViewerBuilder().file(file);
    }

    /**
     * 创建折叠面板（单项）Builder，构建原生
     * {@link buddha.swinglet.component.JCollapsePanel}。
     *
     * @param title 头部标题
     * @return 折叠面板 Builder
     */
    public static JCollapsePanelBuilder collapsePanel(String title) {
        return new JCollapsePanelBuilder(title);
    }

    /**
     * 创建折叠面板分组 Builder，构建原生
     * {@link buddha.swinglet.component.JCollapse}。
     *
     * <pre>{@code
     * JCollapse group = Swinglet.collapse()
     *         .panel(Swinglet.collapsePanel("基本信息").content(form))
     *         .panel(Swinglet.collapsePanel("高级设置").content(advanced))
     *         .accordion(true)
     *         .build();
     * }</pre>
     *
     * @return 折叠面板分组 Builder
     */
    public static JCollapseBuilder collapse() {
        return new JCollapseBuilder();
    }

    /**
     * 创建多选 ComboBox Builder。
     *
     * @param <E> 选项类型
     * @return 多选 ComboBox Builder
     */
    public static <E> MultiSelectComboBoxBuilder<E> multiSelectComboBox() {
        return new MultiSelectComboBoxBuilder<>();
    }

    /**
     * 创建带候选列表的多选 ComboBox Builder。
     *
     * @param items 候选项
     * @param <E>   选项类型
     * @return 多选 ComboBox Builder
     */
    public static <E> MultiSelectComboBoxBuilder<E> multiSelectComboBox(Collection<E> items) {
        return new MultiSelectComboBoxBuilder<>(items);
    }

    // ---------------------------------------------------------------------
    // 图标
    // ---------------------------------------------------------------------

    /**
     * 使用默认尺寸 24 创建已发现图标库中的图标。
     *
     * <p>图标库通过 {@link java.util.ServiceLoader} 发现，并以图标库导出的类型化句柄定位；
     * 例如 Ant Design 图标库的句柄为 {@code AntdIconLibrary.ANTD}，图标名形如
     * {@code "home-outlined"}、{@code "star-filled"}。</p>
     *
     * @param library 已注册的图标库句柄
     * @param name    图标名
     * @return 标准图标
     * @throws IllegalArgumentException 图标库或图标不存在
     */
    public static Icon icon(IconLibrary library, String name) {
        return IconLibraries.icon(library, name);
    }

    /**
     * 创建已发现图标库中指定尺寸的图标。
     *
     * @param library 已注册的图标库句柄
     * @param name    图标名
     * @param size    逻辑像素边长，必须大于 0
     * @return 标准图标
     * @throws IllegalArgumentException 图标库或图标不存在，或尺寸非法
     */
    public static Icon icon(IconLibrary library, String name, int size) {
        return IconLibraries.icon(library, name, size);
    }

    /**
     * 返回已发现的图标库句柄，按库标识排序。
     *
     * @return 图标库句柄列表
     */
    public static List<IconLibrary> iconLibraries() {
        return IconLibraries.libraries();
    }

    /**
     * 返回指定图标库的全部图标名，按名称排序。
     *
     * @param library 已注册的图标库句柄
     * @return 图标名集合
     * @throws IllegalArgumentException 图标库不存在
     */
    public static Set<String> iconNames(IconLibrary library) {
        return IconLibraries.iconNames(library);
    }

    /**
     * 从 classpath 资源创建使用固有尺寸的 SVG 图标。
     *
     * @param resource classpath 资源路径，可带或不带前导 {@code /}
     * @return 标准图标
     * @throws IllegalArgumentException 资源不存在或不是有效 SVG
     */
    public static Icon svg(String resource) {
        return SvgIcons.resource(resource);
    }

    /**
     * 从 classpath 资源创建指定尺寸的 SVG 图标。
     *
     * @param resource classpath 资源路径，可带或不带前导 {@code /}
     * @param width    逻辑宽度，必须大于 0
     * @param height   逻辑高度，必须大于 0
     * @return 标准图标
     */
    public static Icon svg(String resource, int width, int height) {
        return SvgIcons.resource(resource, width, height);
    }

    /**
     * 从 URL 创建使用固有尺寸的 SVG 图标。
     *
     * @param url SVG 地址
     * @return 标准图标
     */
    public static Icon svg(URL url) {
        return SvgIcons.of(url);
    }

    /**
     * 从 URL 创建指定尺寸的 SVG 图标。
     *
     * @param url    SVG 地址
     * @param width  逻辑宽度，必须大于 0
     * @param height 逻辑高度，必须大于 0
     * @return 标准图标
     */
    public static Icon svg(URL url, int width, int height) {
        return SvgIcons.of(url, width, height);
    }

    /**
     * 从本地文件创建使用固有尺寸的 SVG 图标。
     *
     * @param file SVG 文件
     * @return 标准图标
     */
    public static Icon svg(Path file) {
        return SvgIcons.of(file);
    }

    /**
     * 从本地文件创建指定尺寸的 SVG 图标。
     *
     * @param file   SVG 文件
     * @param width  逻辑宽度，必须大于 0
     * @param height 逻辑高度，必须大于 0
     * @return 标准图标
     */
    public static Icon svg(Path file, int width, int height) {
        return SvgIcons.of(file, width, height);
    }

    private static int nonNegativeGap(int gap) {
        if (gap < 0) {
            throw new IllegalArgumentException("gap must not be negative");
        }
        return gap;
    }

    /**
     * 在 EDT 上异步执行任务；如果当前已经是 EDT，则直接执行。
     *
     * @param task 任务
     */
    public static void onEdt(Runnable task) {
        Edt.run(task);
    }

    /**
     * 在 EDT 上同步执行任务并返回结果；如果当前已经是 EDT，则直接执行。
     *
     * @param task 任务
     * @param <T>  结果类型
     * @return 任务结果
     */
    public static <T> T onEdt(Callable<T> task) {
        return Edt.call(task);
    }

    private static JLoading loading;

    /**
     * 获取全局 loading 单例。
     *
     * <p>Loading 可作用于目标组件，也可以作用于当前活动窗口；显示期间会拦截
     * 目标和窗口的鼠标、滚轮、键盘事件。</p>
     *
     * @return 全局 Loading
     */
    public static synchronized JLoading loading() {
        if (loading == null) {
            loading = new JLoading();
        }
        return loading;
    }

    // ---------------------------------------------------------------------
    // 后台任务
    // ---------------------------------------------------------------------

    /**
     * 创建后台任务，在后台线程执行工作体。
     *
     * <p>所有回调都在 EDT 上执行，因此可以直接在里面更新界面：</p>
     *
     * <pre>{@code
     * Swinglet.background(() -> repository.loadUsers())
     *         .onSuccess(users -> table.setModel(toModel(users)))
     *         .onError(ex -> Swinglet.errorDialog(ex).showAndWait())
     *         .onFinally(() -> Swinglet.loading().close())
     *         .start();
     * }</pre>
     *
     * <p>未设置 {@code onError} 时失败会被静默忽略，异常只保留在
     * {@link BackgroundTask#future()} 中。</p>
     *
     * @param work 工作体
     * @param <T>  结果类型
     * @return 后台任务句柄
     */
    public static <T> BackgroundTask<T> background(java.util.concurrent.Callable<T> work) {
        return BackgroundTask.create(work);
    }

    /**
     * 创建后台任务，工作体可以发布进度并回切 EDT。
     *
     * <pre>{@code
     * Swinglet.background(task -> {
     *             for (File file : files) {
     *                 process(file);
     *                 task.progress("已处理 " + file.getName());
     *             }
     *             return files.size();
     *         })
     *         .onProgress(progress -> status.setText(progress.message()))
     *         .onSuccess(count -> status.setText("完成 " + count + " 项"))
     *         .start();
     * }</pre>
     *
     * @param work 工作体
     * @param <T>  结果类型
     * @return 后台任务句柄
     */
    public static <T> BackgroundTask<T> background(BackgroundTask.Work<T> work) {
        return BackgroundTask.create(work);
    }

    /**
     * 创建无返回值的后台任务。
     *
     * @param work 工作体
     * @return 后台任务句柄
     */
    public static BackgroundTask<Void> background(Runnable work) {
        return BackgroundTask.create(work);
    }

    private static void installLookAndFeel() {
        FlatLaf.setup(new FlatMacDarkLaf());

        UIManager.put("Component.arc", 8);
        UIManager.put("Button.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("ScrollBar.showButtons", false);

    }

    // ---------------------------------------------------------------------
    // 全局异常处理
    // ---------------------------------------------------------------------

    /**
     * 安装全局未捕获异常处理器。
     *
     * <p>安装后，任何线程（含 EDT）上未被捕获的异常都会弹出
     * {@link buddha.swinglet.component.JErrorDialog}，并仍然转交安装前的处理器，
     * 保证栈信息不丢失。重复调用不会叠加。</p>
     *
     * <p>{@link #install()} 不会自动安装本处理器，需要显式调用。</p>
     */
    public static void installErrorHandler() {
        ErrorHandler.install();
    }

    /**
     * 卸载全局未捕获异常处理器，并还原安装前的处理器。
     */
    public static void uninstallErrorHandler() {
        ErrorHandler.uninstall();
    }

    /**
     * 是否已安装全局未捕获异常处理器。
     *
     * @return true 表示已安装
     */
    public static boolean isErrorHandlerInstalled() {
        return ErrorHandler.isInstalled();
    }
}
