# Nerfstick
Nerfs debug stick to make it more fair in survival. For example, Nerfstick can prevents debug usage on doors and beds since you can duplicate the item like that. It can also prevent usage on waterloggable blocks in the nether since you can add water in the nether like that. This should also respect claims and other protections. It's super configurable too with permissions! 

## Setup
Give players this permission:

```
nerfstick.preset.survival
```

With [LuckPerms](https://luckperms.net/), you can give it to everyone with one command:

```
/lp group default permission set nerfstick.preset.survival true
```

That's it. It works with any permissions plugin, and only lets players change things that are fair in survival. Non-op players without it can't use the debug stick at all.

You don't need to grant `minecraft.debugstick.always`, and it's best to leave it unset. Nerfstick works in survival without it, and it would let players use the unrestricted vanilla debug stick if Nerfstick ever isn't running.

## What the preset allows
| Blocks | What players can change |
|---|---|
| Stairs, trapdoors, fence gates | Direction, shape, top or bottom half, open or closed |
| Doors | Hinge side |
| Fences, walls, glass panes, bars, mushroom blocks | Which sides connect |
| Logs, wood, pillars, chains, froglights, and similar | Axis |
| Signs, banners, heads, glazed terracotta, wall torches, ladders, petals | Direction |
| Chests, barrels, shulker boxes, furnaces, lecterns, anvils, and other utility blocks | Direction |
| Dispensers, droppers, hoppers, observers, crafters | Direction |
| Buttons, levers, grindstones, bells, lanterns | Direction and how they're attached |
| Rails, repeaters, comparators, note blocks | Shape, delay, mode, note, and instrument |
| Redstone lamps, copper bulbs, furnaces, campfires | Lit or unlit |
| Leaves | Whether they decay |

It leaves out anything that can dupe items, create blocks or water, lose stored items, or give free redstone power.

## Customizing it
You can allow or deny any single property with this permission:

```
nerfstick.use.minecraft.<block>.<property>
```

These override the preset. For example, set `nerfstick.use.minecraft.ladder.facing` to **false** to stop players from rotating ladders. In LuckPerms, `nerfstick.use.minecraft.ladder.*` covers every property of a block.

If you added the long permission list from an older version of this page, remove those permissions when you switch to the preset. They allow more than the preset does.

## Permissions to avoid
Avoid granting a whole block with `<block>.*`, because it may include one of these:

| Property | Why |
|---|---|
| `half` on doors and tall plants, `part` on beds | Dupes the item |
| `type` on slabs | Turns one slab into two |
| `candles`, `pickles`, `eggs`, `layers`, `flower_amount`, `segment_amount` | Dupes the item |
| `age`, `berries`, `honey_level` | Free crops, berries, and honey |
| `waterlogged` | Creates water without a bucket, even in the Nether |
| `level` on cauldrons and composters, `charges` on respawn anchors, `eye` on end portal frames | Free water, bone meal, respawn charges, and portal eyes |
| `facing` and `extended` on pistons | Can delete or break nearby blocks |
| `has_book` on lecterns, `slot_*_occupied` on chiseled bookshelves | Can hide or lose stored books |
| `powered`, `power` | Free redstone signals |
