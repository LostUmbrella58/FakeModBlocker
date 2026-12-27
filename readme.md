<div align="center">

<img width="640" src="assets/banner.png" alt="FakeModBlocker">

A lightweight, fully customizable mod detection plugin that finds mods like Xaero's World Map and Replay Mod, and mod loaders like Fabric and Forge, when a player joins.

[![Modrinth downloads](https://img.shields.io/modrinth/dt/fakemodblocker?style=flat&color=2196f3&labelColor=0d2a4a&logo=modrinth&logoColor=white&label=downloads)](https://modrinth.com/plugin/fakemodblocker)
[![Version](https://img.shields.io/modrinth/v/fakemodblocker?style=flat&color=2196f3&labelColor=0d2a4a&label=version)](https://modrinth.com/plugin/fakemodblocker/versions)
[![Java 21+](https://img.shields.io/badge/Java-21+-2196f3?style=flat&labelColor=0d2a4a)](#requirements)
[![Folia](https://img.shields.io/badge/Folia-supported-2196f3?style=flat&labelColor=0d2a4a)](#requirements)
[![MIT](https://img.shields.io/github/license/LostUmbrella58/FakeModBlocker?style=flat&color=2196f3&labelColor=0d2a4a)](LICENSE)

<a href="https://modrinth.com/plugin/fakemodblocker"><img height="54" src="assets/modrinth.png" alt="Download on Modrinth"></a>
<a href="https://lostumbrella58.github.io/FakeModBlocker/"><img height="54" src="assets/docs.png" alt="Documentation"></a>

</div>

> [!WARNING]
> This is a mod presence detector, not an anti-cheat. It only sees what the client exposes, and hacked clients like Vape or LiquidBounce often avoid that.

## How detection works

```mermaid
flowchart LR
    J([Player joins]) --> C[Client registers<br>plugin channels]
    J --> S[Virtual sign with<br>translation keys]
    J --> M[Client sends<br>its mod list]
    C --> L{On the<br>forbiddenList?}
    S --> T{Did the client<br>translate a key?}
    M --> K{On the mod-list<br>forbidden list?}
    L -- yes --> E{Escalation<br>enabled?}
    T -- yes --> E
    K -- yes --> E
    E -- no --> F[Fixed action]
    E -- yes --> W[Next rung:<br>warn, kick, ban]
```

There are three detectors, and they catch different mods:

| | Plugin channels | Sign translation (optional) | Mod list (optional, 26.4+) |
|---|---|---|---|
| Matches | Channels the client registers, like `xaeroworldmap` or `servux:tweaks` | Translation keys the client knows, like `key.freecam.toggle` | Mod ids the client reports, like `freecam` |
| Catches | Mod loaders and mods that talk to the server | Client-only mods that never open a channel | Only mods the client chooses to report |
| Runs on | 1.8 and newer | Paper 1.21.5 and newer, skipped elsewhere | Paper 26.4 and newer, other servers need PacketEvents with 26.4 support |
| Set up in | `forbiddenList` | `extra-detections.sign-translation.mods` | `extra-detections.mod-list` |
| Actions | Kick | `NOTICE`, `KICK`, `BAN` or `IGNORE` per mod | Kick |

The sign check opens a sign editor with translation keys and looks whether the client translates them. It needs a server API that can open sign editors. If yours does not have it, the plugin turns this check off by itself and everything else keeps working.

The mod list check reads the `minecraft:mod_list` packet that 26.4 and newer clients send while logging in. It is off by default and only a courtesy check: the vanilla client sends an empty list, the mod loader decides what goes in it, and any client can leave things out. More in the [mod list guide](https://lostumbrella58.github.io/FakeModBlocker/guide/mod-list).

Mods set to `NOTICE` or `IGNORE` never climb the escalation ladder.

Known channels include `fml:hs` for Forge, `fabric:registry/sync` for Fabric and `xaeroworldmap` for Xaero's World Map. You can add any channel you like. `forbiddenList` takes channel names, not mod names: turn on `logger`, join once with the mod and copy the channel from the console.

## Features

- Escalation ladder that counts violations per player and mod: kick on the first and ban on the second by default, or warn first (off by default)
- Discord messages through DiscordSRV (off by default)
- English and Chinese messages included (`messages_en.yml` and `messages_cn.yml`, created on the first start), add your own `messages_xx.yml` any time
- Changes apply with `/modblocker reload`, no restart needed
- Hex colors like `&#00ffcc` on 1.16 and newer
- Skips Bedrock players in the sign check
- No required dependencies

## Setup

1. Put the jar from [Modrinth](https://modrinth.com/plugin/fakemodblocker) into `plugins/`
2. Start the server once, it creates `config.yml` and the language files
3. Edit them, some mods are already in the list and you can change them to fit your rules
4. Run `/modblocker reload`

```yaml
forbiddenList:
  - "fabric"
  - "forge"
  - "xaeroworldmap"

extra-detections:
  sign-translation:
    enabled: true
    mods:
      Freecam:
        detect:
          key: "key.freecam.toggle"
        punishment:
          action: "KICK"
          reason: "&cPlease do not use Freecam on this server."
```

Every option is explained in the [configuration guide](https://lostumbrella58.github.io/FakeModBlocker/guide/configuration).

## Commands and permissions

| Command | What it does |
|---|---|
| `/modblocker reload` | Reload config and language files |
| `/modblocker check <player>` | Check an online player now |
| `/modblocker violations <player>` | Show the stored violations, also for offline players |
| `/modblocker clear <player> [mod]` | Reset all violations or those of one mod |
| `/modblocker discord test` | Send a test message to Discord |

| Permission (default: op) | Effect |
|---|---|
| `fakemodblocker.admin` | Use the commands |
| `fakemodblocker.notify` | Get staff notifications |
| `fakemodblocker.bypass` | Skip detection completely |
| `fakemodblocker.kickbypass` | Never kicked, channels still show up in the console |

<details>
<summary>Discord notifications</summary>

Detections can be posted to a Discord channel through [DiscordSRV](https://www.spigotmc.org/resources/discordsrv.18494/). It is off by default and nothing is bundled, no HTTP client and no JDA. The single class that talks to DiscordSRV is loaded by reflection, and only when the feature is enabled and DiscordSRV is installed.

```yaml
discord:
  enabled: true
  channel: ""     # "" = DiscordSRV main channel | game-channel name | raw channel ID
```

Then run `/modblocker reload` and `/modblocker discord test`.

You can turn each of the four events on or off: `channel-detection`, `sign-detection`, `escalation` and `evade`. One detection is always one message. When the escalation ladder takes a detection over, only the escalation message is posted.

DiscordSRV handles the queue, rate limits and retries, so a slow Discord never delays a player join. More in the [Discord guide](https://lostumbrella58.github.io/FakeModBlocker/guide/discord).

</details>

<details>
<summary>FAQ</summary>

**Can this detect hacked clients like Vape or LiquidBounce?**
No. Those clients often avoid using detectable plugin message channels. The plugin is best used to detect mod loaders like Fabric, Forge or Lunar, and mods with known translation keys on supported servers.

**Is this an anti-cheat?**
No, it detects mods, not cheating. Please don't rely on it as a complete solution.

**Does the sign detection work on every version?**
No, it needs the public sign editor API. If the server does not have it, FakeModBlocker skips that module and the rest keeps working. Not every single version has been tested.

More answers are in the [full FAQ](https://lostumbrella58.github.io/FakeModBlocker/guide/faq).

</details>

## Requirements

| | Supported |
|---|---|
| Java | 21 or newer, on every Minecraft version |
| Servers | Spigot, Paper, Purpur, Folia (with its own scheduler) and PandaSpigot |
| Minecraft | 1.8 to 1.21.11 and newer |
| Optional | PacketEvents (catches channels earlier, reads the mod list on servers other than Paper), DiscordSRV, Floodgate or Geyser-Spigot |

<div align="center"><sub>

[Modrinth](https://modrinth.com/plugin/fakemodblocker) | [Docs](https://lostumbrella58.github.io/FakeModBlocker/) | [中文文档](https://lostumbrella58.github.io/FakeModBlocker/zh/) | [MIT License](LICENSE)

</sub></div>
