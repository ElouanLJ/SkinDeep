package fr.skindepth.skin;

import org.bukkit.Color;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.ArrayList;
import java.util.List;

/** Builds a separate voxel shell for each equipped armor piece. */
public final class ArmorVoxelGeometry {
    private ArmorVoxelGeometry() { }

    public static List<SkinVoxelGeometry.Voxel> fromInventory(PlayerInventory inventory) {
        List<SkinVoxelGeometry.Voxel> voxels = new ArrayList<>();
        addHelmet(voxels, inventory.getHelmet());
        addChestplate(voxels, inventory.getChestplate());
        addLeggings(voxels, inventory.getLeggings());
        addBoots(voxels, inventory.getBoots());
        return List.copyOf(voxels);
    }

    private static void addHelmet(List<SkinVoxelGeometry.Voxel> out, ItemStack item) {
        if (empty(item)) return;
        addShell(out, SkinModelLayout.Part.HEAD, 9, 9, 9,
                0.0f, 1.75f, 0.0f, color(item));
    }

    private static void addChestplate(List<SkinVoxelGeometry.Voxel> out, ItemStack item) {
        if (empty(item)) return;
        int color = color(item);
        addShell(out, SkinModelLayout.Part.BODY, 9, 13, 5,
                0.0f, 1.125f, 0.0f, color);
        addShell(out, SkinModelLayout.Part.RIGHT_ARM, 4, 4, 5,
                -0.25f, 1.375f, 0.0f, color);
        addShell(out, SkinModelLayout.Part.LEFT_ARM, 4, 4, 5,
                0.25f, 1.375f, 0.0f, color);
    }

    private static void addLeggings(List<SkinVoxelGeometry.Voxel> out, ItemStack item) {
        if (empty(item)) return;
        int color = color(item);
        addShell(out, SkinModelLayout.Part.BODY, 9, 6, 5,
                0.0f, 0.9375f, 0.0f, color);
        addShell(out, SkinModelLayout.Part.RIGHT_LEG, 4, 6, 5,
                -0.125f, 0.5625f, 0.0f, color);
        addShell(out, SkinModelLayout.Part.LEFT_LEG, 4, 6, 5,
                0.125f, 0.5625f, 0.0f, color);
    }

    private static void addBoots(List<SkinVoxelGeometry.Voxel> out, ItemStack item) {
        if (empty(item)) return;
        int color = color(item);
        addShell(out, SkinModelLayout.Part.RIGHT_LEG, 4, 4, 5,
                -0.125f, 0.125f, 0.0f, color);
        addShell(out, SkinModelLayout.Part.LEFT_LEG, 4, 4, 5,
                0.125f, 0.125f, 0.0f, color);
    }

    private static void addShell(List<SkinVoxelGeometry.Voxel> out,
                                 SkinModelLayout.Part part,
                                 int width, int height, int depth,
                                 float centerX, float centerY, float centerZ,
                                 int argb) {
        for (int y = 0; y < height; y++) {
            for (int z = 0; z < depth; z++) {
                for (int x = 0; x < width; x++) {
                    if (x != 0 && x != width - 1
                            && y != 0 && y != height - 1
                            && z != 0 && z != depth - 1) continue;
                    float localX = centerX + (x - width / 2.0f + 0.5f) / 16.0f;
                    float localY = centerY + (height / 2.0f - y - 0.5f) / 16.0f;
                    float localZ = centerZ + (z - depth / 2.0f + 0.5f) / 16.0f;
                    out.add(new SkinVoxelGeometry.Voxel(part, localX, localY, localZ, argb));
                }
            }
        }
    }

    private static boolean empty(ItemStack item) {
        return item == null || item.getType().isAir();
    }

    private static int color(ItemStack item) {
        if (item.getItemMeta() instanceof LeatherArmorMeta leather) {
            Color dye = leather.getColor();
            return 0xFF000000 | (dye.getRed() << 16) | (dye.getGreen() << 8) | dye.getBlue();
        }

        String type = item.getType().name();
        int rgb;
        if (type.startsWith("NETHERITE_")) rgb = 0x49434A;
        else if (type.startsWith("DIAMOND_")) rgb = 0x55D6C7;
        else if (type.startsWith("GOLDEN_")) rgb = 0xF5C84B;
        else if (type.startsWith("IRON_")) rgb = 0xD5D9DA;
        else if (type.startsWith("CHAINMAIL_")) rgb = 0x929B9D;
        else if (type.startsWith("TURTLE_")) rgb = 0x638C58;
        else rgb = 0xA8A8A8;
        return 0xFF000000 | rgb;
    }
}
