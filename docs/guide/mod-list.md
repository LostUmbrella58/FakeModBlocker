# Mod List Detection (26.4+)

Minecraft Java **26.4** added a `minecraft:mod_list` packet. During login (the configuration phase) the client tells the server which mods it has. FakeModBlocker can read that list and act on it.

::: warning This is a courtesy check
Mojang added the packet **to help with debugging**, not for anti-cheat:

- The vanilla client always sends an **empty** list.
- Filling the list in is up to the mod loader (Fabric, NeoForge, …).
- A client can leave anything out, or skip the packet entirely.

It only catches clients that report themselves honestly. Use it next to channel and sign detection, not instead of them.
:::

## Requirements

Players need a **26.4+** client; older clients never send the packet and are not affected. On the server:

| Server | What you need |
|--------|---------------|
| **Paper 26.4+** | Nothing. Paper passes the payload to plugins, even during configuration. |
| Spigot / other cores | [PacketEvents](https://www.spigotmc.org/resources/packetevents-api.80279/) with 26.4 support, and `extra-detections.packet-events.enabled: true` |

## Configuration

```yaml
extra-detections:
  mod-list:
    enabled: false        # off by default
    forbidden:
      - "xaeroworldmap"
      - "freecam"
      - "fabric:sodium"   # exact id
```

Each reported mod is an identifier such as `fabric:xaeroworldmap`. Keywords match like this:

| Keyword | Matches |
|---------|---------|
| contains `:` (`fabric:sodium`) | that exact id only |
| no `:` (`freecam`) | the id itself, its namespace or its path: `freecam`, `freecam:main`, `fabric:freecam` |

A match is handled like a channel detection: it uses the same kick, escalation ladder and Discord path, and the kick message under `kick.mods.<keyword>`. The Discord and escalation messages give the source as `mod list`.

## Finding the right ids

Loaders have not settled on how they name entries yet. Turn on `logger`, join once with a modded 26.4 client, and console prints the full list:

```
Steve reported 3 mod(s) via minecraft:mod_list: fabric:xaeroworldmap {fabric:version=1.2.3}, ...
```

`/modblocker check <player>` shows the same list. It also tells you when the list was empty, or when none was received.

## Wire format

For reference, read from the 26.4 server's `ModListPayload` / `PropertyMap` codecs:

```
VarInt count (≤ 8192)
  Identifier mod id
  VarInt property count (≤ 32)
    Identifier key
    String value (≤ 128 chars)
```

A client can send the packet more than once. The server appends each one to the list, and so does FakeModBlocker.
