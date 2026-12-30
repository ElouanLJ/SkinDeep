# SkinDeep

A standalone Paper plugin inspired by the pixel-based transformations of the Skin Deep Minecraft mod.

## Target

- Minecraft server: Paper 1.21.11
- Java: 21
- Build: Gradle
- Runtime dependencies: none in the initial prototype

## Build

```bash
gradle clean build
```

The plugin JAR is generated in `build/libs/`.

GitHub Actions also builds the project on pushes and pull requests to `main`, and uploads the JAR as a workflow artifact.

## Current status

This repository currently contains the initial plugin scaffold only. The skin-pixel renderer and transformations are **not implemented yet**. The first development milestone is to retrieve a player's skin texture, map the visible skin pixels to 3D display elements, and verify that other players can see the same result.

## Development roadmap

1. Skin texture retrieval and caching.
2. Player-model mapping (Steve/Alex, base layer and overlay layer).
3. Pixel-to-3D renderer and viewer synchronization.
4. Disassembly and reassembly animation.
5. Further transformations and performance work.

## Compatibility note

A server-only Paper plugin cannot replace the vanilla player model with arbitrary client-side geometry directly. The renderer will therefore need to use Minecraft display entities or carefully managed packets. The implementation must be benchmarked with multiple viewers before claiming visual or performance parity with the original mod.