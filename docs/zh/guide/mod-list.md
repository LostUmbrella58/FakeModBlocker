# 模组列表检测（26.4+）

Minecraft Java **26.4** 新增了 `minecraft:mod_list` 包：客户端在登录（配置阶段）时，把自己装的模组告诉服务端。FakeModBlocker 可以读取这份列表并据此处理。

::: warning 这只是象征性检测
官方加这个包是**为了方便排查问题**，不是用来反作弊的：

- 原版客户端永远发**空**列表；
- 列表由模组加载器（Fabric、NeoForge 等）负责填；
- 客户端想瞒什么都可以不写，甚至整个包都不发。

它只能抓到"老实交代"的客户端。请和频道检测、告示牌检测搭配使用，别单靠它。
:::

## 前置条件

玩家需要使用 **26.4+** 客户端；旧版客户端不发这个包，也不受影响。服务端：

| 核心 | 需要什么 |
|------|----------|
| **Paper 26.4+** | 什么都不用装。Paper 会把这个包转交给插件，配置阶段也一样。 |
| Spigot / 其他核心 | 支持 26.4 的 [PacketEvents](https://www.spigotmc.org/resources/packetevents-api.80279/)，且 `extra-detections.packet-events.enabled: true` |

## 配置

```yaml
extra-detections:
  mod-list:
    enabled: false        # 默认关闭
    forbidden:
      - "xaeroworldmap"
      - "freecam"
      - "fabric:sodium"   # 精确 id
```

每个上报的模组是一个 identifier，比如 `fabric:xaeroworldmap`。关键词匹配规则：

| 关键词 | 命中 |
|--------|------|
| 带 `:`（`fabric:sodium`） | 只匹配完全相同的 id |
| 不带 `:`（`freecam`） | id 本身、命名空间或路径：`freecam`、`freecam:main`、`fabric:freecam` |

命中后的处理和频道检测一样：同一套踢出、阶梯处罚和 Discord 流程，踢出文案用 `kick.mods.<关键词>`。Discord 和阶梯处罚消息里的来源显示为 `mod list`。

## 怎么知道该填什么 id

各加载器对条目怎么命名还没定下来。打开 `logger`，用装了模组的 26.4 客户端进一次服，控制台会打印完整列表：

```
Steve reported 3 mod(s) via minecraft:mod_list: fabric:xaeroworldmap {fabric:version=1.2.3}, ...
```

`/modblocker check <玩家>` 也会显示这份列表；如果列表是空的或根本没收到，也会说明。

## 数据格式

供参考，取自 26.4 服务端的 `ModListPayload` / `PropertyMap` 编解码器：

```
VarInt 数量（≤ 8192）
  Identifier 模组 id
  VarInt 属性数量（≤ 32）
    Identifier 键
    String 值（≤ 128 字符）
```

客户端可以分多次发送，服务端会把每次的内容追加进去，FakeModBlocker 也一样。
