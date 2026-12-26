# 图片查看器

```java
import buddha.swinglet.Swinglet;
import buddha.swinglet.component.JImageViewer;

import java.io.File;

JImageViewer viewer = Swinglet.imageViewer()
        .thumbnails(true)
        .build();

viewer.open(new File("photo.jpg"));
```

## 演示

```bash
# 运行交互 demo
./gradlew :swinglet-demo:imageViewer

# 无头生成截图
./gradlew :swinglet-demo:imageViewerSnapshot
```

---

[← 返回组件索引](../README.md)
