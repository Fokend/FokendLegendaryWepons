# Development Build changelog

## 1.5.0 (2026-12-30)

- Новое оформление легендарок: короткие названия, свой цвет у каждой, описание разбито на способности (кнопка, название, перезарядка).
- Перезарядки и другие числа в описаниях берутся из config.yml и обновляются после `/legendary reload`.
- Уже выданные легендарки обновляются сами: при входе игрока, открытии хранилища или подборе с земли. Чары, урон и записи Летописи сохраняются.
- Рамки описаний под каждую легендарку: `style.tooltip_frames` в config.yml. По умолчанию выключено, нужен ресурспак с рамками.
- Ядра не изменились: рецепты сверяют их целиком.

## 1.4.0 — 2026-12-30

- **Legend Chronicle** (`/legends`). Every legendary (Ra, Boomerang, Twins, Warden Helmet, Devourer Helmet, Magnet, Clock, Ice Spear, Chaos Mask, Soul Bow, Death Note, Scales of Fate) gets a permanent instance id. The chronicle keeps the current owner, since when, and every change of hands with its reason: crafted, given by an admin, kill, looted from a fallen player, handed over, taken from storage, Death Note refusal, found by Legend Call. Stored in SQLite (`plugins/FokendLegendaryWepons/chronicle.db`), survives restarts.
  - GUI: overview of all legendaries, click for a paged history. Admins also see places, ids and flags.
  - The Death Note's owner is never shown to players (it would break `/check`).
  - Chests and ender chests do not change the owner. Graves (AxGraves) are supported: the death is recorded before the grave plugin takes the items, and whoever takes the item out later is recorded as the killer or a looter, even after a restart.
  - Copies are never deleted. An item that is a stale, retired, unknown or duplicate copy is taken out of play and kept in quarantine with all its data: `/legends review`, `/legends approve <id> [player]`, `/legends discard <id>`. Only verified duplicates are taken out; a move that cannot be verified (the other holder is offline) is only reported to admins.
  - A transfer between two accounts with the same IP is flagged for admins (not blocked).
  - Legendaries can no longer be put into shulker boxes or bundles. Ones already inside are still tracked.
  - Mobs can no longer pick up legendaries.
- **Legend Call.** If an owner has not been on for 72 hours (or played under 15 minutes in that time), their legendary calls for a new owner: an announcement with a point within ±200 blocks (fixed per call, so repeats do not narrow it down), repeated every 6 hours, at most 4 times. An item in an offline player's inventory or ender chest is released into the world where it was last seen; their copy becomes stale. The owner coming back before an item in the world is found cancels the call. Settings: `chronicle.call` in `config.yml`.
- `/legendary give` of a legendary that already has a live instance asks for `/legendary confirm`; the old instance is retired. Legendaries are given one at a time.
- Crafting a legendary is refused while a live instance of it exists (also after `/legendary resetcrafts`).
- Admin: `/legends info <type>`, `/legends call <type>`, `/legends retire <type> confirm`.
- Added Devourer Helmet (`devourer_helmet`, CMD `30005`, `CARVED_PUMPKIN` with netherite helmet armor attributes):
  - Hunger passive: mob kills restore 1 heart while hunger exhaustion drains 2x faster.
  - Devour passive: taking real non-lethal damage consumes one eligible item from the main inventory (food -> Saturation II 15s, diamond+ weapon -> Strength III 5s, diamond+ armor -> Resistance III 5s) on a configurable cooldown (default 5s). Never consumes legendaries, equipped armor, or offhand items.
  - Added `/legendary devourer_helmet`, kill switch support (`devourer_helmet`), `config.yml` tuning keys, dispenser protection for legendary carved-pumpkin helmets, and MockBukkit tests.
- Balance numbers moved to `plugins/FokendLegendaryWepons/config.yml`: ability cooldowns, core upgrade chances, Chaos Boomerang, Ice Spear and Twins Sword damage, Ra doll lifetime, max souls, revive health, Default Mask run timings, Scales of Fate judgement and lightning, Death Note radius.
  Edit the file and run `/legendary reload` (also works from the console); a restart is not needed. A value that is not a number is logged and replaced by the default.
  Item lore still shows the original numbers.
- Old legendary items are moved to the current id key when a player joins or opens a container.
- The plugin no longer disables the old LegendaryWeapons plugin; it logs a warning asking to remove it.
- Errors in ability code are logged once instead of being silently ignored.

## 1.3.4 — 2026-11-19

- Kill switch for legendary abilities: `/legendary disable <name>`, `/legendary enable <name>`, `/legendary disabled`.
  Switching an ability off stops only its active effect; the item stays with the player and all item protections keep working.
  The state is saved in `plugins/FokendLegendaryWepons/disabled-abilities.yml` and survives restarts.
  Names: ra_blade, chaos_boomerang, warden_helmet, twins_sword, magnet, time_clock, ice_spear, default_mask, mask_tompson, soul_bow, death_note, fate_scales, fate_lightning.

## 1.3.3 — 2026-11-19

- Ra Blade («Гелиос»): enchanted golden apples, and nether stars instead of netherite swords in the bottom corners, as posted in #крафты.
- Chaos Boomerang: heavy cores on both sides of the trident instead of netherite ingots, and a shield instead of a book in the bottom middle.
- Magnet: redstone blocks and lapis blocks instead of red and blue concrete.
- Removed the separate Happy Mask recipe: the Happy Mask is only the worn form of the Chaos Mask.

