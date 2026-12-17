# Sound Mixer (Fabric, Minecraft 1.21.11, client-side)

by Nexus Studios

Press **J** (rebindable under Controls > Sound Mixer) to open the menu.

- **All Sounds** slider: turns everything up or down at once.
- A slider and **Mute** button for each type of sound: mining, block breaking/placing, footsteps,
  explosions, eating, player attacks and damage, projectiles, weather, ambient/cave sounds, hostile
  and passive mobs, and more.
- **Individual Sounds...**: search every sound in the game and set its own volume or mute it. A
  sound's own setting overrides its type.

Volumes go from 0% (muted) to 100%. This mod makes sounds quieter, it does not boost them.
Muting remembers the slider position, so unmuting restores it.

Settings save to `config/soundmixer.json` and apply instantly, including to sounds already playing.

## Building

Requires JDK 21. Run `./gradlew build` (Windows: `gradlew.bat build`). The jar is in `build/libs/`
(use the one without `-sources`). Put it in `mods/` with Fabric API.
