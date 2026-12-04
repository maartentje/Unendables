# Changelog

## Unreleased

- Added the Core II Antidote Module and Core III Purification Module for protection against harmful status effects.

- Added the Charging Module, which charges carried energy-compatible items using a shared configurable output.

- Added a JEI Fluid Replication overview based on the Perfected Fluid Replicator's fluid tag.

- Added a floating, rotating fluid template display above the Perfected Fluid Replicator.

- Added the Perfected Fluid Replicator screen, reusable fluid-container template slot, and Clear Fluid action.

- Added tag-controlled fluid sampling, generation, and transactional fluid transfers to the Perfected Fluid Replicator.

- Fixed all Replicators facing north on placement and added the Perfected Fluid Replicator's SHIFT-expanded accepted-fluid tooltip.

- Added the Perfected Fluid Replicator block foundation, recipes, and configuration.

- Fixed the existing Replicators' model references to use the renamed Replicator textures.

- Added the Core V Invulnerability Module, protecting against damage that does not bypass invulnerability.

- Added the Reach Module, with configurable block and entity interaction range bonuses.

- Grouped JEI Replication resources into larger basic and advanced grids with both available Replicators shown as catalysts.

- Added a floating, rotating template display above both Replicators.

- Added SHIFT-expanded Replicator tag tooltips and paginated JEI Replication resource overviews.

- Replaced the Unending Block Generator with the Stabilized Replicator and Perfected Replicator, adding item-tag templates, independent rates and a Core V upgrade recipe. Existing development-world generator blocks and items are not migrated.

- Renamed the lower-tier Replicator and its item tag to Stabilized Replicator, and removed the JEI search instruction from template tooltips. Existing development-world Replicator blocks and items are not migrated.

- Rebalanced Jetpack thrust with configurable ascent and horizontal speed limits in blocks per tick.

- Changed the Jetpack Module from creative flight to jump-held upward thrust.

- Added the Jetpack Module and made it an ingredient in the Flight Module recipe.

- Fixed the Instant Mining Module applying to empty hands or ineffective tools.

- Added the Totem Module with a configurable per-player resurrection cooldown.

- Changed the Unending Ender Pearl recipe to require Unending Core III.

- Added the Instant Mining Module for fast survival mining with suitable tools.

- Added the configurable Resistance Module, providing vanilla Resistance III by default.

- Added the Unending Ender Pearl and Unending Experience Bottle.

- Changed the Flight Module recipe to require Core IV and the Perfected Energy Cell recipe to require Core V.

- Split fire and lava protection between the Fire Resistance Module and the new Lava Resistance Module; updated their recipes and the Perfected Energy Cell's Core requirement.

- Added crafting recipes for the Unstable, Stabilized, and Perfected Energy Cells and the Unending Block Generator.

- Added the Proximity Energy Cell recipe and updated the Unending Lava Bucket, Module Controller, and requested module recipes.

- Updated the crafting recipes for multitools, reusable supplies, and the Feeding, Magnetism, and Step Assist Modules.

- Rebalanced the five alternative Unending Core crafting recipes.

- Added standard and alternative vanilla-ingredient crafting recipes for all five Unending Cores.

- Updated all five Unending Core item models to use their tier-specific textures.

- Fixed the Unending Block Generator's diamond frame missing when empty and in item form.

- Updated Energy Cell and default Unending Block Generator models to use their dedicated textures.

- Added configurable keybinds to open a carried or equipped Module Controller and to toggle available modules across all controllers.

- Added optional Curios integration with an Unending Module slot and shared detection of equipped modules and controllers.

- Added the Module Controller's layered ice-white appearance, visual glint, and expandable stored-effects tooltip.

- Added individual module toggling in the Module Controller GUI and bulk toggling by sneak-right-clicking the controller.

- Added the Module Controller item, recipe, and scrollable 90-slot storage GUI with dynamically revealed slots and compaction on close. Active stored modules provide their normal effects while the controller is carried.

- Added the Flight Module, granting creative-style flight through NeoForge's flight-permission attribute.

- Added the configurable Step Assist Module, which increases minimum step height using a temporary attribute modifier.

- Added the configurable Tracking Module with player-specific enemy and attacked-target outlines.

- Added the configurable Magnetism Module for attracting dropped items and experience orbs.

- Hid the Unending Effects indicator from the HUD while keeping its inventory entry, and preserved external potion visibility when module effects refresh.

- Added the Unending Effects status indicator and its active-module overview.

- Added Night Vision, Water Breathing, Fire Resistance, Swiftness, Jumping, and Slow Falling Modules, with configurable Swiftness and Jumping levels.

- Updated module appearances to use shared layered textures and state-dependent overlay colors.

- Corrected the Feeding Module to speed up manually eating food instead of consuming food automatically.

- Added toggleable Feeding and Saturating Modules with crafting recipes and individual availability settings.

- Updated default generator templates to include tuff, basalt, and blackstone instead of polished granite, diorite, and andesite.

- Fixed adjacent block faces disappearing through transparent Unending Block Generator templates.

- Expanded the default Unending Block Generator template tag with more stone variants, ground blocks, and building materials.

- The Unending Block Generator can now display transparent full-cube template models, including glass, instead of always using the fallback appearance.

- The Unending Block Generator now displays its template material within a diamond-colored frame, with a dark machine appearance when empty.

- Added the Unending Block Generator with tag-controlled templates, a hidden output buffer, and configurable generation. It has no crafting recipe yet.

- Added Unending Bread and Unending Steak as reusable food items. The previous Unending Golden Carrot remains registered for existing worlds but no longer has a crafting recipe or creative-tab entry.

- Added Unending Bone Meal with a configurable cooldown after successful applications.

- Added NeoForge fluid-container compatibility for Unending Water and Lava Buckets, including partial transfers to compatible tanks and machines.

- Added Unending Water and Lava Buckets for reusable fluid placement, with crafting recipes that consume the original filled buckets.

- Added the Unending Torch, a reusable item that places non-dropping torches.

- Added Diamond and Netherite Unending Multitools, with crafting and smithing upgrades, and updated the Iron Multitool texture.

- Fixed sneak-right-click on Energy Cells blocking normal block and cable placement.

- Added the Perfected Energy Cell, a stable configurable energy source without drawbacks. It has no crafting recipe yet.

- Added the Stabilized Energy Cell with independently configurable fluctuating output and overheating. It has no crafting recipe yet.

- Energy Cells now show their current output when used; interference and overheating play a single sizzle while smoke continues at the configured interval.

- Proximity Energy Cells now interfere with one another within their activation range, and both interference and Unstable Energy Cell overheating produce configurable smoke and sound effects.

- Added the Unstable Energy Cell with fluctuating output and extraction-based overheating; it has no crafting recipe yet.

- Added the configurable Proximity Energy Cell, an infinite energy source activated by nearby players. It has no crafting recipe yet.

- Added five Unending Cores and an Unendables creative tab, using temporary vanilla textures.
- Added server-controlled enable/disable settings for each core.
- Added optional JEI visibility filtering for disabled content.
- Added the Unending Iron Multitool and its temporary crafting recipe.
- Updated the Unending Iron Multitool texture and crafting ingredients.
- Fixed a startup crash caused by accessing block tags before they are bound.
- Fixed a startup crash caused by accessing item components before they are bound.
