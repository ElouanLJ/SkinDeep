/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_239
 *  net.minecraft.class_243
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_3966
 *  net.minecraft.class_746
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.power;

import fr.skindeep.ability.Abilities;
import fr.skindeep.ability.Ability;
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.client.Hud;
import fr.skindeep.client.KeyBindings;
import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.form.Forms;
import fr.skindeep.client.form.PlayerForm;
import fr.skindeep.client.mob.MobLook;
import fr.skindeep.client.power.BlockCarrier;
import fr.skindeep.client.power.BlockDisguise;
import fr.skindeep.client.power.BoatRide;
import fr.skindeep.client.power.MobActionInput;
import fr.skindeep.client.power.SqueezeTrigger;
import fr.skindeep.client.power.ToolArmInput;
import fr.skindeep.client.power.TransferAim;
import fr.skindeep.client.power.WallCrawler;
import fr.skindeep.client.swarm.MorphPhase;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.network.Disguise;
import fr.skindeep.network.MobForm;
import fr.skindeep.network.PowerState;
import fr.skindeep.network.PowerStatePayload;
import fr.skindeep.network.SkinDeepNetwork;
import fr.skindeep.network.Transfer;
import fr.skindeep.power.ArmTool;
import fr.skindeep.power.MobAction;
import fr.skindeep.power.MobActions;
import fr.skindeep.power.MobTraits;
import fr.skindeep.power.PowerHitbox;
import fr.skindeep.power.SwarmBoat;
import fr.skindeep.power.SwarmSmother;
import fr.skindeep.power.SwarmSqueeze;
import fr.skindeep.power.WallClimb;
import fr.skindeep.power.WaterWalk;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;

public final class LocalPower {
    private static final TransferAim TRANSFER = new TransferAim();
    private static final BlockDisguise DISGUISE = new BlockDisguise();
    private static final WallCrawler CLIMB = new WallCrawler();
    private static final SqueezeTrigger SQUEEZE = new SqueezeTrigger();
    private static final BlockCarrier CARRY = new BlockCarrier();
    private static final MobActionInput MOB_ACTION = new MobActionInput();
    private static final ToolArmInput TOOL_ARM = new ToolArmInput();
    private static boolean swarmForm;
    private static boolean cube;
    @Nullable
    private static MobForm mob;
    private static int mobSourceId;
    @Nullable
    private static class_1299<?> pendingForm;
    private static int pendingFormTicks;
    private static final int PENDING_FORM_TICKS = 100;
    private static int serial;
    private static PowerState lastSent;
    private static boolean shiftWasDown;
    private static int smother;
    private static int smotherTicks;
    private static int holdTarget;
    private static int holdTicks;
    private static int lastHurtTime;
    private static boolean jumpWasDown;
    private static boolean sneakWasDown;
    private static boolean attackWasDown;
    private static boolean useWasDown;

    private LocalPower() {
    }

