# 跨组件通信

`JEventPanel` 将 EventBus 生命周期收口到面板挂载/卸载：

```java
import buddha.swinglet.component.JEventPanel;
import buddha.swinglet.Swinglet;

public record UserSelected(long userId) {
}

JEventPanel panel = Swinglet.panel("fill, insets 16")
        .add(Swinglet.label("用户详情"))
        .build();

panel.on(UserSelected.class, event ->
        System.out.println("selected: " + event.userId()));

panel.post(new UserSelected(42));
```

- `addNotify` 时注册 EventBus，`removeNotify` 时反注册，`dispose` 做最终清理。
- handler 一定在 EDT 执行；父类型 handler 可以接收子类型事件。
- 支持 `postSticky` / `getSticky` / `removeSticky`。

## 截图

![JEventPanel / EventBus](../../images/eventbus.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:eventBus

# 无头生成截图
./gradlew :swinglet-demo:eventBusSnapshot
```

---

[← 返回组件索引](../README.md)
