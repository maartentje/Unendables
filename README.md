# Unendables

Unendables is a NeoForge mod for Minecraft 26.1.2. Unendables adds a collection of infinite resources, powerful modules, and reusable utilities designed to reduce repetitive tasks without breaking progression. Fully configurable and modpack-friendly.

Build with Java 25 using the Gradle wrapper: `./gradlew build` (or `gradlew.bat build` on Windows).

Each item can be enabled or disabled in the world's `serverconfig/unendables-server.toml`. Use `defaultconfigs/unendables-server.toml` to set defaults for newly created worlds. In singleplayer, the server configuration can also be edited from Mods → Unendables → Config while a world is open. Changes require leaving and rejoining the world; dedicated servers must be restarted after editing their configuration. Remote clients cannot change the server's settings.

Disabled items remain registered and can still be obtained with commands. They are hidden from the Unendables creative tab and, when JEI is installed, from JEI. Existing stacks are preserved and display a disabled-status tooltip. Recipes are not filtered by availability; modpack authors can change recipes separately.
