---
title: "The Points System"
sidebar_position: 12
---

Points are a way to track a number against a player, similar to a currency but used purely for keeping count. For example, if you want a player to have used one item a certain number of times before they can use another, a point keeps track of that. This page explains the **point types**, their **placeholders**, the **commands** to manage them, and the **effects and conditions** that read and write them.

You can have as many points as you want; the plugins track them automatically. Points are shared between plugins, so a point made in EcoItems can be used in EcoPets, EcoJobs, and so on. A point can hold any numeric value, including negatives and decimals.

## Point types

| Point type | Placeholder | Description |
| --- | --- | --- |
| **Points** | `%libreforge_points_<point>%` | A general per-player point (e.g. times jumped, zombies killed). You can also use these within [Prices](https://hub.auxilor.io/wiki/eco/the-price-lookup-system) to build cost-based systems. |
| **Global points** | `%libreforge_global_points_<point>%` | A point tracked globally for all players (e.g. zombies killed by everyone). |
| **Item points** | `%libreforge_item_points_<point>%` | A point tied to a specific item, tracking data on that item. Useful for custom durability or per-item stats (e.g. zombies killed with this sword). |

Every plugin that uses libreforge also registers `%<plugin>_points_<point>%`, e.g. `%ecoitems_points_souls%`, with the same value as `%libreforge_points_<point>%`. Item point placeholders also have a `_numeral` form, e.g. `%libreforge_item_points_<point>_numeral%`, which shows the value as a Roman numeral.

## Commands

To change global points, pass `global` as the player name.

| Command | Description | Permission |
| --- | --- | --- |
| `/libreforge points set <player> <point_id> <value>` | Set the points value for the player or global | `libreforge.command.points.set` |
| `/libreforge points give <player> <point_id> <value>` | Give points to the player or global | `libreforge.command.points.give` |
| `/libreforge points take <player> <point_id> <value>` | Take points from the player or global | `libreforge.command.points.take` |
| `/libreforge points get <player> <point_id>` | Get the balance of points | `libreforge.command.points.get` |
| `/libreforge points reset <player> <point_id>` | Reset the point value back to 0 | `libreforge.command.points.reset` |

`libreforge.command.points.*` grants every points permission except `libreforge.command.points.reset`, which must be granted on its own.

## Effects and conditions

Points are integrated into the effects system: effects give, take and multiply points, conditions check them, and the `point_cost` argument charges them (see [Configuring an Effect](configuring-an-effect)). Search "points" in "All Effects" and "All Conditions" on the sidebar for the full list.

<hr/>

## Where to go next

- **Effects:** [Configuring an Effect](configuring-an-effect) to wire points into triggered or permanent effects.
- **Prices:** [Prices](https://hub.auxilor.io/wiki/eco/the-price-lookup-system) to use points as a currency.
- **Item levels:** [Item Levels](item-levels) for the related per-item data system.
