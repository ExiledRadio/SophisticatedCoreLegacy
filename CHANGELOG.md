# Changelog

## 1.3.2 (2026-12-25)

- Scrolling over an upgrade tab, such as the Experience Pump's levels, now changes the number. With JEI's item list open, the wheel turned JEI's pages instead.

## 1.3.1 (2026-12-25)

- **Experience Pump:** the level shown on screen could stay at its old value after "Store All Experience", or after the pump itself, when the levels had come from a command or another mod. The experience was in the tank, but the screen still showed it on the player.
- **Experience Pump:** the level it stops at can now be changed by clicking as well as scrolling. Left-click raises it, right-click lowers it, and holding Shift changes it by 10.

## 1.3.0 (2026-12-24)

- Finds pale oak and poplar wood from other mods, for Sophisticated Storage Legacy's new woods.

## 1.2.0 (2026-11-12)

- **Sophisticated Settings:** one settings screen for Sophisticated Backpacks Legacy and Sophisticated Storage Legacy, opened from each mod's Config button in Mods. Features with on/off switches, search, Restart and Client/Server badges, a list editor, and operators can change a server's settings from the screen. The .cfg files do not change. Backpacks and Storage register with it.
- When a mod's screen fails to open, the player's inventory is put back in step with the server instead of clicks snapping back.
- Detects mangrove, cherry and bamboo wood from other mods (any mod's `<wood>_planks` and its slab), for Storage's new woods.
- Crimson and warped wood are found the same way, so more mods' Nether woods count.
- Storage screens taller than the window now scroll their rows (mouse wheel or the bar on the right) instead of running off screen. Hit at GUI scale 4 on 1080p with gold, diamond and bigger backpacks and the large Storage tiers. The settings screen scrolls too.

## 1.1.0 (2026-10-21)

Adds what Sophisticated Storage Legacy and the new Backpacks features need; both require 1.1.0.

- **Compat materials:** detects copper, netherite and the crimson and warped woods that other mods add (by ore dictionary, plus the netherite and Nether wood mods that register none), and loads each mod's recipes for them only when they exist.
- **Stack upgrades** can divide as well as multiply (stack downgrades: a share of every item's normal stack, at least one) and go up to the omega tier.
- **Infinity upgrades** (from the original 1.20): every item in the storage becomes endless; it must be the storage's only upgrade, and the admin one can only be taken out by operators. Endless slots show "∞".
- **Display side** (from the original 1.20): storages that allow it (double chests) can show their display items on the front or on either end; a button in the item display settings picks the face.
- Per-slot settings (memory, no-sort, item display) can be copied from one storage to another with the slots moved, and removed from a slot onwards (for double chests).
- A storage can say it keeps no contents of its own (one half of a double chest, a Storage I/O block): a controller keeps it in the network but doesn't count or fill it.
- **Smoking and blasting** (from the original): the cooking upgrades can smoke or blast instead of smelt. They cook in half a furnace's time and get half a fuel's burn time, so a piece of fuel still does as many items. 1.12 has no smoking or blasting recipes, so a smoker cooks whatever smelts into food and a blast furnace whatever is an ore or smelts into an ingot or gem (VillagerBackport's rules), plus Future MC's own smoker and blast furnace lists.
- **Stonecutter upgrade** (from the original): a tab with the input, a scrolling grid of everything it can be cut into, and the result. The cuts come from VillagerBackport's and Future MC's stonecutters.
- Detects a smoker, blast furnace or stonecutter from any mod (by block name); the upgrades that need one stay out of creative, JEI and recipes until a mod adds it.
- Upgrade items can be hidden while what they need is missing.
- **Shift-click goes to the storage first** with an upgrade tab open (a crafting grid, a furnace): items go to the open tab only once the storage is full, as the current original does. "Shift Click Into Open Tab First" in the settings is now off by default; turning it on brings back the old order.

## 1.0.0 (2026-10-17)

First release. Sophisticated Core Legacy is the shared library behind **Sophisticated Backpacks Legacy** and **Sophisticated Storage Legacy**, an unofficial 1.12.2 port of P3pp3rF1y's Sophisticated Core (GPLv3, `1.18.x` branch at `42394d4`). It adds no items of its own; install it with either or both mods.

Requires Minecraft 1.12.2 and Forge 14.23.5.2847 or newer (Cleanroom works too). Optional: JEI or HEI.

What it provides:
- The storage GUI and container: inventory and upgrade slots, upgrade tabs, sort buttons, the settings screen (main, no-sort, memory and item display categories), and slots that hold more than 64 when a storage has stack upgrades.
- Every shared upgrade: pickup, filter, magnet, feeding, compacting, void, smelting and auto-smelting, crafting, jukebox, tank, battery, pump and XP pump, and stack upgrades, with basic and advanced versions where the original has them.
- JEI support: exclusion areas, drag from JEI into filter and memory slots, recipe transfer into the crafting upgrade.

Changes from the original:
- **Sort key:** "Sort Storage" (middle mouse by default, rebindable) sorts the storage when used over its slots.
- **Item display:** the items a storage shows follow them when it is sorted (the original keeps the slot, so sorting changed what was shown).
- **Compacting:** each mod's config can list items that compact even though no recipe crafts them back (NoTreePunching's rocks by default).
- **Per-storage upgrade limits** (used by Storage's config).
- **Contents tooltip:** a shared Shift tooltip showing a backpack's, shulker box's or packed storage's contents.
- **Inventory Tweaks** is turned off for these screens, because its sorting can't handle stacks over 64.
