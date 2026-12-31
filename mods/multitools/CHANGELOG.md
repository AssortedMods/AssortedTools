# Changelog

## 21.1.1.0

- Each material's multitool can be turned off on its own in `config/assortedmultitools-common.toml`, with
  `materials.<name>.enabled`. It leaves the creative menu and its recipes stop. Anything already in a world
  stays

## 21.1.0.1

- A multitool now lasts 4.5 times as long as a single tool of its material by default, up from 1.5. The five
  tools it is crafted from have 5 times between them
- A config file made by an older version keeps its own value. Set each
  `multitools.<material>.durabilityModifier` to 4.5, or delete the file, to get the new default

## 21.1.0.0

First release for Minecraft 1.21.1, for NeoForge and Fabric. Releases for 1.21.1 are numbered 21.1.x.y, where 21.1 is the Minecraft version.

- Matches Assorted Multitools 2.0.0 for Minecraft 26.3
- Requires Assorted Lib 21.1.0.0
