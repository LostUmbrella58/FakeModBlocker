# 兼容性

## Java

FakeModBlocker 使用 Java 21 编译，**运行本插件需要 Java 21 或更高版本**，与服务端是哪个
Minecraft 版本无关。低于此版本的 JVM 会直接以 `UnsupportedClassVersionError` 拒绝加载——
这是 Java 版本问题，不是服务端版本问题。

## 主频道检测

- 设计目标：约 **1.8 – 1.21.11+**
- Spigot / Paper / Purpur / Folia / PandaSpigot 等
- Folia 通过兼容调度器处理

## 告示牌翻译检测

| 环境 | 预期 |
|------|------|
| Paper 1.21.5+ | 可用（有 `openVirtualSign`） |
| Paper ≤ 1.21.4 | 不可用，自动跳过 |
| 部分 Paper 分支 | 取决于是否跟进上游 API |
| Spigot | 通常无该 API，自动跳过 |

不可用时**不会**拖垮插件，仅禁用该模块。

## Soft 依赖

| 插件 | 影响 |
|------|------|
| PacketEvents | 开启后可更早拦截频道注册 |
| floodgate | `skip-bedrock-via-floodgate` 可跳过基岩玩家的告示牌检测 |
| Geyser-Spigot | `skip-bedrock-via-floodgate` 也会用它判断（Geyser `auth-type: online`、没装 Floodgate 的情况） |
| LuckPerms / PlaceholderAPI | 权限与占位符生态，按需安装 |
