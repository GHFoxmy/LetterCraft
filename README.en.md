# LetterCraft

> Split any item into the letters of its English name, then spell them back into the item.
> [简体中文](README.md) | English

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-informational)
![Forge](https://img.shields.io/badge/Forge-47.1.3-informational)
![Version](https://img.shields.io/badge/version-1.0.0-blue)
[![build](https://github.com/GHFoxmy/LetterCraft/actions/workflows/build.yml/badge.svg)](https://github.com/GHFoxmy/LetterCraft/actions/workflows/build.yml)

LetterCraft is a Minecraft mod. The **Letter Decomposer** splits an item into individual letter items
based on its official English name; the **Letter Composer** lets you arrange those letters back into the
original item. The order matters: `ELPPA` can never produce an apple.

The word table is generated from vanilla data. The current release ships **1350 recipes** covering
1254 items of the vanilla registry (1255 total; only `air` is excluded). Potions and enchanted books
are split per variant, so e.g. "Potion of Invisibility" and "Sharpness Enchanted Book" each own a recipe.

Download the latest build from [Releases](https://github.com/GHFoxmy/LetterCraft/releases).

## Table of contents

- [Features](#features)
- [Requirements](#requirements)
- [Installation](#installation)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [Word table and data](#word-table-and-data)
- [Building from source](#building-from-source)
- [Project layout](#project-layout)
- [Self-check command](#self-check-command)
- [Documentation](#documentation)
- [License](#license)

## Features

- **Letter Decomposer** — insert an item and press *Decompose*. The whole stack is converted into the
  letters of its English name in a single operation.
- **Letter Composer** — place letters in spelling order and press *Combine*. Each press consumes one
  letter per slot; hold `Shift` while pressing to craft up to the limit at once (bounded by the stacks
  in the letter slots and the room left in the result slot).
- **Letter Pouch** — stores up to 26 letter types with effectively unlimited capacity. It works like a
  vanilla bundle: use it in hand to take one letter out, pick it up in the inventory and right-click an
  empty slot to take one out or a letter slot to put letters in, and scroll while carrying it to switch
  which letter comes out next. The tooltip lists all 26 counts at once.
- **Recipe book** — a side panel on the composer, organised with vanilla-like categories
  (Food, Potions, Combat, Redstone, Tools, Materials, Blocks). Entries are highlighted when you own the
  required letters, and clicking one lays the letters out automatically; clicking the same entry again
  adds one more batch to every slot so a single *Combine* can produce several items. The search field
  accepts English words, English item names and localised names (so Chinese names work on a Chinese
  client), supports caret movement, selection and copy/paste, and the toggle to its right filters the
  list down to the recipes your current letters can actually make. *Combine* and *Clear* stay usable
  with one click while the book is open.
- **Interface and inventory** — panels, slots, paper strips and arrows are drawn at runtime from a single
  set of layout constants, and every slot (inventory and hotbar included) is drawn at its `Slot`
  coordinate, so items sit exactly in their slots with no texture seams. Hovering any slot shows the item
  tooltip.
- **Jade support** — with Jade installed, block info shows the word of the block's item form in
  UpperCamelCase (e.g. `GrassBlock`) plus its letter count; blocks without an item form show nothing,
  and the mod runs fine without Jade.
- **Axe mining** — both workstations are in the `minecraft:mineable/axe` tag, so axes dig faster while
  bare hands still break them and drop the contents.
- **Creative-only items need creative mode** — bedrock, barriers, command blocks, spawn eggs and bundles
  still decompose, but crafting them in survival or adventure is refused with a reason and the recipe book
  stops listing them. `creativeCraftable` turns the whole restriction off. Spawners and infested blocks are
  *not* creative-only: silk touch can pick them up.
- **Potions and enchanted books are craftable per variant** — every potion (including splash, lingering and
  tipped arrows) and every enchantment has its own recipe, so the letters say *which* potion or
  enchantment you get. The strength is random on purpose: potions pick among the vanilla normal / long /
  strong versions, enchanted books pick a level between 1 and the maximum. Enchanted books are named after
  their enchantment in the current language (e.g. "Aqua Affinity Enchanted Book"), and long / strong
  potions decompose back into the same recipe. Written books, filled maps, firework rockets and firework
  stars stay decompose-only, because their content is text, map data and colour combinations that no
  official name can reproduce. They are still listed in the recipe book with a dimmed icon and a red
  "variant item: decompose only" line, so the recipes are never silently missing.

## Requirements

| Component | Version |
| --- | --- |
| Minecraft | 1.20.1 |
| Forge / NeoForge | 47.1.x (NeoForge 47.x compatible) |
| Java | 17 |

## Installation

1. Install Minecraft 1.20.1 with Forge 47.1.x.
2. Place `lettercraft-1.0.0.jar` into the `mods/` directory.
3. Launch the game. All items appear under the *LetterCraft* creative tab.

## Getting started

### Recipes

| Item | Recipe | Ingredients |
| --- | --- | --- |
| Letter Decomposer | Planks above/below and beside the centre slot, book in the centre | 4 planks + 1 book |
| Letter Composer | Planks in the corners and edge centres, paper on the inner edges, crafting table in the centre | 4 planks + 4 paper + 1 crafting table |
| Letter Pouch | Leather ring of 8, string in the centre | 8 leather + 1 string |

Planks use the `#minecraft:planks` tag, so any wood type works.

### Gameplay loop

1. Craft a Letter Decomposer, insert an item and press *Decompose*.
   One apple yields 1 × A, 2 × P, 1 × L and 1 × E.
2. Craft a Letter Composer, place the letters in the order `A P P L E` and press *Combine* to obtain an apple.
3. For large amounts of letters, use the Letter Pouch; the composer and recipe book read pouch contents automatically.

### Interface notes

- The composer grid resizes with the longest word in the table: currently **34 slots** (12 + 12 + 10,
  last row centred) on a 252 × 224 panel.
- At most 12 slots per row, so the panel width is fixed and long words wrap onto the next row.
- The recipe book sits to the right of the composer; when open, the whole screen shifts left to stay centred.
- The craftable-only toggle only narrows the list; it never changes a recipe. Turning it off restores
  every entry in the current category.
- Hovering any covered item shows its official English name, letter count and category.

## Configuration

The config file is `config/lettercraft-common.toml`:

| Option | Type | Default | Description |
| --- | --- | --- | --- |
| `creativeCraftable` | boolean | `true` | Whether creative/command-only items (bedrock, spawn eggs, command blocks, bundles, …) can be crafted. By default only creative mode may craft them and survival/adventure is refused; when `false`, no mode can craft them while the table and recipe book still list the entries. |

## Word table and data

The table lives at `src/main/resources/assets/lettercraft/words.json` and is generated from the vanilla
`en_us.json` plus the item registry — it is not a hand-written list.

| Metric | Value |
| --- | ---: |
| Vanilla registry items | 1255 |
| Covered items | 1254 |
| Recipes | 1350 |
| Potion and enchanted-book variants | 121 |
| Creative-only entries | 95 |
| Longest word | 34 letters |

- Items that share one display name (15 music discs, 5 banner patterns) are merged into a single record via `aliases`.
- Potions and enchanted books carry `variant_type` and `variants`: one record per potion or enchantment, matched against an item stack's data components rather than its item type.
- Words are limited to 2–34 letters and keep only A–Z.

## Building from source

JDK 17 is required:

```bash
./gradlew build
```

The artifact is written to `build/libs/lettercraft-1.0.0.jar` and is already reobfuscated to SRG names.

On Windows no extra step is needed. On Linux or macOS, if `./gradlew` reports `Permission denied`, run `bash ./gradlew build` or `chmod +x gradlew` first.

```bash
./gradlew runServer   # start a development server
./gradlew runClient   # start a development client
```

## Project layout

```text
lettercraft/
├── build.gradle / settings.gradle / gradle.properties
├── gradlew / gradlew.bat / gradle/wrapper/
├── docs/                                  design and acceptance documents
└── src/main/
    ├── java/io/github/ghfoxmy/lettercraft/
    │   ├── LettercraftMod.java            mod entry point
    │   ├── common/                        layout constants and config
    │   ├── registry/                      blocks, items, block entities, menus, creative tab
    │   ├── block/  block/entity/          workstation blocks and container block entities
    │   ├── menu/                          container menus for both workstations
    │   ├── client/  client/screen/        client screens and the recipe book panel
    │   ├── item/                          letter pouch item
    │   └── util/                          word table, letter arithmetic, services, storage
    └── resources/
        ├── META-INF/mods.toml
        ├── assets/lettercraft/            word table, language files, models, textures
        └── data/lettercraft/              recipes, loot tables, advancements
```

## Self-check command

Players with permission level 2 can run:

```text
/lettercraft check
```

The command walks the whole word table and verifies the chain *word → ordered letters → same item*, plus
ordering checks, whole-stack decomposition, stacked crafting, alias handling, creative flags, grid
capacity, pouch behaviour and (since 0.5.0) the crafting rules — variant-sensitive items must be refused
and creative-only items must be blocked outside creative mode. It ends with a summary.

## Documentation

| Document | Content |
| --- | --- |
| [docs/01-功能介绍.md](docs/01-功能介绍.md) | Gameplay and interface details (Chinese) |
| [docs/02-文件清单.md](docs/02-文件清单.md) | Code structure, data format and build (Chinese) |
| [docs/03-覆盖率盘点.md](docs/03-覆盖率盘点.md) | Word table coverage statistics (generated, Chinese) |
| [docs/04-验收报告-0.2.0.md](docs/04-验收报告-0.2.0.md) | Build and self-check record for 0.2.0 (Chinese) |
| [CHANGELOG.md](CHANGELOG.md) | Release history |

## License

Released under the [MIT License](LICENSE). Please read the [contributing guide](CONTRIBUTING.md)
before submitting code.

## Disclaimer

The code in this project is generated by AI; I only provide the ideas, play-testing and feedback.
The mod is provided as-is - please evaluate the risks yourself before use. Issues are welcome, but the
author is not liable for any damage caused by using this mod.
