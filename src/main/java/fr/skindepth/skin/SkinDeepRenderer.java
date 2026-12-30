package fr.skindepth.skin;

import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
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

/**
 * First server-side renderer prototype.
 *
 * Each visible skin texel is represented by a tiny tinted item display.
 * The resource pack supplies the white cube model; the leather dye component
 * carries the texel's RGB value.
 */
public final class SkinDeepRenderer {
    private static final float PIXEL = 1.0f / 16.0f;
    private static final Transformation PIXEL_TRANSFORM = new Transformation(
            new Vector3f(), new Quaternionf(), new Vector3f(PIXEL), new Quaternionf());

    private final JavaPlugin plugin;
    private final Map<UUID, RenderedModel> rendered = new HashMap<>();
    private final Map<Integer, ItemStack> coloredItems = new HashMap<>();

    public SkinDeepRenderer(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public int render(Player target, SkinModelLayout layout,
                      List<SkinModelLayout.FacePixel> pixels, int maximumPixels,
                      boolean hideOriginalPlayer) {
        if (pixels.size() > maximumPixels) {
            throw new IllegalArgumentException("Ce skin demande " + pixels.size()
                    + " cubes, au-dessus de la limite configurée (" + maximumPixels + ").");
        }
        clear(target.getUniqueId());

        Location origin = target.getLocation();
        World world = origin.getWorld();
        List<PixelDisplay> displays = new ArrayList<>(pixels.size());

        try {
            int pixelIndex = 0;
            long seed = target.getUniqueId().getMostSignificantBits()
                    ^ target.getUniqueId().getLeastSignificantBits();
            for (SkinModelLayout.FacePixel pixel : pixels) {
                Vector3f local = pixelPosition(pixel, layout);
                long pixelSeed = seed + (long) pixelIndex++ * 0x9E3779B97F4A7C15L;
                float jitterX = (noise(pixelSeed) - 0.5f) * 0.012f;
                float jitterY = (noise(pixelSeed + 0x632BE59BD9B4E019L) - 0.5f) * 0.012f;
                float jitterZ = (noise(pixelSeed + 0x94D049BB133111EBL) - 0.5f) * 0.012f;
                float trailWeight = noise(pixelSeed + 0xD1B54A32D192ED03L);
                // Randomized per-voxel timing avoids a rigid top-to-bottom reveal.
                float activationDelay = noise(pixelSeed + 0xA0761D6478BD642FL) * 12.0f;
                Location location = worldLocation(origin,
                        new Vector3f(0.0f, 0.9f, 0.0f), origin.getYaw());
                ItemDisplay display = world.spawn(location, ItemDisplay.class);
                display.setItemStack(itemFor(pixel.argb()));
                display.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
                // Visibility is opt-in: viewers see the voxels, but the owner does not.
                display.setVisibleByDefault(false);
                for (Player viewer : Bukkit.getOnlinePlayers()) {
                    if (!viewer.getUniqueId().equals(target.getUniqueId())) {
                        viewer.showEntity(plugin, display);
                    }
                }
                display.setTransformation(pixelTransform(0.0f));
                display.setInterpolationDuration(0);
                display.setTeleportDuration(2);
                display.setBrightness(new Display.Brightness(15, 15));
                display.setShadowRadius(0.0f);
                display.setShadowStrength(0.0f);
                display.setViewRange(1.0f);
                display.setGravity(false);
                display.setInvulnerable(true);
                display.setPersistent(false);
                displays.add(new PixelDisplay(display.getUniqueId(), local, pixel.face().part(),
                        activationDelay, jitterX, jitterY, jitterZ, trailWeight));
            }
        } catch (RuntimeException exception) {
            for (PixelDisplay pixelDisplay : displays) {
                var entity = Bukkit.getEntity(pixelDisplay.entityId());
                if (entity != null) entity.remove();
            }
            throw exception;
        }

        RenderedModel model = new RenderedModel(target.getUniqueId(), displays,
                origin.getWorld().getUID(), origin.clone(), origin.getYaw());
        if (hideOriginalPlayer) {
            // The local client keeps rendering its own player model; hide it from other viewers.
            for (Player viewer : Bukkit.getOnlinePlayers()) {
                if (viewer.getUniqueId().equals(target.getUniqueId())) continue;
                viewer.hidePlayer(plugin, target);
                model.hiddenViewerIds.add(viewer.getUniqueId());
            }
        }
        model.task = Bukkit.getScheduler().runTaskTimer(plugin, () -> follow(model), 2L, 2L);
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
            for (PixelDisplay pixelDisplay : model.displays) {
                var entity = Bukkit.getEntity(pixelDisplay.entityId());
                if (entity instanceof ItemDisplay display && display.isValid()) {
                    viewer.showEntity(plugin, display);
                }
            }
        }
    }

