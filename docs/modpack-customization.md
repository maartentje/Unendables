# Modpack Author Guide

Unendables is designed to fit custom progression and balancing.

## Availability and balancing

Each item and machine can be enabled or disabled in the world's `serverconfig/unendables-server.toml`. Use `defaultconfigs/unendables-server.toml` for defaults in new worlds. In singleplayer, open Mods → Unendables → Config while a world is open. Leave and rejoin after changes; restart dedicated servers after editing configuration. Remote clients cannot change server settings.

Use the Enable / Disable section to control availability and the Items and Blocks sections to adjust supported gameplay settings, including module effects, energy generation and replication rates.

Disabled items remain registered and can still be obtained with commands. Existing stacks are preserved and display a disabled-status tooltip. Disabled entries are hidden from the Unendables creative tab and JEI when installed. Recipes are not automatically filtered.

## Progression and recipes

The five Unending Cores (I–V) are crafting ingredients for different utilities. Override recipes through datapacks or compatible recipe customization tools to fit your pack's progression. Core registry IDs are `unendables:unending_core_one` through `unendables:unending_core_five` (one, two, three, four, five).

## Replicator tags

Customize the following tags through datapacks:

| Tag | Purpose |
| --- | --- |
| `unendables:stabilized_replicator_items` | Items accepted by both item Replicators |
| `unendables:perfected_replicator_items` | Additional items accepted by the Perfected Replicator |
| `unendables:perfected_fluid_replicator_fluids` | Fluids accepted by the Perfected Fluid Replicator |

Item Replicators generate default item stacks, not copies of template-specific components. Their configured generation rate is limited by the single-stack buffer and available space.

The fluid allowlist contains water and lava by default. Modded fluids must be explicitly added to the tag. A fluid can be selected using a compatible filled container or fluid pipe.

For example, to add obsidian to the Stabilized Replicator, create `data/unendables/tags/item/stabilized_replicator_items.json` in your datapack:

```json
{
  "replace": false,
  "values": ["minecraft:obsidian"]
}
```

Fluid tags use `data/unendables/tags/fluid/`. Use the actual registry IDs supplied by your installed mods. Set `replace` to true only when you intend to replace the existing tag contents.

See the [default tags](../src/main/resources/data/unendables/tags) for the shipped lists.
