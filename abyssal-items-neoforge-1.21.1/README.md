# Abyssal Items (NeoForge 1.21.1)

Setup:
1. Download the official MDK: https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle
2. Delete the MDK's `src/` folder and copy this project's `src/` folder in its place.
3. In the MDK's gradle.properties set: mod_id=abyssitems, mod_name=Abyssal Items, mod_group_id=com.abyssitems
   (the MDK's template neoforge.mods.toml is replaced by the one in this src/).
4. Run `./gradlew build` (JDK 21). Your jar is in build/libs/. Drop it in your modpack's mods folder.
