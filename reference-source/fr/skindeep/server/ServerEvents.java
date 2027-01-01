/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_2168
 *  net.minecraft.class_3222
 */
package fr.skindeep.server;

import com.mojang.brigadier.CommandDispatcher;
import fr.skindeep.power.BlockLift;
import fr.skindeep.power.BuildGuard;
import fr.skindeep.power.SwarmBoat;
import fr.skindeep.server.PlayerAbilities;
import fr.skindeep.server.ServerPowerStates;
import fr.skindeep.server.SkinDeepCommand;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2168;
import net.minecraft.class_3222;

public final class ServerEvents {
    private ServerEvents() {
    }

    public static void onStartTracking(class_3222 watcher, class_1297 target) {
        if (target instanceof class_3222) {
            class_3222 player = (class_3222)target;
            PlayerAbilities.onStartTracking(watcher, player);
            ServerPowerStates.onStartTracking(watcher, player);
        }
    }

    public static void setBuildEvents(BuildGuard.LoaderEvents events) {
        BuildGuard.setLoaderEvents(events);
    }

    public static void registerCommands(CommandDispatcher<class_2168> dispatcher) {
        SkinDeepCommand.register(dispatcher);
    }

    public static void onLoggedOut(class_3222 player) {
        SwarmBoat.onLogout((class_1657)player);
        BlockLift.onLogout(player);
        ServerPowerStates.onLoggedOut(player);
        PlayerAbilities.onLoggedOut(player);
    }
}