## 1.3.2 — 2026-11-19

- Singularity Chain Core (green) takes enchanted golden apples, not plain golden apples.

## 1.3.1 — 2026-11-19

- Recipes now match the announcements in Discord (#новости, 24.09):
  - Impulse Core (orange): copper block, ancient debris, copper block / netherite ingot, piglin head, netherite ingot / totem, eye of ender, totem.
  - Core of the Eternal Cycle (purple): netherite scrap and ingots around an Impulse Core.
  - Singularity Chain Core (green): blue ice in the corners, golden apples on the sides, netherite ingot in the centre.
  - Frost Spear: blue ice instead of packed ice and a netherite spear in the centre (was trident or netherite sword).
- Cores may now be used in any plugin recipe, including other cores, but still not in vanilla recipes.

## 1.3.0 — 2026-11-17

- Restored the full plugin: Chaos Boomerang, Warden Helmet, Magnet, Time Clock, Soul Bow, Default Mask, Thompson and Freeze are back (they were removed in 610ee83). The source now matches the jar running on the server (FokendLegendaryWepons-all-weapons-fixed.jar).
- Kept all later fixes: /check lock, souls.yml loading, Death Note async chat and relog handling, Fate Lightning inventory containment, and the MockBukkit tests.
- Warden Helmet: right-click with an item that already has a vanilla use (food, shield, bow, pearls, buckets, armor, tools...) no longer fires the Sonic Boom unless sneaking; Scales of Fate and Death Note are treated as items with their own right-click ability.
- Version is now 1.3.0 (was 1.0-SNAPSHOT for every build), and startup logs the loaded item set so it is easy to check which build a server runs.
- Model and texture files are ignored by git: the resource pack is shared with projects privately.

## 2026-10-19

- Added enchantment cores to the anvil: 10%, 15%, and 17% success rates. A successful attempt raises a random existing enchantment by exactly one level, including beyond vanilla maximum levels.
- Failed core attempts remove 80% of the item's remaining durability. The item is destroyed if the remaining durability is too low to survive that damage. The core and target item are consumed on failure.
- The success roll happens only when the player takes the anvil result, so inspecting the preview cannot be used to reroll the chance.
- Twins Sword summons one clone for 30 seconds; it follows the owner and adds 4 damage to owner hits.

## 2026-10-20

- Fixed Warden helmet Sonic Boom activation on right-click in air and Shift+right-click on an interactable block. Its beam stops at walls and does not require aiming at a mob.
- Warden blindness is refreshed only when its remaining duration is low, avoiding repeated effect resets while the helmet is worn.
- Fixed cleanup so an older Twins summon cannot remove a newer summon from the owner's active list.
- Magnet right-click pulls nearby entities toward the point in front of the player.
- Time Clock restores the selected position and health frame.

## 2026-10-23

- Removed startup copying of a missing default config file; the plugin does not use a bundled config.
- Allowed the Time Clock's internal player teleport to the selected frame while the target is frozen, so position and health rewind together.
- Remove a player's cooldown entries when they leave the server.

## 2026-10-23 (Particle fix)

- Fixed the Twins Sword particle task: DRAGON_BREATH now receives its required Float particle data, preventing a Paper exception from being logged every tick while the clone is active.

## 2026-10-23 (Homing chance)

- Increased the Chaos Boomerang homing-target selection chance from 30% to 63%.

## 2026-10-24 (Warden and Mask display fixes)

- Improved Warden Helmet Sonic Boom activation for empty main hand, including an off-hand event fallback, while preserving Shift+right-click behavior on interactable blocks.
- Corrected Thompson display orientation by removing the unintended 90-degree rotation.

## 2026-10-24 (Legendary item protection)

- Blocked legendary items from producing outputs in grindstones and smithing tables, using their existing PDC IDs.
- Blocked ordinary anvil operations on legendary items while preserving supported enchantment-core upgrades.
- Added per-target block line-of-sight checks to the Warden Helmet Sonic Boom so its area scan cannot damage targets behind walls.
- Stopped refreshing the Warden Helmet owner's blindness every two seconds; the effect now refreshes infrequently and is removed when the helmet is unequipped or the player disconnects.
- Allowed Sonic Boom clicks from either hand, with same-tick duplicate suppression, so empty-hand air clicks are not rejected by hand filtering.
# 2026-10-24
- Added Shift+F as a fallback to activate Warden Helmet Sonic Boom with both hands empty. The normal right-click path and existing cooldown remain unchanged.

## 2026-11-09 (Paper 1.21.11 review)

- Death Note chat cipher no longer reads potion effects or attributes from the async chat thread; it uses main-thread snapshots (invisible players, god-eye holders) refreshed on potion changes and every 10 ticks.
- Delayed Death Note entries ("Name ticks") look the victim up again by UUID, so they still fire after the victim relogs.
- `/dnunlock` uses online/cached players only instead of `getOfflinePlayer(String)`, which can block the main thread with a profile lookup.
- Fate Lightning can no longer be moved into containers with number keys, the off-hand key or dragging (it could escape expiry there).
- Restored loading of `souls.yml` on enable: it was dropped with the removed weapons, so `crafted_uniques` (one craft per server) was never loaded and every save (craft, shutdown) threw `File cannot be null`.
- Added MockBukkit unit tests (`gradle test`) and real-server integration tests (`integration-test/`).
