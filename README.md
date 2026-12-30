# SkinDeep

A standalone Paper plugin inspired by the pixel-based transformations of the Skin Deep Minecraft mod.

## Target

- Minecraft server: Paper 1.21.11
- Java: 21
- Build: Gradle
- Runtime dependencies: none

## Build

```bash
gradle clean build
```

The plugin JAR is generated in `build/libs/`.

GitHub Actions builds the project on pushes and pull requests to `main`, then uploads the JAR as a workflow artifact.

## Current implementation

- Reads the skin URL and skin model from a connected player's Paper profile.
- Downloads and validates PNG skin textures (64×64 modern or 64×32 legacy).
- Extracts non-transparent texels and maps them to the six faces of the player model.
- Supports classic (Steve) and slim (Alex) arm layouts for modern skins.
- Supports the legacy 64×32 layout, including the head-only hat layer and mirrored left limbs.
- Keeps base and outer skin layers separate in the mapped pixel data.
- `/skindeep inspect [joueur]` reports the texture format, model, and mapped pixel counts.
- JUnit tests cover UV bounds, classic/slim arm widths, transparency, exact ARGB preservation, the legacy hat layer, and left-limb mirroring.

## Current limitations

The 3D renderer, animation, and player-visible synchronization are not implemented yet.

A normal Paper plugin cannot simply assign an arbitrary RGB skin texture to each vanilla display entity. Display entities use Minecraft client-side item or block models and textures; their tint options do not provide a general per-pixel replacement for a player's skin. The rendering approach must solve both exact texture colors and visibility to every player before it can be considered complete.

## Roadmap

1. Validate model UV mapping against reference skins, including legacy and slim models.
2. Select a rendering architecture that can preserve arbitrary skin colors.
3. Implement pixel geometry, movement, and synchronization.
4. Add disassembly and reassembly animations.
5. Benchmark entity count and update cost with multiple viewers.
