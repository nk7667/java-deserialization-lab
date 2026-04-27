# java-cc 学习演示

这个目录用于从底层理解 `ChainedTransformer` 的链式调用机制。

## 目录说明

- `com.nk7.cc.core.TransformerStep`：最小接口，模拟 Transformer 思想
- `com.nk7.cc.core.SimpleChainedTransformer`：底层链式执行器
- `com.nk7.cc.demo.LowLevelChainDemo`：不依赖第三方库的底层 demo
- `com.nk7.cc.demo.CommonsChainedTransformerDemo`：使用 commons-collections 的安全 demo
- `com.nk7.cc.demo.ChainTraceDemo`：接近 CC 常见组合的逐步跟踪 demo
- `com.nk7.cc.demo.LazyMapTriggerTraceDemo`：展示 `LazyMap` 在 `readObject` 自动流程里的触发

## 运行方式

在当前目录执行：

```bash
mvn -q -DskipTests compile
mvn -q -DskipTests exec:java "-Dexec.mainClass=com.nk7.cc.demo.LowLevelChainDemo"
mvn -q -DskipTests exec:java "-Dexec.mainClass=com.nk7.cc.demo.CommonsChainedTransformerDemo"
mvn -q -DskipTests exec:java "-Dexec.mainClass=com.nk7.cc.demo.ChainTraceDemo"
mvn -q -DskipTests exec:java "-Dexec.mainClass=com.nk7.cc.demo.LazyMapTriggerTraceDemo"
```

如果你本机没有配置 `exec-maven-plugin` 默认行为，可以直接用：

```bash
mvn -q -DskipTests package
java -cp target/classes;target/dependency/* com.nk7.cc.demo.LowLevelChainDemo
java -cp target/classes;target/dependency/* com.nk7.cc.demo.CommonsChainedTransformerDemo
java -cp target/classes;target/dependency/* com.nk7.cc.demo.ChainTraceDemo
java -cp target/classes;target/dependency/* com.nk7.cc.demo.LazyMapTriggerTraceDemo
```

## ChainedTransformer 源码理解（核心逻辑）

`ChainedTransformer` 的核心思想是：

1. 构造时保存一个 `Transformer[]`
2. 调用 `transform(input)` 时，循环数组
3. 每次把上一次结果赋值给当前输入
4. 最终返回最后一步结果

可抽象成伪代码：

```java
Object transform(Object input) {
    Object current = input;
    for (Transformer t : iTransformers) {
        current = t.transform(current);
    }
    return current;
}
```

你可以把它理解为“函数管道”：`f4(f3(f2(f1(input))))`。

---

## 两个“真实链路感”调试点

1. `ChainTraceDemo`：看清 `ConstantTransformer -> InvokerTransformer -> InvokerTransformer` 的数据流。
2. `LazyMapTriggerTraceDemo`：看清触发器不是“你手动调用”，而是“对象在自动流程中被调用”。

---

> 说明：本项目仅用于安全研究与底层原理学习，未包含命令执行 payload。
