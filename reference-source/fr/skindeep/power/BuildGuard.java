/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_3222
 */
package fr.skindeep.power;

import net.minecraft.class_1297;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3222;

public final class BuildGuard {
    private static LoaderEvents events = new LoaderEvents(){

        @Override
        public boolean mayBreak(class_3222 player, class_2338 pos, class_2680 state) {
            return true;
        }

        @Override
        public boolean placed(class_3222 player, class_2338 pos, class_2680 placed) {
            return true;
        }
    };

    private BuildGuard() {
    }

    public static void setLoaderEvents(LoaderEvents loaderEvents) {
        events = loaderEvents;
    }

    public static boolean mayAct(class_3222 player, class_2338 pos) {
        return !player.method_7325() && player.method_7294() && player.method_51469().method_8505((class_1297)player, pos);
    }

    public static boolean mayTake(class_3222 player, class_2338 pos, class_2680 state) {
        return BuildGuard.mayAct(player, pos) && events.mayBreak(player, pos, state);
    }

    public static boolean mayPut(class_3222 player, class_2338 pos) {
        return BuildGuard.mayAct(player, pos);
    }

    public static boolean keepPlaced(class_3222 player, class_2338 pos, class_2680 placed) {
        return events.placed(player, pos, placed);
    }

    public static interface LoaderEvents {
        public boolean mayBreak(class_3222 var1, class_2338 var2, class_2680 var3);

        public boolean placed(class_3222 var1, class_2338 var2, class_2680 var3);
    }
}

