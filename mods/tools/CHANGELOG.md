# Changelog

## 13.1.1

- Includes Assorted Wands 2.0.2. The building wand takes as many items as each block it places holds, so
  candles, pink petals, sea pickles and the like can no longer be multiplied with it, and a single slab costs
  one slab. It leaves blocks already in place alone. Blocks in the new
  `assortedwands:wands/building_incompatible_blocks` tag can't be built with

## 13.1.0

- Includes Assorted Buckets 2.1.0, Assorted Gear Sets 2.1.0, Assorted Hammers 2.1.0, Assorted Machetes 2.1.0,
  Assorted Multitools 2.1.0, Assorted Shears 2.1.0 and Assorted Throwing Spears 2.1.0. Each material can be
  turned off on its own in each of them, with `materials.<name>.enabled` in that part's config file. Its
  items leave the creative menu and their recipes stop. Anything already in a world stays
- Gear Sets no longer has a copper set, as the game has its own. Copper tools, spears and armor already in a
  world become the game's

## 13.0.3

- Includes Assorted Multitools 2.0.1. A multitool now lasts 4.5 times as long as a single tool of its
  material by default, up from 1.5. A config file made by an older version keeps its own value

## 13.0.2

- Includes Assorted Buckets 2.0.1, Assorted Pokeball 2.0.1, Assorted Shears 2.0.1, Assorted Suits 2.0.2 and
  Assorted Wands 2.0.1. A bucket milks with a config milking level above 2 without crashing, and on Fabric
  takes and gives as much fluid as other mods ask for. A full pokeball keeps its mob after a reload mid
  flight. Only Coral Cutter, not every tool, keeps coral alive. The building wand keeps each player's first
  corner through a restart. A chicken suit conversion in an anvil charges for a rename only when you type one

## 13.0.1

- Includes Assorted Suits 2.0.1, which adds a client setting to turn off the chicken cluck when jumping in
  the chicken suit

## 13.0.0

Updated to Minecraft 26.3, for NeoForge and Fabric.

- Requires Assorted Lib 5.0.0
- The manual's tool and armor pages show emerald gear when no mod adds steel, instead of saying the recipes are missing

## 12.0.0

- Split into fourteen mods that can also be installed on their own
- Assorted Tools still includes all of them
- Worlds from 11.x keep all your items, recipes and enchantments
- Each part can be turned off again in config/assortedtools-parts.toml
- Tool material settings moved to assortedlib-tool-tiers.toml, which the other Assorted mods share. Settings you changed in the old file will need setting again
- The switch mode key now comes from Assorted Lib and sits under Assorted Mods in Controls. If you rebound it, bind it again
- Requires Assorted Lib 4.3.0

## 11.1.3

- Added a scuba suit from a dead mod I worked on ages ago.
- Added a lava suit to go with it.

## 11.1.2

Brought over from GrimPack:

- Machetes, one for every material: wood through netherite and each of the extra materials. A
  machete is a lighter, quicker sword that cuts leaves, vines, wool, cactus and other undergrowth
  at its material's speed. What it cuts is `#assortedtools:mineable/machete`.
- The portable workbench, a crafting table you carry. It is listed beside the crafting table in
  JEI.
- The Neptune and Phoenix staffs. The Neptune staff places water, freezes the mobs around you or
  freezes the still water around you, and freezes what it hits. The Phoenix staff places lava or
  fire, thaws the mobs a Neptune staff froze, or melts the ice around you, and thaws what it hits.
  A frozen mob stands still and silent, turned to ice as it was in GrimPack, and stays that way
  until a Phoenix staff thaws it or it catches fire.
- The power staff, which pushes a block away from the face you click or pulls it toward you, and
  either leaves it floating or lets it fall. It moves what a piston could; packs can refuse more
  blocks through `#assortedtools:power_staff_immovable`.
- The staffs switch modes with the same key as the wands, Z by default.
- The Neptune staff is made from a diamond, an ice charge and a frost rod, and the Phoenix staff
  from a diamond, a fire charge and a blaze rod.
- Frost rods, the blaze rod's cold counterpart. Strays drop them as blazes drop theirs, and any
  other monster killed by a player in a snowy (`#c:is_snowy`) biome sometimes does. A rod grinds
  into two frost powder, and frost powder, gunpowder and a snowball make three ice charges.

## 11.1.1

- Fix ChickenSuit JEI implementation
- Support Instruction Manual
- The mining wand's dirt mode digs podzol, mycelium, moss and mud again.
- Requires Assorted Lib 4.1.0.

## 11.0.1

- Better buckets now respect their tier's `maxPickupTemp`, so a wooden bucket leaves lava alone
  whether it is clicked on, dispensed at, or filled from a tank.
- A wooden or stone bucket that breaks after placing a fluid leaves the plain material it was made
  of.

## 11.0.0

Updated to Minecraft 26.2, for NeoForge and Fabric.

- Requires Assorted Lib 4.0.0.
