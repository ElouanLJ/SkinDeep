/*
 * Decompiled with CFR 0.152.
 */
package fr.skindeep.power;

public enum ArmTool {
    OFF,
    FIST,
    PICKAXE,
    AXE,
    SHOVEL,
    HOE,
    SWORD;

    private static final ArmTool[] VALUES;

    public boolean isTool() {
        return this.ordinal() > FIST.ordinal();
    }

    public static ArmTool byOrdinal(int ordinal) {
        return ordinal >= 0 && ordinal < VALUES.length ? VALUES[ordinal] : OFF;
    }

    static {
        VALUES = ArmTool.values();
    }
}

