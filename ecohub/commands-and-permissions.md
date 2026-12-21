---
title: "Commands and Permissions"
sidebar_position: 14
---

libreforge ships one base command, `/libreforge`, with subcommands for reloading, debugging, firing triggers, reading item data, and managing points and item levels. Every permission defaults to operators.

| Command | Description | Permission |
| --- | --- | --- |
| `/libreforge` | Base command, needed to run any subcommand. | `libreforge.command.libreforge` |
| `/libreforge reload` | Reload libreforge and its configs. | `libreforge.command.reload` |
| `/libreforge debug` | Log the version and every loaded effect, condition, trigger, filter and mutator to the console. | `libreforge.command.debug` |
| `/libreforge trigger <dispatcher> <trigger> [value]` | Fire a trigger. The dispatcher is a player name or UUID, `global` (or `server`), or `all` (or `everyone`). `[value]` sets the trigger value. | `libreforge.command.trigger` |
| `/libreforge getitemdata <player> <slot>` | Print the item data of the items in a player's slot, e.g. `mainhand`, ready to copy into a config. | `libreforge.command.getitemdata` |
| `/libreforge points <set/give/take/get/reset> ...` | Manage points. See [The Points System](points). | `libreforge.command.points.<subcommand>` |
| `/libreforge item_level give_xp <player> <level_id> <amount>` | Give XP towards an [item level](item-levels) to the item in the player's main hand. | `libreforge.command.item_level.give_xp` |
| `/libreforge item_level give_level <player> <level_id> <amount>` | Give levels of an item level to the item in the player's main hand. | `libreforge.command.item_level.give_level` |

`libreforge.command.*` grants every command permission, `libreforge.command.points.*` every points subcommand, and `libreforge.command.item_level.*` every item level subcommand. `libreforge.*` grants every libreforge permission.

:::tip Reload after every edit
Changes to libreforge's configs, such as `config.yml`, item levels and custom commands, only take effect once you run `/libreforge reload`.
:::

<hr/>

## Where to go next

- **Points:** [The Points System](points) for the points subcommands.
- **Item levels:** [Item Levels](item-levels) to make the levels `item_level` grants.
- **Plugin settings:** [Plugin Config](plugin-config).
