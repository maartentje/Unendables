# AGENTS.md — Unendables

## Project Overview

Unendables is a standalone Minecraft mod that introduces infinite resources, reusable items, charms, and other quality-of-life utilities.

The goal is to reduce repetitive gameplay tasks while allowing modpack authors to control progression and balancing.

### Technical Environment

- Minecraft 26.1.2
- NeoForge
- Java 25
- ModDevGradle
- Mod ID: `unendables`
- Mod name: Unendables
- Singleplayer and dedicated multiplayer server support

Always use the Minecraft and NeoForge APIs appropriate for the versions defined in the project. Do not assume that APIs from older Minecraft versions are still available.

## Development Principles

- Keep implementations simple, readable, and maintainable.
- Avoid unnecessary abstractions, frameworks, and overengineering.
- Prefer existing Minecraft and NeoForge functionality over custom implementations where appropriate.
- Follow existing project conventions and package structures.
- Use meaningful class, method, field, and registry names.
- Avoid magic numbers where named constants or configuration values are more appropriate.
- Do not introduce unrelated features or refactor unrelated code.
- Do not implement speculative future functionality unless explicitly requested.
- Ask for clarification when important gameplay or architectural decisions are ambiguous.
- All source code, comments, documentation, and in-game text should be written in English.
- Use "Unending" rather than "Infinite" in feature-related tooltips, such as Unending Energy, Unending Durability, Unending Water, Unending Fuel, and Unending Resources where appropriate.

## Gameplay Philosophy

- Infinite does not necessarily mean unlimited throughput.
- Utilities should reduce repetitive tasks without unnecessarily replacing other mods.
- Utilities should be useful in different stages of modpack progression.
- Modpack authors should control accessibility and balancing.
- Avoid mandatory custom progression systems.
- Prefer conventional crafting recipes and configuration mechanisms.

## Tier System

Unendables uses five fixed crafting tiers.

Each tier has its own registered Unending Core item:

| Tier | Display Name | Registry ID |
|---|---|---|
| 1 | Unending Core I | `unending_core_one` |
| 2 | Unending Core II | `unending_core_two` |
| 3 | Unending Core III | `unending_core_three` |
| 4 | Unending Core IV | `unending_core_four` |
| 5 | Unending Core V | `unending_core_five` |

Unending Cores are shared crafting ingredients, not permanent player unlocks.

- Utilities do not need to exist in all five tiers.
- Each utility recipe determines which Unending Core is required.
- Different utilities may require different tiers.
- Higher tiers do not automatically replace lower tiers.
- Modpack authors must be able to override crafting recipes using standard datapacks or tools such as KubeJS.
- Do not implement dynamic tier registries, research systems, or player-bound unlock systems.
- The Stabilized Replicator and Perfected Replicator share machine logic and use the item tags `unendables:stabilized_replicator_items` and `unendables:perfected_replicator_items`; the perfected tier accepts both tags. Keep their balancing and availability independently configurable.

## Configuration and Modpack Compatibility

- Gameplay balancing values should be configurable where appropriate.
- Prefer standard Minecraft recipes, tags, loot tables, and datapacks.
- Use NeoForge configuration mechanisms where appropriate.
- Use server-side configuration for authoritative gameplay settings.
- Configuration names and descriptions should be clear and human-readable.
- Validate configuration values and handle invalid values safely.
- Do not introduce custom configuration formats unless there is a clear requirement.
- Preserve compatibility with existing worlds and items whenever possible.
- Organize the configuration GUI into Enable / Disable, Items, and Blocks. Keep availability searchable; list only content with additional settings under Items or Blocks, with a dedicated page per item or block.
- Reuse shared server configuration files and preserve existing configuration keys where practical; do not create a file per item or block.

## Item and Block Availability

Every new item or block must have an individual enable/disable configuration option.

- Reuse the existing availability configuration infrastructure.
- Content is enabled by default.
- Include the setting in the existing searchable Enable / Disable configuration tab.
- Hide disabled content from the creative tab and JEI using the existing infrastructure.
- Keep additional gameplay and balancing settings in separate configuration categories.
- Never unregister disabled content or delete existing items and blocks.

Where practical, use the existing availability check to disable special gameplay functionality.

Recipe filtering is not required. Modpack authors can manage crafting recipes separately.

Do not introduce additional infrastructure or unnecessary complexity to enforce availability restrictions.

Availability-related limitations must not block the implementation of new items or blocks.

## Minecraft and NeoForge Conventions

- Use standard registry mechanisms for items, blocks, block entities, menus, and other registered objects.
- Use lowercase snake_case for registry IDs and resource file names.
- Keep registration code organized and separate from gameplay logic.
- Use translation keys instead of hardcoded player-facing text.
- Use standard resource and data directory structures.
- Prefer vanilla rendering and interaction systems where possible.
- Keep client-only code separate from common and server-side code.
- Never reference client-only classes from code that may run on a dedicated server.

## Multiplayer and Server Authority

All gameplay mechanics must work correctly in singleplayer and dedicated multiplayer environments.

- Gameplay logic must be server-authoritative.
- Never trust client-provided gameplay values without validation.
- Validate inventory interactions, menu actions, and network payloads.
- Synchronize only the data required by clients.
- Avoid unnecessary network traffic.
- Ensure player-specific state is correctly isolated.
- Prevent unintended item, fluid, and energy duplication.
- Handle player disconnects, deaths, dimension changes, and chunk unloading where relevant.

