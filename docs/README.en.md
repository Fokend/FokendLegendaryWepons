[Русский](../README.md) | **English** | [Қазақша](README.kk.md) | [Español](README.es.md)

# FokendLegendaryWepons

![Paper 1.21.11](https://img.shields.io/badge/Paper-1.21.11-blue)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![All Rights Reserved](https://img.shields.io/badge/License-All%20Rights%20Reserved-red)

A legendary weapons and artifacts plugin for **Paper 1.21.11**, built for **Svekla SMP**. Includes **13 unique legendaries** (one craft per server), **3 anvil enchantment upgrade cores**, hot-reloadable balance via `config.yml`, an ability kill switch, and built-in anti-dupe and item-loss protections.

---

## Legendary Artifacts

| # | Item | Mechanics Overview |
|---|---|---|
| 1 | **Blade of Ra "Helios"** | Right-click spawns a solar dummy for 45s (60s CD). Hits on the dummy reflect damage to all enemies within 10 blocks. |
| 2 | **Chaos Boomerang** | Right-click throws a ricocheting boomerang (3–10 bounces, 8s CD). Damage ramps up with each bounce before returning to the owner. |
| 3 | **Warden Helmet** | While worn: blindness on wearer, glowing on nearby living entities (15 blocks), Warden neutrality, and +3 hearts. Empty-hand right-click / `Shift+F` fires a 32-block Sonic Boom (10s CD). |
| 4 | **Twins Sword** | Right-click summons a spectral clone for 30s (30s CD) that mirrors owner strikes (+4 damage). Passive: 25% chance to trigger an extra hit. |
| 5 | **Magnet** | Right-click pulls enemies toward your aim point; `Shift+Right-Click` pushes enemies away and reflects projectiles (5s CD). |
| 6 | **Clock of Eternity "Chronosphere"** | First hit records a target's 10s timeline, then freezes them; scroll through recorded frames and right-click to rewind their position and health (180s CD). |
| 7 | **Frost Spear "Glacius"** | Right-click sends an ice-spike wave (15-block radius, 75s CD). Melee hits freeze targets (6s CD). |
| 8 | **Chaos Mask** | Transforms into the Happy Mask when worn, granting passive bonuses, sneak-charge sprint, and mid-air hover. `Shift+Right-Click` slams the ground with the Skull Crusher hammer (300s CD). |
| 9 | **Dual Thompsons** | Right-click fires explosive rounds (5 AoE damage in a 2-block radius, 0.25s CD, 10 durability per shot). |
| 10 | **Soul Bow** | Killing a player claims their soul (up to 5 souls) to empower shots; `Shift+Left-Click` consumes a soul (+4 hearts). Soulless players can be revived via `/revive <player>` for 5 hearts. |
| 11 | **Death Note** | Write a target's name (and optional tick delay) in the book to eliminate them within a 30-block radius. |
| 12 | **Scales of Fate** | `Shift+Right-Click` arms Supreme Judgement (2× next strike); right-click rolls a 50/50 outcome between mercy and a temporary Fate Lightning. |
| 13 | **Devourer Helmet** | `CARVED_PUMPKIN` with netherite helmet armor stats (`CMD 30005`). **Hunger:** mob kills heal 1 heart, while hunger exhaustion drains 2× faster. **Devour:** taking non-lethal damage eats 1 eligible item from the main inventory (5s CD): food → Saturation II (15s), diamond+ weapon → Strength III (5s), diamond+ armor → Resistance III (5s). |

---

## Enchantment Cores (Anvil Upgrades)

Cores serve as crafting ingredients for legendaries and let players upgrade existing enchantments beyond vanilla limits in an anvil (gear + core):

| Core | Success Chance | On Failure |
|---|---|---|
| **Impulse Core** (`cb_orange`) | 10% | Removes 80% of remaining durability (may destroy the item) |
| **Eternal Cycle Core** (`cb_purple`) | 15% | Removes 80% of remaining durability |
| **Singularity Chain Core** (`cb_green`) | 17% | Removes 80% of remaining durability |

The roll happens only when taking the output from the anvil, preventing preview reroll exploits.

---

## Protections & Reliability

- **One craft per server:** unique crafts are persisted in `souls.yml` across restarts; vanilla Crafter blocks are blocked.
- **Item safeguards:** legendary items cannot be placed as blocks, destroyed while dropped, dispensed (pumpkin helmets), grindstoned, smithed, or combined in normal anvil operations; items dropped on void death are rescued to nearby solid ground.
- **Anti-abuse & thread safety:** cooldowns persist across relogs, async chat ciphering never touches Bukkit entities off the main thread, and legacy PDC keys migrate automatically.

---

## Requirements & Installation

- **Platform:** Paper `1.21.11` (`api-version: 1.21`)
- **Java:** 21

1. Download the JAR from [Releases](https://github.com/Fokend/FokendLegendaryWepons/releases/latest) or build from source.
2. Drop the JAR into your server's `plugins/` folder and restart.
3. Adjust `plugins/FokendLegendaryWepons/config.yml` as needed and run `/legendary reload`.

---

## Commands & Permissions

| Command | Permission | Description |
|---|---|---|
| `/legendary <id>` / `/legendary give <player> <id> [amount]` | `legendary.admin` | Give a legendary item or core |
| `/legendary reload` | `legendary.admin` | Reload `config.yml` without restarting |
| `/legendary disable <name>` / `enable <name>` / `disabled` | `legendary.admin` | Toggle an ability kill switch (persists across restarts) |
| `/legendary fix` | `legendary.admin` | Reset stuck states (freeze, hover, speed boost) |
| `/legendary clearsouls` | `legendary.admin` | Reset Soul Bow states |
| `/legendary resetcrafts` | `legendary.admin` | Reset server-wide unique craft limits |
| `/revive <player>` | — | Revive a soulless player (costs 5 hearts) |

---

## Building & Testing

```bash
gradle build
```

The compiled JAR is generated in `build/libs/`. Unit tests run on **JUnit + MockBukkit** (`gradle test`), with additional real-server integration tests in `integration-test/`.

---

## License & Author

© 2026 **Fokend**. [All Rights Reserved](../LICENSE).  
Use, copying, modification and distribution require written permission from the author. Distribution under another name will lead to legal action.  
Author: **Fokend**.

## Legend Chronicle and Legend Call

- `/legends` shows who holds each legendary, since when and how they got it. Stored in `chronicle.db` (SQLite).
- Copies are never deleted; they go to admin review (`/legends review`, `approve`, `discard`).
- Legendaries cannot be put into shulker boxes or bundles, and mobs cannot pick them up.
- **Legend Call:** if an owner is away for 72 hours (or plays under 15 minutes in that time), the legendary calls for a new owner with a location accurate to 200 blocks. See `chronicle` in `config.yml`.