    public void clearAll() {
        for (UUID playerId : List.copyOf(rendered.keySet())) clear(playerId);
        coloredItems.clear();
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
        org.bukkit.util.Vector velocity = target.getVelocity();
        double horizontalSpeed = Math.sqrt(velocity.getX() * velocity.getX()
                + velocity.getZ() * velocity.getZ());
        boolean sneaking = target.isSneaking();
        boolean sprinting = target.isSprinting();
        boolean swimming = target.isSwimming();
        boolean gliding = target.isGliding();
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
        float bodyPitch = swimming || gliding ? (float) (Math.PI / 2.0) : 0.0f;
        float bodyPivotY = swimming || gliding ? 0.4f : 1.5f;
        float headPitch = sneaking ? 0.0f : (float) Math.toRadians(current.getPitch());
        headPitch = Math.max(-1.2f, Math.min(1.2f, headPitch));
        Pose pose = new Pose(bodyPitch, headPitch, swing, 0.0f,
                bodyPivotY, swimming, gliding);
        boolean moved = !model.lastOrigin.getWorld().equals(current.getWorld())
                || model.lastOrigin.distanceSquared(current) >= 0.0004
                || Math.abs(angleDifference(model.lastYaw, yaw)) >= 0.5f;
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
        float previousCompactBlend = model.compactBlend;
        float compactTarget = sneaking ? 1.0f : 0.0f;
        model.compactBlend += (compactTarget - model.compactBlend) * 0.24f;
        if (Math.abs(compactTarget - model.compactBlend) < 0.015f) {
            model.compactBlend = compactTarget;
        }
        boolean compactAnimating = Math.abs(previousCompactBlend - model.compactBlend) > 0.001f;
        boolean animated = activating || compactAnimating || model.lastPose == null
                || !model.lastPose.approximatelyEquals(pose);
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
            if (entity instanceof ItemDisplay display && display.isValid()) {
                float progress = Math.max(0.0f, Math.min(1.0f,
                        (model.activationTicks - pixelDisplay.activationDelay()) / 10.0f));
                if (activating || progress < 1.0f) {
                    display.setTransformation(pixelTransform(progress));
                }

                Vector3f animatedPosition = applyPose(
                        pixelDisplay.localPosition(), pixelDisplay.part(), pose);
                animatedPosition.add(pixelDisplay.jitterX(),
                        pixelDisplay.jitterY(), pixelDisplay.jitterZ());

                if (sprinting && pixelDisplay.trailWeight() > 0.72f) {
                    float trail = Math.min(0.18f, (float) horizontalSpeed * 0.35f)
                            * ((pixelDisplay.trailWeight() - 0.72f) / 0.28f);
                    animatedPosition.add(-localVelocityX * trail, 0.0f, -localVelocityZ * trail);
                }
                if (jumpStretch > 0.0f && model.compactBlend < 0.99f) {
                    animatedPosition.y = 1.0f
                            + (animatedPosition.y - 1.0f) * (1.0f + jumpStretch);
                }

                Vector3f compactShape = new Vector3f(
                        animatedPosition.x * 1.25f,
                        0.5f + (animatedPosition.y - 0.9f) * 0.53f,
                        animatedPosition.z * 1.25f);
                animatedPosition.lerp(compactShape, model.compactBlend);

                Vector3f activationCenter = new Vector3f(0.0f, 0.9f, 0.0f);
                Vector3f swarmPosition = activationCenter.lerp(animatedPosition, progress);
                display.teleport(worldLocation(renderOrigin, swarmPosition, yaw));
            }
        }
        model.lastOrigin = current.clone();
        model.lastYaw = yaw;
        model.lastPose = pose;
    }

    private static Transformation pixelTransform(float progress) {
        float scale = PIXEL * Math.max(0.0f, Math.min(1.0f, progress));
        return new Transformation(new Vector3f(), new Quaternionf(),
                new Vector3f(scale), new Quaternionf());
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

    private ItemStack itemFor(int argb) {
        int rgb = argb & 0x00FFFFFF;
        return coloredItems.computeIfAbsent(rgb, color -> {
            ItemStack item = new ItemStack(Material.LEATHER_HORSE_ARMOR);
            ItemMeta rawMeta = item.getItemMeta();
            if (!(rawMeta instanceof LeatherArmorMeta meta)) {
                throw new IllegalStateException("Impossible de créer une armure en cuir teintée.");
            }
            meta.setColor(Color.fromRGB((color >>> 16) & 0xFF,
                    (color >>> 8) & 0xFF, color & 0xFF));
            meta.setItemModel(new org.bukkit.NamespacedKey(plugin, "pixel"));
            meta.setHideTooltip(true);
            item.setItemMeta(meta);
            return item;
        }).clone();
    }

    static Vector3f pixelPosition(SkinModelLayout.FacePixel pixel,
                                         SkinModelLayout layout) {
        SkinModelLayout.FaceUv face = pixel.face();
        Dimensions dimensions = dimensions(face.part(), layout.slimArms());
        float inflate = face.inflate();
        // Minecraft inflates the whole cuboid, not just the face normal.
        float halfWidth = dimensions.width / 2.0f + inflate;
        float halfHeight = dimensions.height / 2.0f + inflate;
        float halfDepth = dimensions.depth / 2.0f + inflate;
        float x;
        float y = halfHeight - pixel.localY() - 0.5f;
        float z;
        // The voxel extends half a texel beyond the expanded cuboid surface.
        float offset = 0.5f;

        switch (face.face()) {
            case FRONT -> {
                x = -halfWidth + pixel.localX() + 0.5f;
                z = halfDepth + offset;
            }
            case BACK -> {
                x = halfWidth - pixel.localX() - 0.5f;
                z = -halfDepth - offset;
            }
            case RIGHT -> {
                x = halfWidth + offset;
                z = halfDepth - pixel.localX() - 0.5f;
            }
            case LEFT -> {
                x = -halfWidth - offset;
                z = -halfDepth + pixel.localX() + 0.5f;
            }
            case TOP -> {
                x = -halfWidth + pixel.localX() + 0.5f;
                y = halfHeight + offset;
                z = -halfDepth + pixel.localY() + 0.5f;
            }
            case BOTTOM -> {
                x = -halfWidth + pixel.localX() + 0.5f;
                y = -halfHeight - offset;
                z = halfDepth - pixel.localY() - 0.5f;
            }
            default -> throw new IllegalStateException("Face inconnue : " + face.face());
        }

        float centerX = 0.0f;
        float centerY = 0.0f;
        float centerZ = 0.0f;
        switch (face.part()) {
            case HEAD -> centerY = 1.75f;
            case BODY -> centerY = 1.125f;
            case RIGHT_ARM -> {
                centerX = -(0.25f + dimensions.width / 2.0f * PIXEL);
                centerY = 1.125f;
            }
            case LEFT_ARM -> {
                centerX = 0.25f + dimensions.width / 2.0f * PIXEL;
                centerY = 1.125f;
            }
            case RIGHT_LEG -> {
                centerX = -0.125f;
                centerY = 0.375f;
            }
            case LEFT_LEG -> {
                centerX = 0.125f;
                centerY = 0.375f;
            }
        }

        return new Vector3f(centerX + x * PIXEL, centerY + y * PIXEL,
                centerZ + z * PIXEL);
    }

    private static Dimensions dimensions(SkinModelLayout.Part part, boolean slimArms) {
        return switch (part) {
            case HEAD -> new Dimensions(8, 8, 8);
            case BODY -> new Dimensions(8, 12, 4);
            case RIGHT_ARM, LEFT_ARM -> new Dimensions(slimArms ? 3 : 4, 12, 4);
            case RIGHT_LEG, LEFT_LEG -> new Dimensions(4, 12, 4);
        };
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
                                float trailWeight) { }

    private static final class RenderedModel {
        private final UUID playerId;
        private final List<PixelDisplay> displays;
        private final UUID worldId;
        private Location lastOrigin;
        private float lastYaw;
        private float animationPhase;
        private float activationTicks;
        private float compactBlend;
        private boolean reassembling;
        private Pose lastPose;
        private BukkitTask task;
        private final java.util.Set<UUID> hiddenViewerIds = new java.util.HashSet<>();

        private RenderedModel(UUID playerId, List<PixelDisplay> displays,
                              UUID worldId, Location lastOrigin, float lastYaw) {
            this.playerId = playerId;
            this.displays = List.copyOf(displays);
            this.worldId = worldId;
            this.lastOrigin = lastOrigin;
            this.lastYaw = lastYaw;
        }
    }
}
