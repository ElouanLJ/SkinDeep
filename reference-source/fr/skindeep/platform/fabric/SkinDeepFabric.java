/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.brigadier.CommandDispatcher
 *  net.fabricmc.api.ModInitializer
 *  net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
 *  net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents
 *  net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents$Before
 *  net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents
 *  net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents
 *  net.minecraft.class_1657
 *  net.minecraft.class_1937
 *  net.minecraft.class_2168
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_3222
 */
package fr.skindeep.platform.fabric;

import com.mojang.brigadier.CommandDispatcher;
import fr.skindeep.platform.fabric.FabricNetwork;
import fr.skindeep.power.BuildGuard;
import fr.skindeep.server.ServerEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2168;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3222;

public final class SkinDeepFabric
implements ModInitializer {
    public void onInitialize() {
        FabricNetwork.register();
        EntityTrackingEvents.START_TRACKING.register((target, watcher) -> ServerEvents.onStartTracking(watcher, target));
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ServerEvents.registerCommands((CommandDispatcher<class_2168>)dispatcher));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> ServerEvents.onLoggedOut(handler.field_14140));
        ServerEvents.setBuildEvents(new BuildEvents());
    }

    private static final class BuildEvents
    implements BuildGuard.LoaderEvents {
        private BuildEvents() {
        }

        @Override
        public boolean mayBreak(class_3222 player, class_2338 pos, class_2680 state) {
            return ((PlayerBlockBreakEvents.Before)PlayerBlockBreakEvents.BEFORE.invoker()).beforeBlockBreak((class_1937)player.method_51469(), (class_1657)player, pos, state, null);
        }

        @Override
        public boolean placed(class_3222 player, class_2338 pos, class_2680 placed) {
            return this.mayBreak(player, pos, placed);
        }
    }
}

