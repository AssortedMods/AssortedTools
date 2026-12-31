# Changelog

## 2.1.0

- Each material's multitool can be turned off on its own in `config/assortedmultitools-common.toml`, with
  `materials.<name>.enabled`. It leaves the creative menu and its recipes stop. Anything already in a world
  stays

## 2.0.1

- A multitool now lasts 4.5 times as long as a single tool of its material by default, up from 1.5. The five
  tools it is crafted from have 5 times between them
- A config file made by an older version keeps its own value. Set each
  `multitools.<material>.durabilityModifier` to 4.5, or delete the file, to get the new default

## 2.0.0

Updated to Minecraft 26.3, for NeoForge and Fabric.

- Requires Assorted Lib 5.0.0

## 1.0.0

- First release as its own mod. It used to only be part of Assorted Tools
- Worlds from Assorted Tools 11.x keep all of these items, recipes and enchantments
- Requires Assorted Lib 4.3.0
