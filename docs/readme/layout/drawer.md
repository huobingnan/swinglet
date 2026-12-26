# 抽屉

```java
JDrawer drawer = Swinglet.drawer(content)
        .title("订单详情")
        .description("右侧抽屉")
        .placement(DrawerPlacement.RIGHT)
        .size(380)
        .footer(actions)
        .closeOnMaskClick(true)
        .onClose(() -> status.setText("已关闭"))
        .build();

drawer.open(frame);
drawer.close();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.title(String)` / `.description(String)` | 标题与描述 |
| `.placement(DrawerPlacement)` | 四个方向 |
| `.size(int)` | 左右设宽、上下设高 |
| `.footer(Component)` | 底部操作区 |
| `.closeOnMaskClick(boolean)` | 点击遮罩是否关闭 |
| `.closeOnEscape(boolean)` | Esc 是否关闭 |
| `.animated(boolean)` | 是否播放滑入/滑出动画 |
| `.onOpen(...)` / `.onClose(...)` | 打开与关闭回调 |

- 支持 `TOP` / `RIGHT` / `BOTTOM` / `LEFT` 四个方向。
- 左右设置宽度，上下设置高度；内容区自动滚动。
- 带遮罩、180ms 滑入/滑出动画，点击遮罩或按 Esc 关闭。
- 打开后焦点进入抽屉，关闭后恢复原焦点；遮罩拦截鼠标点击。
- 内容可以是任意 `JComponent`，标题、描述和 footer 均可选。

## 截图

![抽屉](../../images/drawer.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:drawerDemo

# 无头生成截图
./gradlew :swinglet-demo:drawerSnapshot
```

---

[← 返回组件索引](../README.md)
