# exEnderchest

A lightweight plugin that enlarges the vanilla Ender Chest itself instead of replacing it with a custom one. Players expand their chest from 3 up to 6 rows through a purchase GUI, without ever losing items.

## Requirements

- Java 21
- Paper 1.21 or newer
- Vault + an economy plugin
- Floodgate (optional, Bedrock players get a native form instead of the inventory GUI)

## Commands

| Command | Permission | Description |
|---|---|---|
| `/enderchestslots` | none | Opens the upgrade menu |
| `/enderchestslots set <player> <rows>` | `exenderchest.admin.changerow` | Sets a player's row count (1-6) |
| `/exenderchest reload` | `exenderchest.reload` | Reloads `config.yml` and `language.yml` |

Aliases: `/ecslots`, `/eec`.

Missing keys in `config.yml` / `language.yml` are added automatically on startup and on `/exenderchest reload` (a `.bak` backup is kept); your own values are never overwritten.

## Permissions

| Node | Default | Effect |
|---|---|---|
| `exenderchest.admin.changerow` | `op` | Set the row count of any online player |
| `exenderchest.reload` | `op` | Reload the configuration |