## Persistence

- Persist item and block entity data using appropriate Minecraft APIs.
- Preserve relevant item properties when placing and breaking blocks.
- Handle missing or invalid saved data safely.
- Avoid unnecessary changes to existing registry IDs and persistent data formats.
- Consider backward compatibility before changing released content.

## Performance

- Avoid unnecessary per-tick processing.
- Do not repeatedly scan large areas or inventories without a clear reason.
- Cache expensive calculations where appropriate.
- Avoid excessive object allocation, network synchronization, and logging.
- Machines must not continue unnecessary processing when idle, disabled, or unable to operate.
- Do not force-load chunks unless explicitly required and approved.

## Mod Integrations

Potential integrations include JEI, Jade, Curios, and other relevant mods.

- Integrations must remain optional unless explicitly decided otherwise.
- Unendables must work without optional integration mods installed.
- Keep integration-specific code isolated.
- Do not add optional dependencies before they are needed.
- Verify API compatibility before implementing integrations.
- Curios is optional. Its data-driven `unending_module` player slot accepts the Module Controller and items in `#unendables:modules`; add every future Unending Module to that tag. Discover equipped modules and controllers through the shared `ActiveModules` source collection, not per-module Curios gameplay logic. Preserve held-item interactions and work without Curios installed.
- The configurable Open Module Controller keybind defaults to U and selects an equipped Curios controller before main hand, offhand, and inventory. The unbound-by-default Toggle Module Controller keybind toggles available modules across all carried and equipped controllers as one group. Handle requests server-side and bind open menus to their original controller location.

## Assets and Textures

- Use vanilla assets as temporary placeholders when custom textures are not yet available.
- Do not copy vanilla textures into the repository unnecessarily.
- Reference vanilla assets through the appropriate resource locations.
- For simple Unending variants of vanilla items, prefer the corresponding vanilla texture with a permanent visual-only enchantment glint where appropriate.
- Do not generate or replace custom textures unless explicitly requested.
- Keep item models, block models, translations, and other assets organized.
- Unending Modules use three 32x32 item texture layers: the shared `module_base`, the shared grayscale `module_overlay`, and a centered module-specific icon. Tint only the overlay; define each module's active color in its item definition and use `#606060` when inactive. Reuse these layers instead of creating separate active and inactive textures.
- Unending Modules share a three-line tooltip: an aqua localized Unending effect name; a gray status and sneak-right-click instruction with the active/inactive value in green/red; and a gray italic localized functionality description. Supply the effect and description translation keys when registering each module.
- The Module Controller reuses `module_base` and `module_overlay` without an icon layer; tint the overlay fixed ice-white (`#E0F5F5`) and give it a visual-only enchantment glint. Its localized tooltip shows Unending Effects, active/total module counts and bulk-toggle instructions, an italic description, and SHIFT-expanded effect titles in storage order with availability and activation colors.
- Active and available modules appear in the shared Unending Effects status indicator. Add future module sources to the shared active-module collection so its server-synchronized inventory tooltip includes them automatically.

## Workflow and Validation

Before making changes:

1. Inspect the relevant existing code and project structure.
2. Understand the requested functionality.
3. Identify the smallest appropriate implementation.
4. Preserve unrelated functionality.

After making changes:

1. Review the modified files.
2. Check imports, registry IDs, resource locations, and translations.
3. Run the appropriate Gradle build or compilation checks.
4. Fix errors introduced by the changes.
5. Update relevant documentation and changelog entries when applicable.
6. Summarize the implementation and any remaining manual testing requirements.

Use the project's Gradle wrapper.

Windows:

- `.\gradlew.bat build`
- `.\gradlew.bat runClient`
- `.\gradlew.bat runServer`

Linux/macOS:

- `./gradlew build`
- `./gradlew runClient`
- `./gradlew runServer`

Do not claim that functionality has been tested in-game unless an actual in-game test was performed.

Do not automatically start long-running Minecraft client or server processes unless requested.

## Documentation

Keep documentation accurate and maintainable.

As the project grows, separate documentation for:

- Players
- Modpack authors
- Developers

Maintain a changelog for meaningful gameplay changes, additions, and bug fixes.

Do not document unimplemented features as existing functionality.

## Git and Repository Hygiene

Treat this repository as a future public open-source repository, even while it is private.

- Preserve the existing project license.
- Never commit credentials, tokens, API keys, or other secrets.
- Never commit personal information or machine-specific absolute paths.
- Exclude generated build outputs, development runtime files, logs, crash reports, and local saves.
- Do not commit AI conversation transcripts or temporary development prompts.
- Do not commit or push changes unless explicitly requested.
- Never push directly to the main branch.
- When remote repository changes are requested, use a separate branch and pull request.
- Do not perform destructive Git operations without explicit approval.

## Scope Control

Implement only what has been requested.

Future ideas may include energy cells, portable batteries, charms, charm bags, resource generators, fluid sources, and reusable building utilities.

These ideas are not finalized requirements.

Do not implement them until their functionality has been explicitly discussed and approved.

## Handling Implementation Limitations

Do not abandon an entire implementation because one requirement cannot be fulfilled.

When encountering API limitations or conflicting requirements:

- Implement the parts that can be completed safely.
- Preserve existing functionality.
- Clearly report incomplete requirements and known limitations.
- Ask for clarification when a significant design decision is required.
- Do not silently omit requested functionality.
- Avoid introducing disproportionate complexity to satisfy a minor requirement.
