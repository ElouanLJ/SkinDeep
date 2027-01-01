/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1304
 *  net.minecraft.class_1308
 *  net.minecraft.class_1309
 *  net.minecraft.class_1321
 *  net.minecraft.class_1454
 *  net.minecraft.class_1510
 *  net.minecraft.class_1548
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1937
 *  net.minecraft.class_3532
 *  net.minecraft.class_4048
 *  net.minecraft.class_4050
 *  net.minecraft.class_9069
 *  net.minecraft.class_9069$class_9070
 *  org.jetbrains.annotations.Nullable
 *  org.slf4j.Logger
 */
package fr.skindeep.client.mob;

import com.mojang.logging.LogUtils;
import fr.skindeep.client.mob.mc26.MimicMirror;
import fr.skindeep.client.swarm.BodyCapture;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.RawQuads;
import fr.skindeep.client.swarm.mc26.ModelDraw;
import fr.skindeep.network.MobForm;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.Hitbox;
import fr.skindeep.power.PowerHitbox;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1321;
import net.minecraft.class_1454;
import net.minecraft.class_1510;
import net.minecraft.class_1548;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_3532;
import net.minecraft.class_4048;
import net.minecraft.class_4050;
import net.minecraft.class_9069;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public final class MobLook {
    private static final Logger LOG = LogUtils.getLogger();
    public final MobForm form;
    public final class_1309 mimic;
    public final BodyFrame frame = new BodyFrame();
    private final BodyCapture capture = new BodyCapture();
    private final RawQuads quads = new RawQuads();
    private boolean texturesLoading;
    private boolean tickBroken;

    private MobLook(MobForm form, class_1309 mimic) {
        this.form = form;
        this.mimic = mimic;
        this.frame.setHeightRange(0.0f, form.height());
    }

    public static boolean canImitate(class_1297 entity) {
        return entity instanceof class_1308 && !(entity instanceof class_1510) && entity.method_5805();
    }

    @Nullable
    public static MobForm describe(class_1309 target, int serial) {
        List data = target.method_5841().method_46357();
        ArrayList<MobForm.Equipment> equipment = new ArrayList<MobForm.Equipment>();
        for (class_1304 slot : class_1304.values()) {
            class_1799 stack = target.method_6118(slot);
            if (stack.method_7960()) continue;
            equipment.add(new MobForm.Equipment(slot, stack.method_7972()));
        }
        MobForm draft = new MobForm(serial, target.method_5864(), data != null ? List.copyOf(data) : List.of(), List.copyOf(equipment), 1.0f, 1.0f, 0.5f);
        MobLook look = MobLook.create(draft, target.method_73183());
        if (look == null) {
            return null;
        }
        class_4048 size = look.mimic.method_18377(class_4050.field_18076);
        float eyeHeight = size.comp_2187();
        return new MobForm(serial, draft.type(), draft.data(), draft.equipment(), class_3532.method_15363((float)Hitbox.width(size), (float)0.1f, (float)16.0f), class_3532.method_15363((float)Hitbox.height(size), (float)0.1f, (float)16.0f), class_3532.method_15363((float)eyeHeight, (float)0.0f, (float)16.0f));
    }

    @Nullable
    public static class_1309 sample(class_1299<?> type, class_1937 level) {
        class_1297 entity;
        try {
            entity = MimicMirror.create(type, level);
        }
        catch (RuntimeException e) {
            LOG.warn("Skin Deep: unable to create a {}", type, (Object)e);
            return null;
        }
        return MobLook.canImitate(entity) ? (class_1309)entity : null;
    }

    @Nullable
    public static MobLook create(MobForm form, class_1937 level) {
        class_1297 entity;
        try {
            entity = MimicMirror.create(form.type(), level);
        }
        catch (RuntimeException e) {
            LOG.warn("Skin Deep: unable to create the mimic of {}", (Object)form, (Object)e);
            return null;
        }
        if (!(entity instanceof class_1309)) {
            return null;
        }
        class_1309 living = (class_1309)entity;
        try {
            if (!form.data().isEmpty()) {
                living.method_5841().method_12779(form.data());
            }
        }
        catch (RuntimeException e) {
            LOG.warn("Skin Deep: unreadable look for {}", (Object)form, (Object)e);
        }
        for (MobForm.Equipment piece : form.equipment()) {
            living.method_5673(piece.slot(), piece.stack().method_7972());
        }
        MobLook.sanitize(living);
        return new MobLook(form, living);
    }

    private static void sanitize(class_1309 mimic) {
        mimic.method_5648(false);
        mimic.method_5834(false);
        mimic.method_33572(false);
        mimic.method_20803(0);
        mimic.method_5728(false);
        mimic.method_5660(false);
        mimic.method_5796(false);
        mimic.method_5880(false);
        mimic.method_18380(class_4050.field_18076);
        mimic.method_18399();
        if (mimic instanceof class_1308) {
            class_1308 mob = (class_1308)mimic;
            mob.method_19540(false);
        }
        if (mimic instanceof class_1321) {
            class_1321 tamable = (class_1321)mimic;
            tamable.method_6179(false);
        }
        mimic.field_5960 = true;
    }

    public void follow(class_1657 player) {
        class_1309 m = this.mimic;
        m.method_22862();
        ++m.field_6012;
        this.place(player);
        m.method_18799(player.method_18798());
        m.method_24830(player.method_24828());
        this.pose(player);
        if (!this.tickBroken) {
            try {
                m.method_5773();
            }
            catch (RuntimeException e) {
                this.tickBroken = true;
                LOG.warn("Skin Deep: the mimic of {} does not support its tick, reduced animation", (Object)this.form, (Object)e);
            }
        }
        if (this.tickBroken) {
            m.method_29242(false);
        }
        this.place(player);
        m.method_24830(player.method_24828());
        m.field_6220 = player.field_6220;
        m.field_6283 = player.field_6283;
        m.field_6259 = player.field_6259;
        m.field_6241 = player.field_6241;
        MimicMirror.copySwing((class_1309)player, m);
        m.field_6235 = player.field_6235;
        m.field_6254 = player.field_6254;
        m.field_6213 = player.field_6213;
        m.method_20803(0);
    }

    private void pose(class_1657 player) {
        PowerState state = PowerHitbox.stateOf(player);
        boolean posed = state != null && state.mobPose();
        class_1309 class_13092 = this.mimic;
        if (class_13092 instanceof class_1454) {
            class_1454 fish = (class_1454)class_13092;
            if (fish.method_6594() != (posed ? 2 : 0)) {
                fish.method_6596(posed ? 2 : 0);
            }
        } else {
            class_13092 = this.mimic;
            if (class_13092 instanceof class_1548) {
                class_1548 creeper = (class_1548)class_13092;
                creeper.method_7005(posed ? 1 : -1);
            } else {
                class_13092 = this.mimic;
                if (class_13092 instanceof class_9069) {
                    class_9069.class_9070 want;
                    class_9069 armadillo = (class_9069)class_13092;
                    class_9069.class_9070 class_90702 = want = posed ? class_9069.class_9070.field_47792 : class_9069.class_9070.field_47790;
                    if (armadillo.method_55718() != want) {
                        armadillo.method_55713(want);
                    }
                }
            }
        }
    }

    private void place(class_1657 player) {
        class_1309 m = this.mimic;
        m.method_5814(player.method_23317(), player.method_23318(), player.method_23321());
        m.field_6014 = player.field_6014;
        m.field_6036 = player.field_6036;
        m.field_5969 = player.field_5969;
        m.field_6038 = player.field_6038;
        m.field_5971 = player.field_5971;
        m.field_5989 = player.field_5989;
        m.field_5982 = player.field_5982;
        m.method_36456(player.method_36454());
        m.field_6004 = player.field_6004;
        m.method_36457(player.method_36455());
    }

    public boolean capture(float partialTick) {
        this.texturesLoading = false;
        if (!this.capture.captureEntity(this.mimic, partialTick, this.quads)) {
            return false;
        }
        if (!this.quads.imagesReady()) {
            this.texturesLoading = true;
            return false;
        }
        this.frame.update(this.quads);
        return this.frame.count > 0 && this.frame.count <= 20000;
    }

    public boolean texturesLoading() {
        return this.texturesLoading;
    }

    public class_1309 mimic() {
        return this.mimic;
    }

    public float shadowRadius() {
        return ModelDraw.shadowRadius((class_1297)this.mimic);
    }
}

