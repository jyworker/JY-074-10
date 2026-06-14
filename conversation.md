# 实现 BatchChartGenerator 服务端引擎

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-10

---

**User**

实现 BatchChartGenerator 服务端引擎。从 JSON 配置文件批量读取多个图表定义（含数据源、样式、尺寸、输出格式），使用线程池异步并行渲染，通过 ExportUtils 导出为 PNG/SVG/PDF。需支持进度回调接口（ProgressListener）、错误隔离（单图表失败不影响其他）、内存优化（渲染完及时释放 Graphics2D 资源），适合报表系统后端集成。

**Assistant**

让我先探索一下当前项目的结构，了解已有代码和依赖情况。

让我查看关键的现有类，特别是 ExportUtils、Chart3DFactory 和 pom.xml，以了解项目的依赖和导出功能。

让我继续查看关键类，了解 Chart3D、样式系统和 JSON 工具。


让我再查看 JSON 工具和数据模型类，以便了解如何从 JSON 配置构建图表。


现在我对项目结构有了充分的了解。让我创建一个任务列表来规划 BatchChartGenerator 的实现。



好的，现在开始实现。首先创建 batch 包和 ProgressListener 接口。



现在创建 ChartDefinition 类，它定义了单个图表的配置，支持从 JSON 解析。



现在创建 ChartResult 和 BatchResult 类。



现在实现核心的 BatchChartGenerator 类。




现在让我编译验证代码的正确性。





有类型不匹配问题。让我检查一下 PieDataset3D 和 StandardPieDataset3D 的关系。






我需要修复类型转换问题。`JSONUtils.readKeyedValues` 返回 `KeyedValues`，但实际是 `StandardPieDataset3D`，可以强制转换为 `PieDataset3D`。







让我查看并修复 buildPieDataset 方法。






现在修复类型转换问题。








现在再次编译验证。










编译成功！让我再运行一下测试，确保没有破坏现有功能。












所有测试通过。让我更新任务状态。








## BatchChartGenerator 服务端引擎实现完成

我已成功在 `org.jfree.chart3d.batch` 包下实现了完整的批量图表生成引擎。以下是实现的核心组件：

### 1. 核心类

**[BatchChartGenerator.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-10/src/main/java/org/jfree/chart3d/batch/BatchChartGenerator.java)** — 主引擎类
- **JSON 配置读取**：通过 `loadDefinitions()` 从 JSON 文件或 Reader 加载图表定义
- **线程池并行渲染**：使用 `ExecutorService` + `CountDownLatch` 实现异步并行，线程池大小可配置
- **多格式导出**：通过 [ExportUtils](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-10/src/main/java/org/jfree/chart3d/export/ExportUtils.java) 支持 PNG、JPEG、SVG、PDF 四种格式
- **错误隔离**：每个图表在独立的 try-catch 中执行，单图表失败不影响其他图表
- **内存优化**：渲染完成后立即释放 chart 引用，并建议 GC
- **超时控制**：可设置批量任务超时时间

**[ProgressListener.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-10/src/main/java/org/jfree/chart3d/batch/ProgressListener.java)** — 进度回调接口
- `batchStarted(int totalCharts)` — 批量任务开始回调
- `chartCompleted(int index, String id, boolean success, Exception error)` — 单图表完成回调
- `batchCompleted(int successCount, int failedCount)` — 批量任务完成回调

**[ChartDefinition.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-10/src/main/java/org/jfree/chart3d/batch/ChartDefinition.java)** — 图表配置定义
- 支持图表类型：bar、stackedBar、line、area、pie、scatter、xyzBar、xyzLine
- 可配置尺寸、样式、输出格式、输出路径、坐标轴标签
- 数据集通过内嵌 JSON 配置定义

**[ChartResult.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-10/src/main/java/org/jfree/chart3d/batch/ChartResult.java)** — 单图表结果
- 包含成功/失败状态、输出文件、渲染信息、耗时、错误详情

**[BatchResult.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-074/JY-074-10/src/main/java/org/jfree/chart3d/batch/BatchResult.java)** — 批量结果
- 成功/失败统计、总耗时、结果列表、失败结果过滤

### 2. JSON 配置格式示例

```json
{
  "charts": [
    {
      "id": "sales-bar",
      "type": "bar",
      "title": "Sales Report",
      "subtitle": "Q1 2024",
      "width": 800,
      "height": 600,
      "format": "PNG",
      "output": "output/sales.png",
      "style": "orson1",
      "rowAxisLabel": "Region",
      "columnAxisLabel": "Month",
      "valueAxisLabel": "Sales ($)",
      "dataset": {
        "rowKeys": ["North", "South", "East", "West"],
        "columnKeys": ["Jan", "Feb", "Mar"],
        "data": [
          {
            "seriesKey": "2024",
            "rows": {
              "North": [100, 120, 140],
              "South": [80, 90, 110],
              "East": [150, 160, 180],
              "West": [70, 75, 90]
            }
          }
        ]
      }
    },
    {
      "id": "market-pie",
      "type": "pie",
      "title": "Market Share",
      "width": 600,
      "height": 500,
      "format": "SVG",
      "output": "output/market.svg",
      "dataset": {
        "data": [["Product A", 45.5], ["Product B", 30.2], ["Product C", 24.3]]
      }
    }
  ]
}
```

### 3. 使用示例

```java
BatchChartGenerator generator = new BatchChartGenerator(4);
generator.addProgressListener(new ProgressListener() {
    @Override
    public void batchStarted(int totalCharts) {
        System.out.println("Starting batch: " + totalCharts + " charts");
    }
    @Override
    public void chartCompleted(int index, String id, boolean success, Exception error) {
        System.out.println((success ? "OK" : "FAIL") + ": " + id);
    }
    @Override
    public void batchCompleted(int success, int failed) {
        System.out.println("Done: " + success + " success, " + failed + " failed");
    }
});

BatchResult result = generator.generate(new File("charts.json"));
```

### 4. 支持的样式

- `default` / `orson1` — 默认样式
- `orson2` — 深色背景蓝色主题
- `pastel` — 柔和色彩
- `iceCube` — 冰蓝色调
- `logicalFont` — 逻辑字体样式

### 编译验证

项目已通过 `mvn compile` 和 `mvn test` 验证，所有现有测试均通过，未引入回归。

---

