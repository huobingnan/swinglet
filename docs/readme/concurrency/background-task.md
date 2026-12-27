# 后台任务

在后台线程执行耗时工作，把结果回调到 EDT，直接在回调里更新界面。

```java
Swinglet.background(() -> repository.loadUsers())
        .onSuccess(users -> table.setModel(toModel(users)))
        .onError(ex -> Swinglet.errorDialog(ex).showAndWait())
        .onFinally(() -> Swinglet.loading().close())
        .start();
```

## 选项

| 方法 | 说明 |
| :--- | :--- |
| `.onSuccess(Consumer<T>)` | 成功回调，在 EDT 上执行 |
| `.onError(Consumer<Throwable>)` | 失败回调，在 EDT 上执行，收到的是原始异常 |
| `.onCancel(Runnable)` | 取消回调，在 EDT 上执行 |
| `.onFinally(Runnable)` | 终态回调，成功、失败、取消之后都会执行一次 |
| `.onProgress(Consumer<Progress>)` | 进度回调，在 EDT 上执行 |
| `.name(String)` | 线程名后缀，便于在线程转储中识别任务 |

## 进度与中途回切 EDT

需要感知进度时，任务体可以拿到一个上下文：

```java
Swinglet.background(ctx -> {
            for (File file : files) {
                process(file);
                ctx.progress("已处理 " + file.getName(), i * 100 / total);
                ctx.ui(() -> detailLabel.setText(file.getName()));
            }
            return files.size();
        })
        .onProgress(progress -> {
            status.setText(progress.message());
            if (progress.hasPercent()) {
                bar.setValue(progress.percent());
            }
        })
        .onSuccess(count -> status.setText("完成 " + count + " 项"))
        .start();
```

- `ctx.progress(message)` / `ctx.progress(message, percent)` 发布进度，回调在 EDT 上收到。
- `ctx.ui(action)` 把一段更新切到 EDT 执行，用于任务执行途中的即时反馈。
- `ctx.isCancelled()` 判断任务是否已被取消。

## 取消

```java
BackgroundTask<String> task = Swinglet.background(() -> longRunningWork());
task.start();

// 稍后取消
task.cancel();
```

取消会触发 `onCancel` 与 `onFinally`，**不会**触发 `onError`。

## 组合与等待

```java
BackgroundTask<List<User>> task = Swinglet.background(() -> repository.loadUsers());
task.onSuccess(users -> table.setModel(toModel(users))).start();

List<User> users = task.future().get(5, TimeUnit.SECONDS);
```

## 说明

- 五个回调**全部在 EDT 上执行**，可以直接在里面更新界面。
- 任务体本身运行在工作线程上 —— 在任务体里直接改 UI **不会**自动切线程，
  必须用 `ctx.ui(...)`。
- **未设置 `onError` 时失败会被静默忽略**：异常不会弹窗也不会上报，只保留在
  `future()` 中。需要感知失败请显式设置 `onError`，或检查 `future().isCompletedExceptionally()`。
- `start()` 是必选的终态调用；只创建不启动的任务不会有任何副作用。
- 结果类型由任务体的返回值直接推断，链式调用上的 `onSuccess` 能拿到正确类型。

## 截图

![后台任务](../../images/background-task.png)

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:backgroundTaskDemo

# 无头生成截图
./gradlew :swinglet-demo:backgroundTaskSnapshot
```

---

[← 返回组件索引](../README.md)