    public static void tick(class_310 mc) {
        boolean shift;
        class_746 player = mc.field_1724;
        if (player == null) {
            return;
        }
        while (KeyBindings.TOGGLE_FORM.method_1436()) {
            if (player.method_7325()) continue;
            if (smother >= 0) {
                LocalPower.letGo(player);
                continue;
            }
            if (CLIMB.active()) {
                LocalPower.stopClimbing(player);
                continue;
            }
            if (mob != null) {
                LocalPower.leaveMob(player);
                continue;
            }
            if (DISGUISE.active() != null) {
                DISGUISE.stop(player);
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.disguise_off"));
                continue;
            }
            if (swarmForm && cube && !PowerHitbox.hasRoomToUnfold((class_1657)player)) {
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.no_room"));
                continue;
            }
            if (LocalPower.busy(player) || !swarmForm && !ClientAbilities.check(player, Ability.SWARM)) continue;
            swarmForm = !swarmForm;
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)(swarmForm ? "skindeep.msg.on" : "skindeep.msg.off")));
        }
        while (KeyBindings.DISGUISE.method_1436()) {
            if (mob != null) continue;
            if (DISGUISE.active() != null) {
                DISGUISE.stop(player);
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.disguise_off"));
                continue;
            }
            if (!swarmForm || LocalPower.busy(player) || CLIMB.active() || CARRY.busy() || !ClientAbilities.check(player, BlockDisguise.holdsWaterBucket(player) ? Ability.WATER_SOURCE : Ability.BLOCK)) continue;
            Hud.actionBar((class_1657)player, DISGUISE.tryStart(player));
        }
        while (KeyBindings.TRANSFER.method_1436()) {
            if (player.method_7325() || !TRANSFER.aiming() && !TRANSFER.traveling() && swarmForm && !ClientAbilities.check(player, Ability.TRANSFER)) continue;
            TRANSFER.press(player, LocalPower.readyToTransfer(player));
        }
        while (KeyBindings.CARRY.method_1436()) {
            if (player.method_7325() || !CARRY.busy() && !Abilities.allows((class_1657)player, Ability.CARRY_WATER) && !ClientAbilities.check(player, Ability.CARRY_BLOCK)) continue;
            CARRY.press(player, LocalPower.readyToCarry(player));
        }
        while (KeyBindings.CLIMB.method_1436()) {
            if (player.method_7325()) continue;
            if (CLIMB.active()) {
                LocalPower.stopClimbing(player);
                continue;
            }
            if (swarmForm && !ClientAbilities.check(player, Ability.CLIMB)) continue;
            if (!LocalPower.readyToClimb(player)) {
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.climb_needs_swarm"));
                continue;
            }
            if (!SkinDeepNetwork.serverHasMod()) {
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.climb_no_server"));
                continue;
            }
            CLIMB.start(player);
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.climb_on"));
        }
        while (KeyBindings.TOOL_ARM.method_1436()) {
            if (player.method_7325()) continue;
            TOOL_ARM.press(player, swarmForm);
        }
        SwarmSqueeze.Squeeze squeeze = SQUEEZE.tick(mc, player, !TRANSFER.traveling() && !TRANSFER.aiming() && LocalPower.readyToTransfer(player) && !WaterWalk.isSeated((class_1657)player) && !CLIMB.active() && SkinDeepNetwork.serverHasMod() && Abilities.allows((class_1657)player, Ability.SQUEEZE));
        if (squeeze != null) {
            TRANSFER.squeeze(squeeze);
        }
        if ((shift = mc.field_1690.field_1832.method_1434()) && !shiftWasDown && swarmForm && (WaterWalk.isSeated((class_1657)player) || SwarmBoat.rides((class_1657)player)) && !LocalPower.busy(player)) {
            swarmForm = false;
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.off"));
        }
        shiftWasDown = shift;
        if (player.method_7325() || !player.method_5805()) {
            swarmForm = false;
            mob = null;
            mobSourceId = -1;
            TRANSFER.cancel();
            DISGUISE.stop(player);
            CLIMB.stop(player);
            if (smother >= 0) {
                LocalPower.letGo(player);
            }
        }
        LocalPower.dropLostAbilities(player);
        LocalPower.tickPendingForm(player);
        CARRY.tick(player, LocalPower.readyToCarry(player), swarmForm);
        if (!swarmForm) {
            CLIMB.stop(player);
        }
        TRANSFER.tick(player, TRANSFER.traveling() || LocalPower.readyToTransfer(player));
        if (LocalPower.blownApart()) {
            player.method_18800(0.0, Math.min(0.0, player.method_18798().field_1351), 0.0);
        }
        LocalPower.interruptAscension(mc, player);
        if (LocalPower.ascending()) {
            player.method_18800(0.0, Math.min(0.0, player.method_18798().field_1351), 0.0);
        }
        DISGUISE.lock(player);
        CLIMB.tick(player, mc.field_1690);
        LocalPower.tickSmother(mc, player);
        cube = swarmForm && mob == null && !TRANSFER.traveling() && !CLIMB.active() && smother < 0 && (player.method_5715() && Abilities.allows((class_1657)player, Ability.CUBE) || DISGUISE.active() != null || cube && !PowerHitbox.hasRoomToUnfold((class_1657)player));
        boolean boat = BoatRide.wanted(player, swarmForm && !cube && mob == null && DISGUISE.active() == null && TRANSFER.active() == null && !CLIMB.active() && smother < 0);
        MOB_ACTION.tick(mc, player, swarmForm ? mob : null);
        ArmTool arm = TOOL_ARM.tick(mc, player, LocalPower.readyForToolArm(player, boat));
        PowerState state = new PowerState(swarmForm, TRANSFER.active(), cube, DISGUISE.active(), mob, boat, CLIMB.active(), CARRY.active(), smother, mob != null && MOB_ACTION.pose(), arm);
        Forms.setWanted(player.method_5628(), state);
        if (!state.equals(lastSent)) {
            LocalPower.send(mc, state);
        }
    }

    public static boolean tryImitate(class_310 mc, class_1297 target) {
        class_746 player = mc.field_1724;
        if (player == null || !swarmForm || CLIMB.active() || player.method_7325() || !MobLook.canImitate(target)) {
            return false;
        }
        if (smother >= 0) {
            return true;
        }
        if (!Abilities.allows((class_1657)player, Ability.MOB)) {
            return false;
        }
        if (target.method_5628() == mobSourceId) {
            return true;
        }
        pendingForm = null;
        LocalPower.imitate(player, (class_1309)target, target.method_5628());
        return true;
    }

    public static void requestForm(class_746 player, @Nullable class_1299<?> type) {
        pendingForm = null;
        if (player.method_7325()) {
            return;
        }
        if (smother >= 0) {
            LocalPower.letGo(player);
        }
        if (type == null) {
            if (mob != null) {
                LocalPower.leaveMob(player);
            } else if (!swarmForm && ClientAbilities.check(player, Ability.SWARM) && !LocalPower.busy(player)) {
                swarmForm = true;
                Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.on"));
            }
            return;
        }
        if (mob != null && mob.type() == type) {
            return;
        }
        if (!ClientAbilities.check(player, Ability.MOB)) {
            return;
        }
        if (!ClientAbilities.mayImitate((class_1657)player, type)) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43469((String)"skindeep.msg.mob_unknown", (Object[])new Object[]{type.method_5897()}));
            return;
        }
        if (!swarmForm) {
            if (!ClientAbilities.check(player, Ability.SWARM)) {
                return;
            }
            swarmForm = true;
        }
        if (CLIMB.active()) {
            LocalPower.stopClimbing(player);
        }
        if (DISGUISE.active() != null) {
            DISGUISE.stop(player);
        }
        pendingForm = type;
        pendingFormTicks = 100;
    }

    private static void tickPendingForm(class_746 player) {
        if (pendingForm == null) {
            return;
        }
        if (--pendingFormTicks < 0 || !swarmForm) {
            pendingForm = null;
            return;
        }
        if (CLIMB.active() || player.method_5715()) {
            return;
        }
        class_1309 sample = MobLook.sample(pendingForm, player.method_73183());
        if (sample == null) {
            pendingForm = null;
            return;
        }
        if (LocalPower.imitate(player, sample, -1)) {
            pendingForm = null;
        }
    }

    @Nullable
    public static class_1299<?> pendingForm() {
        return pendingForm;
    }

    private static boolean imitate(class_746 player, class_1309 target, int sourceId) {
        MobForm form;
        if (LocalPower.busy(player)) {
            return false;
        }
        PlayerForm current = Forms.get(player.method_5628());
        if (current == null || current.phase() != MorphPhase.SWARM) {
            return false;
        }
        if (TRANSFER.traveling() || DISGUISE.active() != null || CARRY.busy()) {
            return false;
        }
        if (cube) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.mob_stand_up"));
            return true;
        }
        if (!ClientAbilities.mayImitate((class_1657)player, target.method_5864())) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43469((String)"skindeep.msg.mob_unknown", (Object[])new Object[]{target.method_5864().method_5897()}));
            return true;
        }
        if ((form = MobLook.describe(target, ++serial)) == null) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.mob_unusable"));
            return true;
        }
        if (!PowerHitbox.fits((class_1657)player, form.hitbox())) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.mob_no_room"));
            return true;
        }
        MobLook look = MobLook.create(form, player.method_73183());
        if (look == null) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.mob_unusable"));
            return true;
        }
        look.follow((class_1657)player);
        if (!look.capture(1.0f) && !look.texturesLoading()) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)(look.frame.count > 20000 ? "skindeep.msg.mob_too_detailed" : "skindeep.msg.mob_unusable")));
            return true;
        }
        mob = form;
        mobSourceId = sourceId;
        Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43469((String)"skindeep.msg.mob_on", (Object[])new Object[]{target.method_5864().method_5897()}).method_10852(LocalPower.powersHint(player, form)));
        return true;
    }

    private static class_2561 powersHint(class_746 player, MobForm form) {
        if (!SkinDeepNetwork.serverHasMod()) {
            return class_2561.method_43473();
        }
        MobTraits traits = MobTraits.of(form.type(), player.method_73183());
        MobAction action = MobAction.of(form, player.method_73183());
        if (action != null && action != MobAction.TELEPORT && Abilities.allows((class_1657)player, Ability.MOB_SPECIAL)) {
            return class_2561.method_43469((String)"skindeep.msg.mob_hint_action", (Object[])new Object[]{class_2561.method_43471((String)("skindeep.mob_action." + action.id()))});
        }
        String hint = traits.teleports() && Abilities.allows((class_1657)player, Ability.MOB_SPECIAL) ? "skindeep.msg.mob_hint_teleport" : (traits.flies() && Abilities.allows((class_1657)player, Ability.MOB_FLIGHT) && !player.method_31549().field_7478 ? "skindeep.msg.mob_hint_fly" : (traits.climbs() && Abilities.allows((class_1657)player, Ability.MOB_CLIMB) ? "skindeep.msg.mob_hint_climb" : null));
        return hint != null ? class_2561.method_43471((String)hint) : class_2561.method_43473();
    }

    public static boolean tryMobPower(class_310 mc) {
        class_746 player = mc.field_1724;
        if (player == null || mob == null || !player.method_6047().method_7960() || !SkinDeepNetwork.serverHasMod()) {
            return false;
        }
        if (MobActions.allowed((class_1657)player) == null) {
            return false;
        }
        PlayerForm form = Forms.get(player.method_5628());
        if (LocalPower.busy(player) || form == null || !form.isMobSolid()) {
            return true;
        }
        return MOB_ACTION.tryUse(player);
    }

    public static void onExplosion(class_310 mc, class_243 at) {
        if (mc.field_1724 != null && mob != null && MOB_ACTION.exploded(mc.field_1724, at)) {
            mob = null;
            mobSourceId = -1;
        }
    }

    public static boolean ramming() {
        return MOB_ACTION.ramming();
    }

    public static boolean tryBoatFromWater(class_310 mc) {
        class_746 player = mc.field_1724;
        if (player == null || swarmForm || player.method_7325() || !player.method_5715() || !player.method_5799()) {
            return false;
        }
        if (!Abilities.allows((class_1657)player, Ability.BOAT)) {
            return false;
        }
        if (LocalPower.busy(player)) {
            return true;
        }
        swarmForm = true;
        Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.on"));
        return true;
    }

    private static void tickSmother(class_310 mc, class_746 player) {
        boolean newHurt = player.field_6235 > lastHurtTime;
        lastHurtTime = player.field_6235;
        if (smother >= 0) {
            class_1297 entity;
            class_1309 target;
            if (++smotherTicks <= 10) {
                newHurt = false;
            }
            class_1309 class_13092 = target = SwarmSmother.canSmother(entity = player.method_73183().method_8469(smother)) ? (class_1309)entity : null;
            if (target == null || !swarmForm || newHurt || !SwarmSmother.holds((class_1657)player, target) || !Abilities.allows((class_1657)player, Ability.SMOTHER)) {
                LocalPower.letGo(player);
                return;
            }
            class_243 move = target.method_73189().method_1020(player.method_73189());
            double length = move.method_1033();
            if (length > 0.6) {
                move = move.method_1021(0.6 / length);
            }
            player.method_5875(true);
            player.method_38785();
            player.method_18799(move);
            return;
        }
        if (!mc.field_1690.field_1886.method_1434()) {
            holdTarget = -1;
            holdTicks = 0;
            return;
        }
        if (holdTarget == -1) {
            class_1297 aimed;
            class_239 class_2392 = mc.field_1765;
            if (class_2392 instanceof class_3966) {
                class_3966 hit = (class_3966)class_2392;
                v1 = hit.method_17782();
            } else {
                v1 = aimed = null;
            }
            if (!SwarmSmother.canSmother(aimed)) {
                return;
            }
            holdTarget = aimed.method_5628();
            holdTicks = 0;
        }
        if (holdTarget < 0) {
            return;
        }
        class_1297 held = player.method_73183().method_8469(holdTarget);
        if (!SwarmSmother.canSmother(held) || held.method_73189().method_1025(player.method_73189()) > 36.0) {
            holdTarget = -2;
            return;
        }
        if (++holdTicks < 10) {
            return;
        }
        holdTarget = -2;
        if (!(LocalPower.readyToTransfer(player) && SkinDeepNetwork.serverHasMod() && ClientAbilities.check(player, Ability.SMOTHER))) {
            return;
        }
        smother = held.method_5628();
        smotherTicks = 0;
        Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43469((String)"skindeep.msg.smother_on", (Object[])new Object[]{held.method_5864().method_5897()}));
    }

    private static void letGo(class_746 player) {
        smother = -1;
        player.method_5875(false);
        if (!PowerHitbox.hasRoomToUnfold((class_1657)player)) {
            cube = true;
        }
        Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.smother_off"));
    }

    public static boolean letGoOnAttack(class_310 mc) {
        if (mc.field_1724 == null || smother < 0) {
            return false;
        }
        LocalPower.letGo(mc.field_1724);
        return true;
    }

    public static void onAttack(class_310 mc) {
        if (mc.field_1724 == null) {
            return;
        }
        ArmTool arm = TOOL_ARM.strike(mc, mc.field_1724);
        if (arm == lastSent.arm()) {
            return;
        }
        PowerState state = lastSent.withArm(arm);
        Forms.setWanted(mc.field_1724.method_5628(), state);
        LocalPower.send(mc, state);
    }

    public static int smothering() {
        return smother;
    }

    public static boolean cancelTransferAim() {
        return TRANSFER.cancelAim();
    }

    public static boolean useCarry(class_310 mc) {
        return mc.field_1724 != null && CARRY.use(mc.field_1724);
    }

    public static boolean cancelCarry(class_310 mc) {
        return mc.field_1724 != null && CARRY.cancel(mc.field_1724);
    }

    public static boolean onWheel(class_310 mc, int notches) {
        return mc.field_1724 != null && CARRY.wheel(mc.field_1724, notches);
    }

    @Nullable
    public static BlockCarrier.Preview carryPreview(class_310 mc) {
        return mc.field_1724 != null ? CARRY.preview(mc.field_1724) : null;
    }

    @Nullable
    public static class_243 transferPreview(class_310 mc, float partialTick) {
        return mc.field_1724 != null ? TRANSFER.preview(mc.field_1724, partialTick) : null;
    }

    private static void dropLostAbilities(class_746 player) {
        Disguise disguise;
        AbilitySet abilities = Abilities.of((class_1657)player);
        if (swarmForm && !abilities.usable(Ability.SWARM)) {
            swarmForm = false;
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43469((String)"skindeep.msg.ability_unavailable", (Object[])new Object[]{class_2561.method_43471((String)Ability.SWARM.nameKey())}));
        }
        if (!(mob == null || swarmForm && abilities.usable(Ability.MOB) && ClientAbilities.mayImitate((class_1657)player, mob.type()))) {
            mob = null;
            mobSourceId = -1;
        }
        if (!((disguise = DISGUISE.active()) == null || swarmForm && abilities.usable(disguise.isFluid() ? Ability.WATER_SOURCE : Ability.BLOCK))) {
            DISGUISE.stop(player);
        }
        if (CLIMB.active() && !abilities.usable(Ability.CLIMB)) {
            CLIMB.stop(player);
        }
        CARRY.dropIfLost(player, abilities);
        Transfer transfer = TRANSFER.active();
        if (!(!TRANSFER.aiming() && transfer == null || swarmForm && abilities.usable(transfer != null && transfer.passage() != null ? Ability.SQUEEZE : Ability.TRANSFER))) {
            TRANSFER.cancel();
        }
    }

    private static boolean readyToTransfer(class_746 player) {
        return LocalPower.plainSwarm(player) && !LocalPower.busy(player);
    }

    private static boolean plainSwarm(class_746 player) {
        PlayerForm form = Forms.get(player.method_5628());
        return swarmForm && !cube && mob == null && DISGUISE.active() == null && !CLIMB.active() && !player.method_5765() && !CARRY.busy() && form != null && form.phase() == MorphPhase.SWARM;
    }

    private static boolean readyToCarry(class_746 player) {
        PlayerForm form = Forms.get(player.method_5628());
        return swarmForm && !cube && mob == null && DISGUISE.active() == null && !CLIMB.active() && TRANSFER.active() == null && !TRANSFER.aiming() && form != null && form.phase() == MorphPhase.SWARM && !LocalPower.busy(player);
    }

    private static boolean readyForToolArm(class_746 player, boolean boat) {
        return LocalPower.plainSwarm(player) && (!LocalPower.busy(player) || LocalPower.changingEquipment(player)) && !boat && TRANSFER.active() == null && !TRANSFER.aiming() && !WaterWalk.isSeated((class_1657)player) && Abilities.allows((class_1657)player, Ability.TOOL_ARM);
    }

    private static boolean changingEquipment(class_746 player) {
        PlayerForm form = Forms.get(player.method_5628());
        Swarm swarm = form != null ? form.swarm() : null;
        return smother < 0 && swarm != null && swarm.shift != null && swarm.shift.isEquipment();
    }

    private static boolean readyToClimb(class_746 player) {
        PlayerForm form = Forms.get(player.method_5628());
        return swarmForm && mob == null && DISGUISE.active() == null && TRANSFER.active() == null && !TRANSFER.aiming() && !CARRY.busy() && !player.method_5765() && !WaterWalk.isSeated((class_1657)player) && form != null && form.phase() == MorphPhase.SWARM && !LocalPower.busy(player);
    }

    private static void stopClimbing(class_746 player) {
        class_243 spot = WallClimb.standingSpot((class_1657)player);
        if (spot == null) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.no_room"));
            return;
        }
        if (!spot.equals((Object)player.method_73189())) {
            player.method_33574(spot);
        }
        CLIMB.stop(player);
        Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.climb_off"));
    }

    private static void leaveMob(class_746 player) {
        if (LocalPower.busy(player)) {
            return;
        }
        if (!PowerHitbox.hasRoomToUnfold((class_1657)player)) {
            Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.no_room"));
            return;
        }
        mob = null;
        mobSourceId = -1;
        Hud.actionBar((class_1657)player, (class_2561)class_2561.method_43471((String)"skindeep.msg.on"));
    }

    private static boolean busy(class_746 player) {
        PlayerForm form = Forms.get(player.method_5628());
        return smother >= 0 || form != null && form.mobBusy();
    }

    public static boolean inputFrozen() {
        return DISGUISE.active() != null || TRANSFER.traveling() || CLIMB.active() || smother >= 0 || LocalPower.blownApart() || LocalPower.ascending();
    }

    public static boolean ascending() {
        class_746 player = class_310.method_1551().field_1724;
        PlayerForm form = player != null ? Forms.get(player.method_5628()) : null;
        return form != null && form.ascension().holdsPlayer();
    }

    private static void interruptAscension(class_310 mc, class_746 player) {
        boolean jump = mc.field_1690.field_1903.method_1434();
        boolean sneak = mc.field_1690.field_1832.method_1434();
        boolean attack = mc.field_1690.field_1886.method_1434();
        boolean use = mc.field_1690.field_1904.method_1434();
        boolean moving = mc.field_1690.field_1894.method_1434() || mc.field_1690.field_1881.method_1434() || mc.field_1690.field_1913.method_1434() || mc.field_1690.field_1849.method_1434();
        boolean pressed = jump && !jumpWasDown || sneak && !sneakWasDown || attack && !attackWasDown || use && !useWasDown;
        jumpWasDown = jump;
        sneakWasDown = sneak;
        attackWasDown = attack;
        useWasDown = use;
        PlayerForm form = Forms.get(player.method_5628());
        if (form != null && form.ascension().holdsPlayer() && (moving || pressed)) {
            form.ascension().interrupt();
        }
    }

    public static boolean blownApart() {
        class_746 player = class_310.method_1551().field_1724;
        PlayerForm form = player != null ? Forms.get(player.method_5628()) : null;
        return form != null && form.blownApart();
    }

    public static boolean climbing() {
        return CLIMB.active();
    }

    public static void reset() {
        swarmForm = false;
        cube = false;
        mob = null;
        mobSourceId = -1;
        smother = -1;
        holdTarget = -1;
        TRANSFER.cancel();
        DISGUISE.forget();
        CLIMB.forget();
        CARRY.reset();
        TOOL_ARM.reset();
        lastSent = PowerState.HUMAN;
    }

    private static void send(class_310 mc, PowerState state) {
        if (mc.method_1562() == null) {
            return;
        }
        SkinDeepNetwork.sendToServer(new PowerStatePayload(state));
        lastSent = state;
    }

    static {
        mobSourceId = -1;
        lastSent = PowerState.HUMAN;
        smother = -1;
        holdTarget = -1;
    }
}

