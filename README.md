# SkinDeep

A standalone Paper plugin inspired by the pixel-based transformations of the Skin Deep Minecraft mod.

## Target

- Minecraft server: Paper 1.21.11
- Java: 21
- Build: Gradle
- Runtime plugin dependencies: none
- Client requirement: the included resource pack is required to display the custom colored cubes.

## Build

```bash
gradle clean build resourcePack
```

The plugin JAR is generated in `build/libs/` and the client resource pack in `build/distributions/SkinDeep-resource-pack.zip`.

GitHub Actions builds both files and uploads them together as a workflow artifact.

## Commands

- `/skindeep inspect [player]`: analyzes a connected player's skin.
- `/skindeep render [player]`: creates the pixel-cube model.
- `/skindeep clear [player]`: removes that player's rendered model.
- `/skindeep pack`: sends the configured resource pack to all online players.

## Renderer prototype

- Each visible skin texel becomes a small `ItemDisplay` cube.
- The resource pack defines one white cube model. The plugin applies the texel's RGB value through the vanilla dyed-item tint component.
- The renderer supports modern 64x64 skins, classic/slim arms, legacy 64x32 skins, the legacy head hat layer, and mirrored legacy left limbs.
- The model follows the player's position and yaw.
- The maximum number of cubes is configurable with `renderer.maximum-pixels` in `plugins/SkinDeep/config.yml` (default: 1400).

### Resource pack setup

1. Build the project or download the `SkinDeep-resource-pack.zip` artifact from GitHub Actions.
2. Host that ZIP at a public HTTPS URL.
3. Put the URL in `plugins/SkinDeep/config.yml` under `resource-pack-url`.
4. Restart the server. Players joining will receive the pack; `/skindeep pack` resends it to everyone online.

The pack is made for Java Edition 1.21.11 (resource pack format 75). Bedrock clients do not support this custom item model.

## Current limitations

This is the first visual renderer prototype, not the finished transformation system:

- Arms and legs currently stay in their neutral pose; limb swing and body animation are not implemented yet.
- The original player entity remains visible underneath the pixel shell for now.
- Partially transparent overlay texels are currently displayed as opaque colored cubes.
- Each skin pixel is a separate display entity. Large numbers of simultaneously rendered players can therefore be expensive; use the configured cube limit and test server performance.
- Exact appearance must still be verified in a real 1.21.11 client with the resource pack accepted.

## Development status

Skin loading, UV mapping, automated mapping tests, a first RGB cube model, and a position/yaw-following renderer are implemented. The next steps are real-client visual validation, limb animation, and safe replacement/hiding of the original player model.
