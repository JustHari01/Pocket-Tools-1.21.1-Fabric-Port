# Pocket Tools (UNOFFICIAL)

Independent Fabric 1.21.1 port of [Pocket Tools by Emi](https://github.com/emilyalexandra/pocket-tools/tree/91e93d10419c00e81f006684c3b87b7af3eef712), MIT. Install on both sides with Java 21, Fabric Loader 0.16.14 or newer and Fabric API.

Right-click tools in inventory. Load the furnace with fuel and smeltable items, then right-click with an empty cursor to collect output. The cactus can destroy items and hurt you. Use a fresh test world. Old 1.20.1 nested inventory data has no migration path in this release.

Changes include component-backed item storage, registry-based jukebox playback, recipe and advancement migration, updated End portal travel and checks against incompatible furnace outputs.

Use Gradle 8.14.3 and Java 21. Run gradle clean build to package. The optional gradle -b check.gradle runClient test exits before opening a window. Only use gradle -b server.gradle runServer in a disposable isolated test checkout with a new world after accepting the Minecraft EULA. It puts a temporary chest at 0 80 0 in air, checks item and recipe registration, simulates furnace ticks and stops. Never run the test build on a live server.

Rendering, inventory interactions with real players, audio playback and dimension travel have not been tested in-game.

AI tools assisted with porting, testing and documentation.
