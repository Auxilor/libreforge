---
title: "Plugin Config"
sidebar_position: 15
---

libreforge's settings live in `/plugins/libreforge/config.yml`. They apply to every plugin that uses libreforge. Edit the file, then run `/libreforge reload` to apply your changes.

## Messages

`cooldown`, `cannot-afford`, `cannot-afford-type` and `cannot-afford-price` control the message and sound a player gets when an effect is on cooldown, or when they cannot afford its `cost`, `point_cost` or `price`. The messages themselves are in libreforge's language file.

```yaml
cooldown:
  message-enabled: true # Whether to send the message.
  in-actionbar: true # Send it in the action bar instead of chat.
  sound: # The sound to play. See Sound Configs on the eco wiki.
    enabled: true
    sound: "BLOCK_NOTE_BLOCK_PLING"
    pitch: 0.5
```

`point-names` maps point IDs to the names shown to players, for example `souls: "Souls"`.

## General

| Key | Default | What it does |
| --- | --- | --- |
| `show-libreforge-info` | `true` | Explain what libreforge is in the console on startup. |
| `dates.timezone` | `""` | The timezone used to work out the date for [holidays and seasons](holidays-and-seasons), e.g. `Europe/London`. Blank uses the server's system timezone. |
| `raytrace-distance` | `80` | How far `alt_click` checks for a location. |
| `display.enabled` | `false` | Apply `display.item-flags` to items. Only applies to items without meta if eco's `display-without-meta` is also `true`. |
| `display.item-flags` | `[hide_attributes]` | The item flags added to every item when `display.enabled` is `true`. |
| `conditions.default-state-off-main-thread` | `true` | Assume conditions are met when item lore is built off the main thread. Set to `false` if `not-met-lines` do not show when they should. |

## Effects

| Key | Default | What it does |
| --- | --- | --- |
| `effects.telekinesis.on-players` | `true` | Whether telekinesis works on players. |
| `effects.telekinesis.always-process-blocks` | `true` | Process every block drop whether or not telekinesis is active. Faster under load, but stops telekinesis-like systems in other plugins. Disable it if other plugins do not work properly. |
| `effects.use-setblock-break` | `false` | Make `mine_radius`, `drill` and similar effects set blocks to air instead of breaking them. Much faster, but `mine_block` and `block_item_drop` do not fire and other plugins cannot see the break. Only enable it if you know what you are doing. |
| `effects.multiply_drops.prevent-duplication` | `true` | Stop blocks that can be duplicated, such as torches and lanterns, from being multiplied. |
| `effects.multiply_drops.whitelist` | `[]` | Items that are multiplied even if `prevent-duplication` would block them. |

## Refresh

How often libreforge checks which effects a player or entity should have. Higher values save performance but make effects feel less responsive.

| Key | Default | What it does |
| --- | --- | --- |
| `refresh.cooldown` | `0` | The least time, in milliseconds, between refreshes of one player or entity. A refresh asked for within it is delayed, not dropped. `0` disables it. |
| `refresh.repair-interval` | `20` | How often, in ticks, permanent effects are checked and applied again if something outside libreforge removed them. |
| `refresh.reload-interval` | `600` | How often, in ticks, permanent effects that cannot tell they are missing are reloaded anyway. |
| `refresh.max-new-states-per-tick` | `50` | How many newly loaded entities are checked per tick. Players are never delayed. |
| `refresh.pickup.enabled` | `true` | Refresh when a player picks up an item. |
| `refresh.pickup.require-meta` | `true` | Only refresh on pickup if the item has meta. |
| `refresh.held.require-meta` | `true` | Only refresh on a hotbar swap if the item has meta. |
| `refresh.entities.enabled` | `true` | Poll entities for updates. Disable it if no effects run from entities. |
| `refresh.entities.interval` | `60` | How often, in ticks, entities are polled. |
| `refresh.players.skip-afk-players` | `true` | Skip AFK players for effect updates. |
| `refresh.inventory-click.timeout` | `500` | The least time, in milliseconds, between refreshes caused by inventory clicks. |

## Triggers

| Key | Default | What it does |
| --- | --- | --- |
| `triggers.gain-currency.vault-poll-interval` | `100` | How often, in ticks, Vault balances are polled so `gain_currency` reacts to money from other plugins. `-1` disables it. |
| `triggers.hotkeys.<trigger>.enabled` | `false` | Turn on a `hotkey_<key>` or `shift_hotkey_<key>` trigger. Every hotkey trigger is off by default, and a config using a disabled one shows an error. |

:::warning Hotkeys replace the key's normal action
While a hotkey trigger is enabled, the key's normal action is cancelled for every player in that state. For example, enabling `hotkey_1` stops players who are not sneaking from selecting hotbar slot 1, and enabling `hotkey_drop` stops them dropping items with Q.
:::

## Integrations and opt-in

| Key | Default | What it does |
| --- | --- | --- |
| `integrations.rosestacker.trigger-per-killed-entity` | `true` | Fire `kill` and `entity_death` once for every entity in a RoseStacker stack killed at once. Set to `false` to fire once for the whole stack, and scale effects with `%victim_stack_size%`. |
| `opt-in.take_damage_blocks_entity_damage` | `false` | Opt in early to `take_damage` blocking `take_entity_damage`. |

:::tip Troubleshooting
- **A hotkey trigger never fires?** Enable it under `triggers.hotkeys`.
- **Holidays start at the wrong time?** Set `dates.timezone`.
- **Telekinesis breaks another plugin's drops?** Set `effects.telekinesis.always-process-blocks: false`.
:::

<hr/>

## Where to go next

- **Commands:** [Commands and Permissions](commands-and-permissions).
- **Effects:** [Configuring an Effect](configuring-an-effect).
- **Defaults:** the shipped config lives [here](https://github.com/Auxilor/libreforge/blob/master/core/common/src/main/resources/config.yml).
