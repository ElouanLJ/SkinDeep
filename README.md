# SkinDeep

A standalone Paper plugin inspired by the pixel-based transformations of the Skin Deep Minecraft mod.

## Target

- Minecraft server: Paper 1.21.11
- Java: 21
- Build: Gradle
- Runtime plugin dependencies: none (Eagler skin API integration is optional and detected at runtime)
- Client requirement: the included resource pack is required to display the custom colored cubes.

## Downloads and installation

The latest successful build on the `main` branch is published automatically as a GitHub pre-release:

- [Latest release and plugin JAR](https://github.com/ElouanLJ/SkinDeep/releases/tag/latest)
- [Direct resource-pack ZIP](https://github.com/ElouanLJ/SkinDeep/releases/download/latest/SkinDeep-resource-pack.zip)

1. Download the plugin JAR from the latest release and put it in the server's `plugins/` folder.
2. Start the server once to generate `plugins/SkinDeep/config.yml`.
3. The default configuration already points to the hosted resource pack. If you already have an older config, set `resource-pack-url` to:
   `https://github.com/ElouanLJ/SkinDeep/releases/download/latest/SkinDeep-resource-pack.zip`
4. Restart the server. Players joining will be prompted to download the pack; use `/skindeep pack` to resend it to everyone online.

The resource pack is hosted by GitHub Releases and is refreshed automatically after each successful build on `main`. The direct ZIP URL remains the same.

## Build from source

```bash
gradle clean build resourcePack
```

The plugin JAR is generated in `build/libs/` and the client resource pack in `build/distributions/SkinDeep-resource-pack.zip`.

## Commands

- `/skindeep inspect [player]`: analyzes a connected player's skin.
- `/skindeep render [player]`: creates the pixel-cube model from the player's Bukkit/Eagler skin when available.
- `/skindeep renderurl <https-url> [player]`: creates the model from a directly accessible HTTPS PNG skin URL (64x64 or legacy 64x32). If player is omitted, the command sender must be a player.
- `/skindeep inspecturl <https-url> [player]`: analyzes a PNG skin URL without rendering it.
- `/skindeep clear [player]`: recomposes the voxel swarm in reverse order, then removes the rendered model.
- `/skindeep pack`: sends the configured resource pack to all online players.

## Renderer prototype

- Each visible skin texel becomes a small `ItemDisplay` cube.
- The resource pack defines one white cube model. The plugin applies the texel's RGB value through the vanilla dyed-item tint component.
- The renderer supports modern 64x64 skins, classic/slim arms, legacy 64x32 skins, the legacy head hat layer, and mirrored legacy left limbs.
- The model follows the player's position and yaw.
- The voxel limbs rotate around the shoulder and hip pivots instead of sliding independently.
- Ground movement drives alternating arm/leg swing; sprinting changes the cadence and amplitude.
- Sneaking bends the body and lowers the model; the head follows the player's look pitch.
- Swimming uses a horizontal body pose with alternating limb strokes.
- Elytra flight uses a horizontal pose with the arms spread.
- Rendering starts with a progressive disassembly wave from the feet upward: each voxel expands from the center of the player and grows to its skin position.
- A tiny deterministic offset separates individual voxels so the skin reads as a loose swarm rather than a perfectly solid shell.
- During sprinting, a small randomized portion of the voxels trails behind the player's movement.
- Upward movement stretches the swarm vertically to suggest the body catching up during a jump.
- Sneaking smoothly compresses the whole voxel model into an approximately one-block cube; standing restores the normal body shape.
- The maximum number of cubes is configurable with `renderer.maximum-pixels` in `plugins/SkinDeep/config.yml` (default: 1400).

## Current limitations

- Animations are reconstructed from server-visible player states. Paper does not expose the exact client-side vanilla model-part matrices, so timing and poses can differ slightly from the native client.
- Complex client-only animation details are not yet reproduced exactly; a client companion mod would be needed to read the actual rendered model transforms.
- Partially transparent overlay texels are currently displayed as opaque colored cubes.
- Each skin pixel is a separate display entity. Large numbers of simultaneously rendered players can therefore be expensive; use the configured cube limit and test server performance.
- Exact appearance must still be verified in a real 1.21.11 client with the resource pack accepted.
- On plain Paper, SkinDeep reads skins exposed through Bukkit player profiles. Some Eaglercraft clients do not expose their custom skin to Bukkit; in that case, use `/skindeep renderurl <https-url> [player]` with a direct HTTPS link to a PNG skin (64x64 or legacy 64x32). The URL must not require authentication or redirect, and downloads are limited to 2 MiB. No EaglerXServer installation is required for this manual URL workflow.

## Development status

Skin loading, UV mapping, automated mapping tests, RGB cube rendering, player following, original-player hiding, and state-driven movement poses are implemented. The renderer still needs validation in a real 1.21.11 client with the resource pack enabled.
