package fr.skindepth.skin;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Display;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Dense volumetric voxel renderer for the player model. */
public final class SkinDeepRenderer {
    private static final float PIXEL = 1.0f / 16.0f;

    private final JavaPlugin plugin;
    private final Map<UUID, RenderedModel> rendered = new HashMap<>();

    public SkinDeepRenderer(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public int render(Player target, SkinModelLayout layout,
                      List<SkinVoxelGeometry.Voxel> voxels, int maximumPixels,
                      boolean hideOriginalPlayer) {
        if (voxels.size() > maximumPixels) {
            throw new IllegalArgumentException("Ce modèle demande " + voxels.size()
                    + " cubes, au-dessus de la limite configurée (" + maximumPixels + ").");
        }
        clear(target.getUniqueId());

        Location origin = target.getLocation();
        World world = origin.getWorld();
        List<PixelDisplay> displays = new ArrayList<>(voxels.size());

        try {
            int pixelIndex = 0;
            long seed = target.getUniqueId().getMostSignificantBits()
                    ^ target.getUniqueId().getLeastSignificantBits();
            for (SkinVoxelGeometry.Voxel voxel : voxels) {
                Vector3f local = new Vector3f(voxel.x(), voxel.y(), voxel.z());
                long pixelSeed = seed + (long) pixelIndex++ * 0x9E3779B97F4A7C15L;
                float jitterX = 0.0f;
                float jitterY = 0.0f;
                float jitterZ = 0.0f;
                float trailWeight = noise(pixelSeed + 0xD1B54A32D192ED03L);
                // Randomized per-voxel timing avoids a rigid top-to-bottom reveal.
                float activationDelay = noise(pixelSeed + 0xA0761D6478BD642FL) * 12.0f;
                Location location = worldLocation(origin,
                        new Vector3f(0.0f, 0.9f, 0.0f), origin.getYaw());
                BlockDisplay display = world.spawn(location, BlockDisplay.class);
                display.setBlock(Bukkit.createBlockData(SkinBlockPalette.closest(voxel.argb())));
                // Keep displays visible by default. Explicit per-viewer visibility can
                // prevent some compatible clients from receiving the entity spawn packet.
                display.setVisibleByDefault(true);
                float voxelScale = 1.0f;
                Vector3f spinAxis = new Vector3f(
                        noise(pixelSeed + 0x632BE59BD9B4E019L) - 0.5f,
                        noise(pixelSeed + 0x94D049BB133111EBL) - 0.5f,
                        noise(pixelSeed + 0xD1B54A32D192ED03L) - 0.5f);
                if (spinAxis.lengthSquared() < 0.0001f) spinAxis.set(0.0f, 1.0f, 0.0f);
                spinAxis.normalize();
                float spinRate = 7.0f + noise(pixelSeed + 0xA0761D6478BD642FL) * 11.0f;
                float spinPhase = noise(pixelSeed + 0xE7037ED1A0B428DBL) * 6.2831855f;
                display.setTransformation(pixelTransform(0.0f, voxelScale, new Quaternionf(), 0.0f));
                display.setInterpolationDuration(0);
                display.setTeleportDuration(0);
                display.setBrightness(new Display.Brightness(15, 15));
                display.setShadowRadius(0.0f);
                display.setShadowStrength(0.0f);
                display.setViewRange(1.0f);
                display.setGravity(false);
                display.setInvulnerable(true);
                display.setPersistent(false);
                displays.add(new PixelDisplay(display.getUniqueId(), local, voxel.part(),
                        activationDelay, jitterX, jitterY, jitterZ, trailWeight,
                        voxelScale, spinAxis, spinRate, spinPhase));
            }
        } catch (RuntimeException exception) {
            for (PixelDisplay pixelDisplay : displays) {
                var entity = Bukkit.getEntity(pixelDisplay.entityId());
                if (entity != null) entity.remove();
            }
            throw exception;
        }

        boolean wasInvisible = target.isInvisible();
        var scaleAttribute = target.getAttribute(Attribute.SCALE);
        double originalScale = scaleAttribute == null ? 1.0 : scaleAttribute.getBaseValue();
        RenderedModel model = new RenderedModel(target.getUniqueId(), displays,
                origin.getWorld().getUID(), origin.clone(), origin.getYaw(), wasInvisible, originalScale);
        // Hide the vanilla player model for the transforming player too.
        target.setInvisible(true);
        if (hideOriginalPlayer) {
            // The local client keeps rendering its own player model; hide it from other viewers.
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                if (viewer.getUniqueId().equals(target.getUniqueId())) continue;
                viewer.hidePlayer(plugin, target);
                model.hiddenViewerIds.add(viewer.getUniqueId());
            }
        }
        model.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> follow(model), 1L, 1L);
        rendered.put(target.getUniqueId(), model);
        return displays.size();
    }

    public boolean reassemble(UUID playerId) {
        RenderedModel model = rendered.get(playerId);
        if (model == null) return false;
        model.reassembling = true;
        return true;
    }

    public void clear(UUID playerId) {
        RenderedModel model = rendered.remove(playerId);
        if (model == null) return;
        if (model.task != null) model.task.cancel();
        for (PixelDisplay pixelDisplay : model.displays) {
            var entity = Bukkit.getEntity(pixelDisplay.entityId());
            if (entity != null) entity.remove();
        }
        Player target = Bukkit.getPlayer(playerId);
        if (target != null) {
            target.setInvisible(model.wasInvisible);
            var scaleAttribute = target.getAttribute(Attribute.SCALE);
            if (scaleAttribute != null) scaleAttribute.setBaseValue(model.originalScale);
            for (UUID viewerId : model.hiddenViewerIds) {
                Player viewer = Bukkit.getPlayer(viewerId);
                if (viewer != null) viewer.showPlayer(plugin, target);
            }
        }
    }

    public void updateViewer(Player viewer, boolean hideOriginalPlayer) {
        for (RenderedModel model : rendered.values()) {
            if (model.playerId.equals(viewer.getUniqueId())) continue;
            Player target = Bukkit.getPlayer(model.playerId);
            if (target != null && target.isOnline() && hideOriginalPlayer) {
                viewer.hidePlayer(plugin, target);
                model.hiddenViewerIds.add(viewer.getUniqueId());
            }
        }
    }

    public void clearAll() {
        for (UUID playerId : List.copyOf(rendered.keySet())) clear(playerId);
    }

    public boolean isRendered(UUID playerId) {
        return rendered.containsKey(playerId);
    }

    private void follow(RenderedModel model) {
        Player target = Bukkit.getPlayer(model.playerId);
        if (target == null || !target.isOnline()) {
            clear(model.playerId);
            return;
        }

        Location current = target.getLocation();
        if (!current.getWorld().getUID().equals(model.worldId)) {
            clear(model.playerId);
            return;
        }
        float yaw = current.getYaw();
        model.animationClock += 0.18f;
        org.bukkit.util.Vector velocity = target.getVelocity();
        double horizontalSpeed = Math.sqrt(velocity.getX() * velocity.getX()
                + velocity.getZ() * velocity.getZ());
        boolean sneaking = target.isSneaking();
        boolean sprinting = target.isSprinting();
        boolean swimming = target.isSwimming();
        boolean gliding = target.isGliding();
        boolean onGround = target.isOnGround();
        if (onGround && !model.wasOnGround && model.lastVerticalVelocity < -0.55f) {
            model.landingPulse = 1.0f;
            model.landingStrength = Math.min(0.34f,
                    Math.max(0.10f, (-model.lastVerticalVelocity - 0.45f) * 0.12f));
        }
        model.wasOnGround = onGround;
        model.lastVerticalVelocity = (float) velocity.getY();
        if (model.landingPulse > 0.0f) {
            model.landingPulse = Math.max(0.0f, model.landingPulse - 0.075f);
        }
        float landingEnvelope = (float) Math.sin((1.0f - model.landingPulse) * Math.PI);
        double totalSpeed = Math.sqrt(velocity.getX() * velocity.getX()
                + velocity.getY() * velocity.getY() + velocity.getZ() * velocity.getZ());
        float intensity;
        if (swimming || gliding) {
            intensity = (float) Math.min(1.0, totalSpeed / 0.18);
            if (intensity > 0.02f) model.animationPhase += 0.2f + (float) totalSpeed * 1.1f;
        } else {
            intensity = target.isOnGround()
                    ? (float) Math.min(1.0, horizontalSpeed / (sprinting ? 0.27 : 0.22))
                    : 0.0f;
            if (intensity > 0.03f) {
                model.animationPhase += (0.35f + (float) horizontalSpeed * 0.5f)
                        * (sprinting ? 1.35f : 1.0f);
            }
        }
        float swing = swimming
                ? (float) Math.sin(model.animationPhase) * 0.78f * Math.max(0.35f, intensity)
                : gliding || sneaking ? 0.0f
                : (float) Math.sin(model.animationPhase) * 0.68f * intensity
                    * (sprinting ? 1.25f : 1.0f);
        float fallLean = !onGround && !swimming && !gliding
                ? Math.max(-0.22f, Math.min(0.22f, -(float) velocity.getY() * 0.09f)) : 0.0f;
        float bodyPitch = swimming || gliding ? (float) (Math.PI / 2.0)
                : (sprinting ? -0.10f * intensity : sneaking ? 0.07f : 0.0f) + fallLean;
        float bodyPivotY = swimming || gliding ? 0.4f : 1.5f;
        float breathing = (float) Math.sin(model.animationClock * 0.075f) * 0.009f;
        float stepBob = intensity > 0.02f
                ? Math.abs((float) Math.sin(model.animationPhase * 2.0f)) * 0.026f * intensity
                : 0.0f;
        float headPitch = sneaking ? 0.0f : (float) Math.toRadians(current.getPitch());
        headPitch = Math.max(-1.2f, Math.min(1.2f, headPitch));
        Pose pose = new Pose(bodyPitch, headPitch, swing, breathing + stepBob,
                bodyPivotY, swimming, gliding);
        if (model.reassembling) {
            model.activationTicks = Math.max(0.0f, model.activationTicks - 2.0f);
            if (model.activationTicks <= 0.0f) {
                clear(model.playerId);
                return;
            }
        } else {
            model.activationTicks = Math.min(32.0f, model.activationTicks + 2.0f);
        }
        boolean activating = model.reassembling
                ? model.activationTicks > 0.0f : model.activationTicks < 32.0f;
        boolean moved = !model.lastOrigin.getWorld().equals(current.getWorld())
                || model.lastOrigin.distanceSquared(current) >= 0.0004
                || Math.abs(angleDifference(model.lastYaw, yaw)) >= 0.5f;
        float previousCompactBlend = model.compactBlend;
        float compactTarget = sneaking ? 1.0f : 0.0f;
        model.compactBlend += (compactTarget - model.compactBlend) * 0.24f;
        if (Math.abs(compactTarget - model.compactBlend) < 0.015f) {
            model.compactBlend = compactTarget;
        }
        var scaleAttribute = target.getAttribute(Attribute.SCALE);
        if (scaleAttribute != null) {
            // Vanilla sneak height is 1.5 blocks; 0.625 scale makes it 15/16 block.
            scaleAttribute.setBaseValue(model.originalScale * (1.0 - 0.375 * model.compactBlend));
        }
        boolean compactAnimating = Math.abs(previousCompactBlend - model.compactBlend) > 0.001f;
        boolean particlesMoving = false;
        for (ParticleState state : model.particleStates.values()) {
            if (state.velocity.lengthSquared() > 0.00001f) {
                particlesMoving = true;
                break;
            }
        }
        boolean animated = activating || compactAnimating || model.landingPulse > 0.0f
                || model.lastPose == null || !model.lastPose.approximatelyEquals(pose)
                || particlesMoving;
        if (!moved && !animated) return;

        Location renderOrigin = current.clone().add(0.0, pose.verticalOffset(), 0.0);
        double radians = Math.toRadians(yaw);
        float cosYaw = (float) Math.cos(radians);
        float sinYaw = (float) Math.sin(radians);
        float localVelocityX = (float) velocity.getX() * cosYaw
                + (float) velocity.getZ() * sinYaw;
        float localVelocityZ = -(float) velocity.getX() * sinYaw
                + (float) velocity.getZ() * cosYaw;
        float jumpStretch = !target.isOnGround() && velocity.getY() > 0.05
                ? Math.min(0.22f, (float) velocity.getY() * 0.45f) : 0.0f;

        for (PixelDisplay pixelDisplay : model.displays) {
            var entity = Bukkit.getEntity(pixelDisplay.entityId());
            if (entity instanceof BlockDisplay display && display.isValid()) {
                float progress = Math.max(0.0f, Math.min(1.0f,
                        (model.activationTicks - pixelDisplay.activationDelay()) / 10.0f));
                float spinAngle = (activating || progress < 1.0f)
                        ? (model.animationClock * pixelDisplay.spinRate()
                            + pixelDisplay.spinPhase()) * (1.0f - progress) : 0.0f;
                Quaternionf spin = new Quaternionf().rotationAxis(
                        spinAngle, pixelDisplay.spinAxis());
                // Also refresh the per-axis voxel scale while the crouch cube blends in/out.
                display.setTransformation(pixelTransform(
                        progress, pixelDisplay.voxelScale(), spin, model.compactBlend));

                Vector3f animatedPosition = applyPose(
                        pixelDisplay.localPosition(), pixelDisplay.part(), pose);
                animatedPosition.add(pixelDisplay.jitterX(),
                        pixelDisplay.jitterY(), pixelDisplay.jitterZ());
                if (landingEnvelope > 0.001f) {
                    float spill = model.landingStrength * landingEnvelope;
                    float radial = (float) Math.sqrt(animatedPosition.x * animatedPosition.x
                            + animatedPosition.z * animatedPosition.z);
                    if (radial > 0.0001f) {
                        animatedPosition.x += animatedPosition.x / radial * spill;
                        animatedPosition.z += animatedPosition.z / radial * spill;
                    }
                    animatedPosition.y *= 1.0f - spill * 0.42f;
                }

                if (sprinting && pixelDisplay.trailWeight() > 0.72f) {
                    float trail = Math.min(0.18f, (float) horizontalSpeed * 0.35f)
                            * ((pixelDisplay.trailWeight() - 0.72f) / 0.28f);
                    animatedPosition.add(-localVelocityX * trail, 0.0f, -localVelocityZ * trail);
                }
                if (jumpStretch > 0.0f && model.compactBlend < 0.99f) {
                    animatedPosition.y = 1.0f
                            + (animatedPosition.y - 1.0f) * (1.0f + jumpStretch);
                }

                // Fold the complete body into a true one-block cube (15/16 high hitbox).
                // Original model bounds are approximately 0.75 x 2.0 x 0.25 blocks.
                Vector3f compactShape = new Vector3f(
                        animatedPosition.x * (4.0f / 3.0f),
                        animatedPosition.y * 0.5f,
                        animatedPosition.z * 4.0f);
                animatedPosition.lerp(compactShape, model.compactBlend);

                Vector3f activationCenter = new Vector3f(0.0f, 0.9f, 0.0f);
                Vector3f swarmTarget = activationCenter.lerp(animatedPosition, progress);
                ParticleState particle = model.particleStates.get(pixelDisplay.entityId());
                if (particle == null) {
                    particle = new ParticleState(swarmTarget);
                    model.particleStates.put(pixelDisplay.entityId(), particle);
                }

                // Every voxel keeps its own spring/velocity state during all poses,
                // not only during the initial transformation.
                final float dt = 0.05f;
                float dx = swarmTarget.x - particle.position.x;
                float dy = swarmTarget.y - particle.position.y;
                float dz = swarmTarget.z - particle.position.z;
                float spring = model.reassembling ? 24.0f : activating ? 18.0f : 28.0f;
                float turbulence = activating ? 0.075f : model.reassembling ? 0.02f : 0.002f;
                float phase = model.animationPhase + particle.phase;
                particle.velocity.x = (particle.velocity.x + dx * spring * dt
                        + (float) Math.sin(phase * 1.7f) * turbulence * dt) * 0.74f;
                particle.velocity.y = (particle.velocity.y + dy * spring * dt
                        + (float) Math.cos(phase * 1.3f) * turbulence * dt) * 0.74f;
                particle.velocity.z = (particle.velocity.z + dz * spring * dt
                        + (float) Math.sin(phase * 1.1f + particle.phase) * turbulence * dt) * 0.74f;
                particle.position.add(particle.velocity.x * dt,
                        particle.velocity.y * dt, particle.velocity.z * dt);
                if (particle.position.distanceSquared(swarmTarget) < 0.00002f
                        && particle.velocity.lengthSquared() < 0.00002f) {
                    particle.position.set(swarmTarget);
                    particle.velocity.zero();
                }

                display.teleport(worldLocation(renderOrigin, particle.position, yaw));
            }
        }
        model.lastOrigin = current.clone();
        model.lastYaw = yaw;
        model.lastPose = pose;
    }

    private static Transformation pixelTransform(float progress, float voxelScale,
                                                 Quaternionf rotation, float compactBlend) {
        float amount = Math.max(0.0f, Math.min(1.0f, progress));
        float compact = Math.max(0.0f, Math.min(1.0f, compactBlend));
        float x = PIXEL * voxelScale * (1.0f + compact / 3.0f) * amount;
        float y = PIXEL * voxelScale * (1.0f - compact * 0.5f) * amount;
        float z = PIXEL * voxelScale * (1.0f + compact * 3.0f) * amount;
        return new Transformation(new Vector3f(-x * 0.5f, -y * 0.5f, -z * 0.5f),
                new Quaternionf(rotation), new Vector3f(x, y, z), new Quaternionf());
    }

    private static float noise(long value) {
        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;
        value ^= value >>> 31;
        return (value >>> 40 & 0xFFFFFFL) / 16777215.0f;
    }

    private static Vector3f applyPose(Vector3f position,
                                      SkinModelLayout.Part part, Pose pose) {
        Vector3f bodyPivot = new Vector3f(0.0f, pose.bodyPivotY(), 0.0f);
        Vector3f transformed = rotateAroundX(position, bodyPivot, pose.bodyPitch());
        Vector3f transformedBodyPivot = rotateAroundX(bodyPivot, bodyPivot, pose.bodyPitch());

        if (part == SkinModelLayout.Part.HEAD) {
            return rotateAroundX(transformed, transformedBodyPivot, pose.headPitch());
        }

        float angle = switch (part) {
            case RIGHT_ARM, LEFT_LEG -> pose.swing();
            case LEFT_ARM, RIGHT_LEG -> -pose.swing();
            default -> 0.0f;
        };
        if (part == SkinModelLayout.Part.RIGHT_ARM || part == SkinModelLayout.Part.LEFT_ARM
                || part == SkinModelLayout.Part.RIGHT_LEG || part == SkinModelLayout.Part.LEFT_LEG) {
            float pivotX = switch (part) {
                // Arms rotate around the shoulder, at the outer edge of the torso.
                case RIGHT_ARM -> -0.25f;
                case LEFT_ARM -> 0.25f;
                case RIGHT_LEG -> -0.125f;
                case LEFT_LEG -> 0.125f;
                default -> 0.0f;
            };
            float pivotY = (part == SkinModelLayout.Part.RIGHT_ARM
                    || part == SkinModelLayout.Part.LEFT_ARM) ? 1.5f : 0.75f;
            Vector3f pivot = rotateAroundX(
                    new Vector3f(pivotX, pivotY, 0.0f), bodyPivot, pose.bodyPitch());
            Vector3f result = rotateAroundX(transformed, pivot, angle);
            if (pose.gliding() && (part == SkinModelLayout.Part.RIGHT_ARM
                    || part == SkinModelLayout.Part.LEFT_ARM)) {
                float spread = part == SkinModelLayout.Part.RIGHT_ARM ? -1.15f : 1.15f;
                result = rotateAroundZ(result, pivot, spread);
            }
            return result;
        }
        return transformed;
    }

    private static Vector3f rotateAroundX(Vector3f point, Vector3f pivot, float angle) {
        if (angle == 0.0f) return new Vector3f(point);
        float dy = point.y - pivot.y;
        float dz = point.z - pivot.z;
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        return new Vector3f(point.x,
                pivot.y + dy * cos - dz * sin,
                pivot.z + dy * sin + dz * cos);
    }

    private static Vector3f rotateAroundZ(Vector3f point, Vector3f pivot, float angle) {
        if (angle == 0.0f) return new Vector3f(point);
        float dx = point.x - pivot.x;
        float dy = point.y - pivot.y;
        float cos = (float) Math.cos(angle);
        float sin = (float) Math.sin(angle);
        return new Vector3f(pivot.x + dx * cos - dy * sin,
                pivot.y + dx * sin + dy * cos, point.z);
    }

    private record Pose(float bodyPitch, float headPitch, float swing, float verticalOffset,
                       float bodyPivotY, boolean swimming, boolean gliding) {
        private boolean approximatelyEquals(Pose other) {
            return Math.abs(bodyPitch - other.bodyPitch) < 0.01f
                    && Math.abs(headPitch - other.headPitch) < 0.01f
                    && Math.abs(swing - other.swing) < 0.01f
                    && Math.abs(verticalOffset - other.verticalOffset) < 0.001f
                    && Math.abs(bodyPivotY - other.bodyPivotY) < 0.001f
                    && swimming == other.swimming && gliding == other.gliding;
        }
    }

    private static Location worldLocation(Location origin, Vector3f local, float yaw) {
        double radians = Math.toRadians(yaw);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        double worldX = local.x * cos - local.z * sin;
        double worldZ = local.x * sin + local.z * cos;
        return origin.clone().add(worldX, local.y, worldZ);
    }

    private static float angleDifference(float first, float second) {
        float difference = (second - first) % 360.0f;
        if (difference > 180.0f) difference -= 360.0f;
        if (difference < -180.0f) difference += 360.0f;
        return difference;
    }

    private record Dimensions(float width, float height, float depth) { }
    private record PixelDisplay(UUID entityId, Vector3f localPosition,
                                SkinModelLayout.Part part, float activationDelay,
                                float jitterX, float jitterY, float jitterZ,
                                float trailWeight, float voxelScale,
                                Vector3f spinAxis, float spinRate, float spinPhase) { }

    private static final class RenderedModel {
        private final UUID playerId;
        private final List<PixelDisplay> displays;
        private final UUID worldId;
        private Location lastOrigin;
        private float lastYaw;
        private float animationPhase;
        private float animationClock;
        private float landingPulse;
        private float landingStrength;
        private float lastVerticalVelocity;
        private boolean wasOnGround;
        private float activationTicks;
        private float compactBlend;
        private boolean reassembling;
        private Pose lastPose;
        private BukkitTask task;
        private final java.util.Set<UUID> hiddenViewerIds = new java.util.HashSet<>();
        private final Map<UUID, ParticleState> particleStates = new HashMap<>();
        private final boolean wasInvisible;
        private final double originalScale;

        private RenderedModel(UUID playerId, List<PixelDisplay> displays,
                              UUID worldId, Location lastOrigin, float lastYaw,
                              boolean wasInvisible, double originalScale) {
            this.playerId = playerId;
            this.displays = List.copyOf(displays);
            this.worldId = worldId;
            this.lastOrigin = lastOrigin;
            this.lastYaw = lastYaw;
            this.wasInvisible = wasInvisible;
            this.originalScale = originalScale;
            for (PixelDisplay pixel : displays) {
                long seed = pixel.entityId().getMostSignificantBits()
                        ^ pixel.entityId().getLeastSignificantBits();
                float spreadX = (noise(seed) - 0.5f) * 0.72f;
                float spreadY = (noise(seed + 0x632BE59BD9B4E019L) - 0.5f) * 0.72f;
                float spreadZ = (noise(seed + 0x94D049BB133111EBL) - 0.5f) * 0.72f;
                float phase = noise(seed + 0xD1B54A32D192ED03L) * 6.2831855f;
                Vector3f spawn = new Vector3f(spreadX, 0.9f + spreadY, spreadZ);
                particleStates.put(pixel.entityId(), new ParticleState(spawn, phase));
            }
        }
    }

    private static final class ParticleState {
        private final Vector3f position;
        private final Vector3f velocity = new Vector3f();
        private final float phase;

        private ParticleState(Vector3f position) {
            this(position, 0.0f);
        }

        private ParticleState(Vector3f position, float phase) {
            this.position = new Vector3f(position);
            this.phase = phase;
        }
    }
}
