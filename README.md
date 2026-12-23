# MTR PSD Arrival Lights

Fabric 1.18.2 client addon for [Minecraft Transit Railway](https://github.com/Minecraft-Transit-Railway/Minecraft-Transit-Railway) 3.2.2.

Platform screen door and automatic platform gate warning lights flash during the 30 seconds before a train arrives, stay solid while the doors are open, and turn off as soon as the doors close. The flash rate is about 0.5 seconds on and 0.5 seconds off.

## Compatibility

This Mod has only been tested on Minecraft 1.18.2 Fabric. Please use this Mod with caution if you're using other game versions.
Meanwhile, this Mod only been tested on the original Platform Screen Door components in the MTR Mod. Using customised versions of the Platform Screen Door components may not work or may even cause errors and damages.

## Install

1. Install Minecraft Transit Railway `MTR-fabric-1.18.2-3.2.2`.
2. Put `MTR-PSD-Arrival-Lights-1.18.2-1.0.3.jar` into the instance `mods` folder.
3. Launch the game. Locked doors do not flash.

## Build

1. Copy `MTR-fabric-1.18.2-3.2.2.jar` into `libs/`.
2. Run:

```bash
./gradlew remapJar
```

The remapped JAR is written to `build/libs/`.

## License

[MITNC-1.0](LICENSE) (MIT + NO CLAUDE License). Source-available: MIT-style terms for everyone except Anthropic, PBC and the excluded parties named in `LICENSE`.
