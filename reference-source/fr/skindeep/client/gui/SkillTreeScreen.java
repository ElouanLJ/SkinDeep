/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_124
 *  net.minecraft.class_156
 *  net.minecraft.class_1657
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_3414
 *  net.minecraft.class_3417
 *  net.minecraft.class_3532
 *  net.minecraft.class_437
 *  net.minecraft.class_5250
 *  net.minecraft.class_5348
 *  net.minecraft.class_5481
 *  net.minecraft.class_742
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.gui;

import fr.skindeep.ability.Ability;
import fr.skindeep.ability.SkillTree;
import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.gui.Canvas;
import fr.skindeep.client.gui.SkillIcons;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_124;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_437;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_5481;
import net.minecraft.class_742;
import org.jetbrains.annotations.Nullable;

public final class SkillTreeScreen
extends class_437 {
    static final int BLACK = -16777216;
    static final int PANEL = -15263970;
    static final int PANEL_LIGHT = -11776930;
    static final int PANEL_DARK = -16250869;
    static final int TAB_IDLE = -15790316;
    static final int SEPARATOR = -14013898;
    static final int TEXT = -1513236;
    static final int TEXT_DIM = -6908252;
    static final int GOLD = -12454;
    static final int XP_GREEN = -8323296;
    static final int RED = -40864;
    static final int ORANGE = -21948;
    private static final int NODE = 22;
    private static final int TAB_W = 26;
    private static final int TAB_H = 24;
    private static final int HEADER = 20;
    private static final int FOOTER = 20;
    static final int CELL = 6;
    private static final Map<SkillTree.Branch, Map<Ability, float[]>> LAYOUT = new EnumMap<SkillTree.Branch, Map<Ability, float[]>>(SkillTree.Branch.class);
    private static SkillTree.Branch lastBranch;
    @Nullable
    private final class_437 parent;
    private SkillTree.Branch branch = lastBranch;
    private final Map<Ability, int[]> positions = new LinkedHashMap<Ability, int[]>();
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;
    private int areaX;
    private int areaY;
    private int areaW;
    private int areaH;
    private int columnStep;
    private int levelX;
    private int levelY;
    @Nullable
    private Ability hovered;
    @Nullable
    private SkillTree.Branch hoveredTab;
    @Nullable
    private Ability selected;
    @Nullable
    private Ability holding;
    private float hold;
    @Nullable
    private Ability draining;
    private float drain;
    @Nullable
    private Ability pending;
    private long pendingSince;
    private int pendingVersion;
    @Nullable
    private Ability flashed;
    private float flash;
    @Nullable
    private Ability shaken;
    private float shake;
    @Nullable
    private Ability ringed;
    private float ring = 1.0f;
    private float soundTimer;
    private float orbTimer;
    private final List<Bit> bits = new ArrayList<Bit>();
    private final Random random = new Random();
    private long lastFrame;
    private float time;
    @Nullable
    private Ability forcedHover;

    private static void place(SkillTree.Branch branch, Ability skill, float column, float row) {
        LAYOUT.computeIfAbsent(branch, b -> new LinkedHashMap()).put(skill, new float[]{column, row});
    }

    public SkillTreeScreen(@Nullable class_437 parent) {
        super((class_2561)class_2561.method_43471((String)"skindeep.skills.title"));
        this.parent = parent;
    }

    protected void method_25426() {
        this.panelW = Math.min(this.field_22789 - 16, 340);
        this.panelH = Math.min(this.field_22790 - 24 - 12, 232);
        this.panelX = (this.field_22789 - this.panelW) / 2;
        this.panelY = (this.field_22790 - this.panelH) / 2 + 12;
        this.areaX = this.panelX + 6;
        this.areaY = this.panelY + 20 + 2;
        this.areaW = this.panelW - 12;
        this.areaH = this.panelH - 20 - 20 - 6;
        this.layOut();
    }

    private void layOut() {
        this.positions.clear();
        Map<Ability, float[]> grid = LAYOUT.get((Object)this.branch);
        float columns = 0.0f;
        float rows = 0.0f;
        for (float[] at : grid.values()) {
            columns = Math.max(columns, at[0]);
            rows = Math.max(rows, at[1]);
        }
        this.columnStep = columns == 0.0f ? 0 : class_3532.method_15340((int)((int)((float)(this.areaW - 24 - 22) / columns)), (int)44, (int)80);
        int rowStep = rows == 0.0f ? 0 : class_3532.method_15340((int)((int)((float)(this.areaH - 8 - 22) / rows)), (int)28, (int)36);
        int treeW = (int)(columns * (float)this.columnStep) + 22;
        int treeH = (int)(rows * (float)rowStep) + 22;
        int x0 = this.areaX + (this.areaW - treeW) / 2;
        int y0 = this.areaY + (this.areaH - treeH) / 2;
        for (Map.Entry<Ability, float[]> entry : grid.entrySet()) {
            float[] at = entry.getValue();
            this.positions.put(entry.getKey(), new int[]{x0 + Math.round(at[0] * (float)this.columnStep), y0 + Math.round(at[1] * (float)rowStep)});
        }
    }

    private void show(SkillTree.Branch newBranch) {
        if (newBranch == this.branch) {
            return;
        }
        this.branch = newBranch;
        lastBranch = newBranch;
        this.holding = null;
        this.draining = null;
        this.selected = null;
        this.layOut();
        this.sound(class_3417.field_17481, 1.0f, 0.8f);
    }

    private Set<Ability> owned() {
        EnumSet<Ability> owned = EnumSet.noneOf(Ability.class);
        owned.addAll(ClientAbilities.owned());
        if (this.pending != null) {
            owned.add(this.pending);
        }
        return owned;
    }

    private int level() {
        return this.field_22787.field_1724 != null ? this.field_22787.field_1724.field_7520 : 0;
    }

    private State state(Ability skill, Set<Ability> owned) {
        if (owned.contains((Object)skill)) {
            return State.OWNED;
        }
        if (!ClientAbilities.allowedByRules(skill)) {
            return State.DISABLED;
        }
        if (SkillTree.missing(skill, owned) != null) {
            return State.LOCKED;
        }
        return SkillTree.cost(skill, owned) <= this.level() ? State.BUYABLE : State.TOO_EXPENSIVE;
    }

    private boolean buying() {
        return ClientAbilities.skillTreeApplies((class_1657)this.field_22787.field_1724);
    }

    private boolean pressed(double x, double y, int button) {
        Ability skill;
        if (button != 0) {
            return false;
        }
        for (SkillTree.Branch tab : SkillTree.Branch.values()) {
            if (!this.inTab(tab, x, y)) continue;
            this.show(tab);
            return true;
        }
        Ability ability = skill = this.forcedHover != null ? this.forcedHover : this.skillAt(x, y);
        if (skill == null) {
            return false;
        }
        this.selected = skill;
        State state = this.state(skill, this.owned());
        if (state == State.BUYABLE && this.buying() && this.pending == null) {
            this.holding = skill;
            this.hold = this.draining == skill ? this.drain : 0.0f;
            this.draining = null;
            this.soundTimer = 0.0f;
        } else if (state != State.OWNED) {
            this.shaken = skill;
            this.shake = 0.3f;
            this.sound((class_3414)class_3417.field_14624.comp_349(), 0.7f, 0.6f);
        }
        return true;
    }

    private void released(int button) {
        if (button != 0 || this.holding == null) {
            return;
        }
        this.letGo();
    }

    private void letGo() {
        this.draining = this.holding;
        this.drain = this.hold;
        this.holding = null;
        this.hold = 0.0f;
    }

    @Nullable
    private Ability skillAt(double x, double y) {
        for (Map.Entry<Ability, int[]> entry : this.positions.entrySet()) {
            int[] at = entry.getValue();
            if (!(x >= (double)at[0]) || !(x < (double)(at[0] + 22)) || !(y >= (double)at[1]) || !(y < (double)(at[1] + 22))) continue;
            return entry.getKey();
        }
        return null;
    }

    private int tabX(SkillTree.Branch tab) {
        return this.panelX + 6 + tab.ordinal() * 28;
    }

    private boolean inTab(SkillTree.Branch tab, double x, double y) {
        int tx = this.tabX(tab);
        return x >= (double)tx && x < (double)(tx + 26) && y >= (double)(this.panelY - 24 + 2) && y < (double)this.panelY;
    }

    private void update(int mouseX, int mouseY) {
        long now = class_156.method_658();
        float dt = this.lastFrame == 0L ? 0.0f : class_3532.method_15363((float)((float)(now - this.lastFrame) / 1000.0f), (float)0.0f, (float)0.1f);
        this.lastFrame = now;
        this.time += dt;
        if (this.pending != null && (ClientAbilities.skillsVersion() != this.pendingVersion || now - this.pendingSince > 3000L)) {
            this.pending = null;
        }
        this.hovered = this.forcedHover != null ? this.forcedHover : this.skillAt(mouseX, mouseY);
        this.hoveredTab = null;
        for (SkillTree.Branch tab : SkillTree.Branch.values()) {
            if (!this.inTab(tab, mouseX, mouseY)) continue;
            this.hoveredTab = tab;
        }
        if (this.holding != null) {
            if (this.hovered != this.holding || this.state(this.holding, this.owned()) != State.BUYABLE) {
                this.letGo();
            } else {
                this.hold += dt / 1.1f;
                this.soundTimer -= dt;
                if (this.soundTimer <= 0.0f) {
                    this.soundTimer = class_3532.method_16439((float)this.hold, (float)0.17f, (float)0.05f);
                    this.sound(class_3417.field_14627, 0.55f + 1.1f * this.hold + this.random.nextFloat() * 0.1f, 0.25f);
                }
                this.orbTimer -= dt * class_3532.method_16439((float)this.hold, (float)18.0f, (float)70.0f);
                while (this.orbTimer <= 0.0f) {
                    this.orbTimer += 1.0f;
                    this.launchOrb(this.holding);
                }
                if (this.hold >= 1.0f) {
                    this.bought(this.holding, now);
                }
            }
        }
        if (this.draining != null) {
            this.drain -= dt * 3.0f;
            if (this.drain <= 0.0f) {
                this.draining = null;
            }
        }
        this.flash = Math.max(0.0f, this.flash - dt);
        this.shake = Math.max(0.0f, this.shake - dt);
        this.ring = Math.min(1.0f, this.ring + dt / 0.5f);
        Iterator<Bit> it = this.bits.iterator();
        while (it.hasNext()) {
            Bit bit = it.next();
            bit.age += dt;
            if (bit.age >= bit.life) {
                it.remove();
                continue;
            }
            if (bit.target != null) {
                int[] at = this.positions.get((Object)bit.target);
                if (at == null) {
                    it.remove();
                    continue;
                }
                float t = bit.age / bit.life;
                float ease = t * t * (3.0f - 2.0f * t);
                float tx = (float)at[0] + 11.0f;
                float ty = (float)at[1] + 11.0f;
                bit.x = class_3532.method_16439((float)ease, (float)bit.x0, (float)tx) + bit.bx * 4.0f * t * (1.0f - t);
                bit.y = class_3532.method_16439((float)ease, (float)bit.y0, (float)ty) + bit.by * 4.0f * t * (1.0f - t);
                continue;
            }
            float drag = (float)Math.pow(0.04, dt);
            bit.vx *= drag;
            bit.vy = bit.vy * drag + 160.0f * dt;
            bit.x += bit.vx * dt;
            bit.y += bit.vy * dt;
        }
    }

    private void bought(Ability skill, long now) {
        ClientAbilities.buy(skill);
        this.pending = skill;
        this.pendingSince = now;
        this.pendingVersion = ClientAbilities.skillsVersion();
        this.holding = null;
        this.hold = 0.0f;
        this.flashed = skill;
        this.flash = 0.35f;
        this.ringed = skill;
        this.ring = 0.0f;
        this.sound(class_3417.field_14709, 1.1f, 0.6f);
        this.burst(skill);
    }

    private void launchOrb(Ability skill) {
        Bit bit = new Bit();
        bit.target = skill;
        bit.x0 = (float)this.levelX + this.random.nextFloat() * 8.0f - 4.0f;
        bit.y0 = (float)this.levelY + this.random.nextFloat() * 4.0f - 2.0f;
        bit.x = bit.x0;
        bit.y = bit.y0;
        bit.bx = (this.random.nextFloat() - 0.5f) * 60.0f;
        bit.by = (this.random.nextFloat() - 0.2f) * 50.0f;
        bit.life = 0.45f * (0.8f + 0.4f * this.random.nextFloat());
        int[] greens = new int[]{-8323296, -3735698, -11349734, -1507430};
        bit.color = greens[this.random.nextInt(greens.length)];
        bit.size = this.random.nextInt(4) == 0 ? 3 : 2;
        this.bits.add(bit);
    }

    private void burst(Ability skill) {
        int[] at = this.positions.get((Object)skill);
        if (at == null) {
            return;
        }
        int[] colors = new int[]{-12454, -3392, -1, -8323296, -2056144};
        for (int i = 0; i < 34; ++i) {
            Bit bit = new Bit();
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            float speed = 110.0f * (0.35f + 0.65f * this.random.nextFloat());
            bit.x = (float)at[0] + 11.0f + (this.random.nextFloat() - 0.5f) * 22.0f * 0.6f;
            bit.y = (float)at[1] + 11.0f + (this.random.nextFloat() - 0.5f) * 22.0f * 0.6f;
            bit.vx = (float)Math.cos(angle) * speed;
            bit.vy = (float)Math.sin(angle) * speed - 40.0f;
            bit.life = 0.9f * (0.6f + 0.4f * this.random.nextFloat());
            bit.color = colors[this.random.nextInt(colors.length)];
            bit.size = 2 + this.random.nextInt(2);
            this.bits.add(bit);
        }
    }

    private void sound(class_3414 event, float pitch, float volume) {
        this.field_22787.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)event, (float)pitch, (float)volume));
    }

    private void draw(Canvas canvas, int mouseX, int mouseY) {
        this.update(mouseX, mouseY);
        Set<Ability> owned = this.owned();
        for (Object tab : SkillTree.Branch.values()) {
            if (tab == this.branch) continue;
            this.drawTab(canvas, (SkillTree.Branch)((Object)tab), false, owned);
        }
        this.drawPanel(canvas);
        this.drawTab(canvas, this.branch, true, owned);
        this.drawField(canvas);
        this.drawLinks(canvas, owned);
        for (Map.Entry entry : this.positions.entrySet()) {
            this.drawNode(canvas, (Ability)((Object)entry.getKey()), (int[])entry.getValue(), owned);
        }
        canvas.raise();
        for (Map.Entry entry : this.positions.entrySet()) {
            this.drawNodeOverlay(canvas, (Ability)((Object)entry.getKey()), (int[])entry.getValue(), owned);
        }
        this.drawRing(canvas);
        this.drawHeader(canvas);
        this.drawFooter(canvas, owned);
        for (Object tab : SkillTree.Branch.values()) {
            this.drawTabBadge(canvas, (SkillTree.Branch)((Object)tab), owned);
        }
        for (Bit bit : this.bits) {
            float fade = bit.target != null ? 1.0f : 1.0f - bit.age / bit.life * (bit.age / bit.life);
            int x = Math.round(bit.x);
            int y = Math.round(bit.y);
            canvas.fill(x, y, x + bit.size, y + bit.size, SkillTreeScreen.alpha(bit.color, fade));
        }
        canvas.raise();
        if (this.hovered != null && this.positions.containsKey((Object)this.hovered)) {
            this.drawSkillBox(canvas, this.hovered, owned);
        } else if (this.hoveredTab != null) {
            this.drawTabBox(canvas, this.hoveredTab, owned, mouseX, mouseY);
        }
        canvas.end();
    }

    private void drawPanel(Canvas canvas) {
        int x = this.panelX;
        int y = this.panelY;
        int w = this.panelW;
        int h = this.panelH;
        canvas.fill(x + 3, y + 3, x + w + 3, y + h + 3, 0x70000000);
        canvas.frame(x, y, w, h, -16777216);
        canvas.fill(x + 1, y + 1, x + w - 1, y + h - 1, -15263970);
        SkillTreeScreen.bevel(canvas, x + 1, y + 1, w - 2, h - 2, -11776930, -16250869);
        canvas.fill(x + 4, y + 20, x + w - 4, y + 20 + 1, -14013898);
        canvas.frame(this.areaX - 1, this.areaY - 1, this.areaW + 2, this.areaH + 2, -16250869);
        canvas.fill(x + 4, y + h - 20 - 1, x + w - 4, y + h - 20, -14013898);
    }

    static void bevel(Canvas canvas, int x, int y, int w, int h, int light, int dark) {
        canvas.fill(x, y, x + w - 1, y + 1, light);
        canvas.fill(x, y + 1, x + 1, y + h - 1, light);
        canvas.fill(x + 1, y + h - 1, x + w, y + h, dark);
        canvas.fill(x + w - 1, y, x + w, y + h - 1, dark);
    }

    private void drawField(Canvas canvas) {
        SkillTreeScreen.voxelField(canvas, this.areaX, this.areaY, this.areaW, this.areaH, this.time);
    }

    static void voxelField(Canvas canvas, int areaX, int areaY, int areaW, int areaH, float time) {
        canvas.clip(areaX, areaY, areaX + areaW, areaY + areaH);
        canvas.fill(areaX, areaY, areaX + areaW, areaY + areaH, -15790315);
        int[] shades = new int[]{-15790315, -15592935, -15461348, -15329761};
        int cy = 0;
        while (cy * 6 < areaH) {
            int cx = 0;
            while (cx * 6 < areaW) {
                int hash = cx * 73856093 ^ cy * 19349663;
                hash ^= hash >>> 13;
                hash *= 1540483477;
                hash ^= hash >>> 15;
                int color = shades[hash & 3];
                if ((hash >>> 8 & 0x1F) == 0) {
                    float phase = (float)(hash >>> 16 & 0xFF) / 255.0f * 6.283f;
                    float glow = (float)Math.pow(Math.max(0.0, Math.sin(time * 0.7f + phase)), 8.0);
                    color = SkillTreeScreen.mix(color, -13882286, glow);
                }
                if (color != shades[0]) {
                    int x = areaX + cx * 6;
                    int y = areaY + cy * 6;
                    canvas.fill(x, y, x + 6 - 1, y + 6 - 1, color);
                }
                ++cx;
            }
            ++cy;
        }
        canvas.unclip();
    }

    private void drawLinks(Canvas canvas, Set<Ability> owned) {
        for (int pass = 0; pass < 3; ++pass) {
            for (Map.Entry<Ability, int[]> entry : this.positions.entrySet()) {
                int brightness;
                Ability skill = entry.getKey();
                Ability from = SkillTree.prerequisite(skill);
                if (from == null || !this.positions.containsKey((Object)from) || (brightness = owned.contains((Object)skill) ? 2 : (owned.contains((Object)from) ? 1 : 0)) != pass) continue;
                int color = brightness == 2 ? -1855940 : (brightness == 1 ? -5723976 : -13355969);
                int[] a = this.positions.get((Object)from);
                int[] b = entry.getValue();
                int x0 = a[0] + 22;
                int y0 = a[1] + 11 - 1;
                int x1 = b[0];
                int y1 = b[1] + 11 - 1;
                int bus = x0 + (this.columnStep - 22) / 2;
                SkillTreeScreen.link(canvas, x0, y0, bus, y1, x1, -16448249, 1);
                SkillTreeScreen.link(canvas, x0, y0, bus, y1, x1, color, 0);
            }
        }
    }

    private static void link(Canvas canvas, int x0, int y0, int bus, int y1, int x1, int color, int offset) {
        int o = offset;
        canvas.fill(x0 + o, y0 + o, bus + 2 + o, y0 + 2 + o, color);
        canvas.fill(bus + o, Math.min(y0, y1) + o, bus + 2 + o, Math.max(y0, y1) + 2 + o, color);
        canvas.fill(bus + o, y1 + o, x1 + o, y1 + 2 + o, color);
    }

    private int[] shaken(Ability skill, int[] at) {
        if (skill != this.shaken || this.shake <= 0.0f) {
            return at;
        }
        int dx = Math.round((float)Math.sin(this.time * 70.0f) * 2.0f * this.shake / 0.3f);
        return new int[]{at[0] + dx, at[1]};
    }

    private void drawNode(Canvas canvas, Ability skill, int[] at, Set<Ability> owned) {
        int light;
        int fill;
        at = this.shaken(skill, at);
        int x = at[0];
        int y = at[1];
        State state = this.state(skill, owned);
        if (state == State.BUYABLE && this.buying()) {
            float pulse = 0.5f + 0.5f * (float)Math.sin(this.time * 4.0f);
            canvas.frame(x - 2, y - 2, 26, 26, SkillTreeScreen.alpha(-8585382, 0.12f + 0.25f * pulse));
            canvas.frame(x - 1, y - 1, 24, 24, SkillTreeScreen.alpha(-8585382, 0.3f + 0.4f * pulse));
        } else if (state == State.OWNED) {
            canvas.frame(x - 1, y - 1, 24, 24, 1627377498);
        }
        int dark = switch (state.ordinal()) {
            case 0 -> {
                fill = -11650542;
                light = -9096;
                yield -8760832;
            }
            case 1 -> {
                fill = -15388642;
                light = -7471252;
                yield -14718421;
            }
            case 2 -> {
                fill = -14408660;
                light = -7697768;
                yield -13882314;
            }
            default -> {
                fill = -15527144;
                light = -13092798;
                yield -16053490;
            }
        };
        canvas.frame(x, y, 22, 22, -16777216);
        canvas.fill(x + 1, y + 1, x + 22 - 1, y + 22 - 1, fill);
        SkillTreeScreen.bevel(canvas, x + 1, y + 1, 20, 20, light, dark);
        if (skill == Ability.SWARM && this.field_22787.field_1724 != null) {
            canvas.face((class_742)this.field_22787.field_1724, x + 3, y + 3, 16);
        } else {
            canvas.item(SkillIcons.of(skill), x + 3, y + 3);
        }
    }

    private void drawNodeOverlay(Canvas canvas, Ability skill, int[] at, Set<Ability> owned) {
        float filled;
        at = this.shaken(skill, at);
        int x = at[0];
        int y = at[1];
        State state = this.state(skill, owned);
        if (state == State.LOCKED || state == State.DISABLED) {
            canvas.fill(x + 1, y + 1, x + 22 - 1, y + 22 - 1, -1475342316);
        }
        if (state == State.DISABLED) {
            for (int i = 4; i < 18; ++i) {
                canvas.fill(x + i, y + i, x + i + 2, y + i + 1, -790609856);
                canvas.fill(x + 22 - i - 2, y + i, x + 22 - i, y + i + 1, -790609856);
            }
        }
        float f = skill == this.holding ? this.hold : (filled = skill == this.draining ? this.drain : 0.0f);
        if (filled > 0.0f) {
            int h = Math.round(20.0f * class_3532.method_15363((float)filled, (float)0.0f, (float)1.0f));
            canvas.fill(x + 1, y + 22 - 1 - h, x + 22 - 1, y + 22 - 1, 1885397024);
            canvas.fill(x + 1, y + 22 - 1 - h, x + 22 - 1, y + 22 - h, -3735686);
            canvas.frame(x, y, 22, 22, SkillTreeScreen.mix(-16777216, -1507408, filled));
        }
        if (skill == this.flashed && this.flash > 0.0f) {
            canvas.fill(x + 1, y + 1, x + 22 - 1, y + 22 - 1, SkillTreeScreen.alpha(-1, this.flash / 0.35f * 0.85f));
        }
        if (skill == this.hovered) {
            canvas.frame(x - 1, y - 1, 24, 24, -1);
        } else if (skill == this.selected) {
            canvas.frame(x - 1, y - 1, 24, 24, -2130706433);
        }
        if (state != State.OWNED) {
            String cost = String.valueOf(SkillTree.cost(skill, owned));
            int color = switch (state.ordinal()) {
                case 1 -> -8323296;
                case 2 -> -40864;
                default -> -9539972;
            };
            canvas.outlinedText(cost, x + 22 + 1 - canvas.font.method_1727(cost), y + 22 - 7, color);
        }
    }

    private void drawRing(Canvas canvas) {
        if (this.ringed == null || this.ring >= 1.0f || !this.positions.containsKey((Object)this.ringed)) {
            return;
        }
        int[] at = this.positions.get((Object)this.ringed);
        int grow = Math.round(2.0f + this.ring * 14.0f);
        canvas.frame(at[0] - grow, at[1] - grow, 22 + 2 * grow, 22 + 2 * grow, SkillTreeScreen.alpha(-12454, (1.0f - this.ring) * 0.9f));
        canvas.frame(at[0] - grow + 1, at[1] - grow + 1, 22 + 2 * grow - 2, 22 + 2 * grow - 2, SkillTreeScreen.alpha(-1, (1.0f - this.ring) * 0.4f));
    }

    private void drawHeader(Canvas canvas) {
        canvas.text((class_2561)class_2561.method_43471((String)this.branch.root.nameKey()).method_27692(class_124.field_1067), this.panelX + 8, this.panelY + 7, -12454, true);
        String level = String.valueOf(this.level());
        int levelWidth = canvas.font.method_1727(level);
        int x = this.panelX + this.panelW - 9 - levelWidth;
        canvas.outlinedText(level, x, this.panelY + 7, -8323296);
        class_5250 label = class_2561.method_43471((String)"skindeep.skills.level");
        canvas.text((class_2561)label, x - 4 - canvas.font.method_27525((class_5348)label), this.panelY + 7, -6908252, true);
        this.levelX = x + levelWidth / 2;
        this.levelY = this.panelY + 10;
    }

    private void drawFooter(Canvas canvas, Set<Ability> owned) {
        class_5250 line;
        Ability skill;
        int color = -6908252;
        Ability ability = skill = this.hovered != null ? this.hovered : this.selected;
        if (!ClientAbilities.skillTreeOn()) {
            line = class_2561.method_43471((String)"skindeep.skills.off");
            color = -21948;
        } else if (!this.buying()) {
            line = class_2561.method_43471((String)"skindeep.skills.not_survival");
            color = -21948;
        } else if (skill != null) {
            State state = this.state(skill, owned);
            int cost = SkillTree.cost(skill, owned);
            switch (state.ordinal()) {
                case 0: {
                    line = class_2561.method_43471((String)"skindeep.skills.owned");
                    color = -12454;
                    break;
                }
                case 1: {
                    line = class_2561.method_43471((String)"skindeep.skills.hold");
                    color = -8323296;
                    break;
                }
                case 2: {
                    line = class_2561.method_43469((String)"skindeep.skills.too_expensive", (Object[])new Object[]{cost - this.level()});
                    color = -40864;
                    break;
                }
                case 4: {
                    line = class_2561.method_43471((String)"skindeep.skills.disabled");
                    color = -40864;
                    break;
                }
                default: {
                    Ability missing = SkillTree.missing(skill, owned);
                    line = class_2561.method_43469((String)"skindeep.skills.needs", (Object[])new Object[]{class_2561.method_43471((String)missing.nameKey())});
                    color = -21948;
                    break;
                }
            }
        } else {
            line = class_2561.method_43471((String)"skindeep.skills.hint");
        }
        int y = this.panelY + this.panelH - 20 + 6;
        List lines = canvas.font.method_1728((class_5348)line, this.panelW - 70);
        if (!lines.isEmpty()) {
            canvas.text((class_5481)lines.get(0), this.panelX + 8, y, color, true);
        }
        int[] count = SkillTreeScreen.count(this.branch, owned);
        String tally = count[0] + "/" + count[1];
        canvas.text(tally, this.panelX + this.panelW - 8 - canvas.font.method_1727(tally), y, count[0] == count[1] ? -12454 : -6908252, true);
    }

    private static int[] count(SkillTree.Branch branch, Set<Ability> owned) {
        int[] count = new int[2];
        for (Ability skill : branch.skills()) {
            if (owned.contains((Object)skill)) {
                count[0] = count[0] + 1;
            }
            count[1] = count[1] + 1;
        }
        return count;
    }

    private void drawTab(Canvas canvas, SkillTree.Branch tab, boolean shown, Set<Ability> owned) {
        int x = this.tabX(tab);
        int h = shown ? 24 : 21;
        int y = this.panelY - h + 1;
        canvas.frame(x, y, 26, h, -16777216);
        canvas.fill(x + 1, y + 1, x + 26 - 1, y + h, shown ? -15263970 : -15790316);
        canvas.fill(x + 1, y + 1, x + 26 - 2, y + 2, shown ? -11776930 : -14013900);
        canvas.fill(x + 1, y + 2, x + 2, y + h, shown ? -11776930 : -14013900);
        canvas.fill(x + 26 - 2, y + 1, x + 26 - 1, y + h, -16250869);
        if (shown) {
            canvas.fill(x + 1, this.panelY, x + 26 - 1, this.panelY + 2, -15263970);
        }
        canvas.item(SkillIcons.of(tab), x + 5, y + (h - 16) / 2 + 1);
    }

    private void drawTabBadge(Canvas canvas, SkillTree.Branch tab, Set<Ability> owned) {
        if (!this.buying()) {
            return;
        }
        boolean any = false;
        for (Ability skill : tab.skills()) {
            any |= this.state(skill, owned) == State.BUYABLE;
        }
        if (!owned.contains((Object)Ability.SWARM) && this.state(Ability.SWARM, owned) == State.BUYABLE) {
            any = true;
        }
        if (!any) {
            return;
        }
        int x = this.tabX(tab) + 26 - 6;
        int y = this.panelY - 24 + 4;
        float pulse = 0.6f + 0.4f * (float)Math.sin(this.time * 4.0f + (float)tab.ordinal());
        canvas.fill(x - 1, y - 1, x + 4, y + 4, -16777216);
        canvas.fill(x, y, x + 3, y + 3, SkillTreeScreen.alpha(-8323296, pulse));
    }

    private void drawSkillBox(Canvas canvas, Ability skill, Set<Ability> owned) {
        Ability missing;
        int wrap = 170;
        ArrayList<class_5481> lines = new ArrayList<class_5481>();
        ArrayList<Integer> colors = new ArrayList<Integer>();
        SkillTreeScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43471((String)skill.nameKey()).method_27692(class_124.field_1067), -1513236, wrap);
        State state = this.state(skill, owned);
        int cost = SkillTree.cost(skill, owned);
        if (state == State.OWNED) {
            SkillTreeScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43471((String)"skindeep.skills.owned"), -12454, wrap);
        } else {
            SkillTreeScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43469((String)"skindeep.skills.cost", (Object[])new Object[]{cost}), state == State.BUYABLE ? -8323296 : (state == State.TOO_EXPENSIVE ? -40864 : -6908252), wrap);
            int extra = cost - SkillTree.baseCost(skill);
            if (extra > 0) {
                SkillTreeScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43469((String)"skindeep.skills.cost_detail", (Object[])new Object[]{SkillTree.baseCost(skill), extra}), -8487282, wrap);
            }
        }
        lines.add(class_5481.field_26385);
        colors.add(0);
        SkillTreeScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43471((String)skill.descriptionKey()), -6908252, wrap);
        Ability ability = missing = state == State.OWNED ? null : SkillTree.missing(skill, owned);
        if (missing != null) {
            lines.add(class_5481.field_26385);
            colors.add(0);
            SkillTreeScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43469((String)"skindeep.skills.needs", (Object[])new Object[]{class_2561.method_43471((String)missing.nameKey())}), -21948, wrap);
        }
        if (state == State.DISABLED) {
            SkillTreeScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43471((String)"skindeep.skills.disabled"), -40864, wrap);
        }
        int boxW = 0;
        for (class_5481 line : lines) {
            boxW = Math.max(boxW, canvas.font.method_30880(line));
        }
        int boxH = lines.size() * 10 + 7;
        int[] at = this.positions.get((Object)skill);
        int x = at[0] + 22 + 6;
        if (x + (boxW += 10) > this.field_22789 - 4) {
            x = at[0] - 6 - boxW;
        }
        int y = class_3532.method_15340((int)(at[1] - 4), (int)4, (int)(this.field_22790 - boxH - 4));
        SkillTreeScreen.box(canvas, x, y, boxW, boxH, state == State.OWNED ? -7706080 : (state == State.BUYABLE ? -13731276 : -12961206));
        for (int i = 0; i < lines.size(); ++i) {
            canvas.text((class_5481)lines.get(i), x + 5, y + 5 + i * 10, (int)((Integer)colors.get(i)), true);
        }
    }

    private void drawTabBox(Canvas canvas, SkillTree.Branch tab, Set<Ability> owned, int mouseX, int mouseY) {
        class_5250 name = class_2561.method_43471((String)tab.root.nameKey());
        int[] count = SkillTreeScreen.count(tab, owned);
        class_5250 tally = class_2561.method_43469((String)"skindeep.skills.branch_count", (Object[])new Object[]{count[0], count[1]});
        int boxW = Math.max(canvas.font.method_27525((class_5348)name), canvas.font.method_27525((class_5348)tally)) + 10;
        int x = Math.min(mouseX + 8, this.field_22789 - boxW - 4);
        int y = mouseY - 26;
        SkillTreeScreen.box(canvas, x, y, boxW, 27, -12961206);
        canvas.text((class_2561)name, x + 5, y + 5, -1513236, true);
        canvas.text((class_2561)tally, x + 5, y + 15, count[0] == count[1] ? -12454 : -6908252, true);
    }

    private static void add(Canvas canvas, List<class_5481> lines, List<Integer> colors, class_2561 text, int color, int width) {
        for (class_5481 line : canvas.font.method_1728((class_5348)text, width)) {
            lines.add(line);
            colors.add(color);
        }
    }

    static void box(Canvas canvas, int x, int y, int w, int h, int border) {
        canvas.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x60000000);
        canvas.frame(x, y, w, h, -16777216);
        canvas.fill(x + 1, y + 1, x + w - 1, y + h - 1, -200142311);
        canvas.frame(x + 1, y + 1, w - 2, h - 2, border);
    }

    static int alpha(int argb, float alpha) {
        int a = class_3532.method_15340((int)Math.round((float)(argb >>> 24 & 0xFF) * alpha), (int)0, (int)255);
        return a << 24 | argb & 0xFFFFFF;
    }

    static int mix(int from, int to, float t) {
        t = class_3532.method_15363((float)t, (float)0.0f, (float)1.0f);
        int a = Math.round(class_3532.method_16439((float)t, (float)(from >>> 24 & 0xFF), (float)(to >>> 24 & 0xFF)));
        int r = Math.round(class_3532.method_16439((float)t, (float)(from >> 16 & 0xFF), (float)(to >> 16 & 0xFF)));
        int g = Math.round(class_3532.method_16439((float)t, (float)(from >> 8 & 0xFF), (float)(to >> 8 & 0xFF)));
        int b = Math.round(class_3532.method_16439((float)t, (float)(from & 0xFF), (float)(to & 0xFF)));
        return a << 24 | r << 16 | g << 8 | b;
    }

    public void showForTest(SkillTree.Branch tab) {
        this.show(tab);
    }

    public void holdForTest(Ability skill) {
        this.forcedHover = skill;
        int[] at = this.positions.get((Object)skill);
        if (at != null) {
            this.pressed((double)at[0] + 11.0, (double)at[1] + 11.0, 0);
        }
    }

    public void releaseForTest() {
        this.released(0);
        this.forcedHover = null;
    }

    public float holdProgress() {
        return this.holding != null ? this.hold : -1.0f;
    }

    public Map<Ability, int[]> layoutForTest() {
        return this.positions;
    }

    public int[] areaForTest() {
        return new int[]{this.areaX, this.areaY, this.areaW, this.areaH};
    }

    public boolean method_25421() {
        return false;
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float a) {
        super.method_25394(graphics, mouseX, mouseY, a);
        this.draw(new Canvas(graphics), mouseX, mouseY);
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        return this.pressed(event.comp_4798(), event.comp_4799(), event.method_74245()) || super.method_25402(event, doubleClick);
    }

    public boolean method_25406(class_11909 event) {
        this.released(event.method_74245());
        return super.method_25406(event);
    }

    public boolean method_25404(class_11908 event) {
        if (this.field_22787.field_1690.field_1822.method_1417(event)) {
            this.method_25419();
            return true;
        }
        return super.method_25404(event);
    }

    static {
        SkillTreeScreen.place(SkillTree.Branch.FORMS, Ability.SWARM, 0.0f, 2.0f);
        SkillTreeScreen.place(SkillTree.Branch.FORMS, Ability.CUBE, 1.0f, 0.0f);
        SkillTreeScreen.place(SkillTree.Branch.FORMS, Ability.BLOCK, 1.0f, 1.0f);
        SkillTreeScreen.place(SkillTree.Branch.FORMS, Ability.WATER_SOURCE, 1.0f, 2.0f);
        SkillTreeScreen.place(SkillTree.Branch.FORMS, Ability.BOAT, 1.0f, 3.0f);
        SkillTreeScreen.place(SkillTree.Branch.FORMS, Ability.WINGS, 1.0f, 4.0f);
        SkillTreeScreen.place(SkillTree.Branch.FORMS, Ability.ASCENSION, 2.0f, 4.0f);
        SkillTreeScreen.place(SkillTree.Branch.MOB, Ability.SWARM, 0.0f, 1.5f);
        SkillTreeScreen.place(SkillTree.Branch.MOB, Ability.MOB, 1.0f, 1.5f);
        SkillTreeScreen.place(SkillTree.Branch.MOB, Ability.MOB_SPEED, 2.0f, 0.0f);
        SkillTreeScreen.place(SkillTree.Branch.MOB, Ability.MOB_SWIM, 2.0f, 1.0f);
        SkillTreeScreen.place(SkillTree.Branch.MOB, Ability.MOB_CLIMB, 2.0f, 2.0f);
        SkillTreeScreen.place(SkillTree.Branch.MOB, Ability.MOB_RESIST, 2.0f, 3.0f);
        SkillTreeScreen.place(SkillTree.Branch.MOB, Ability.MOB_DISGUISE, 3.0f, 0.5f);
        SkillTreeScreen.place(SkillTree.Branch.MOB, Ability.MOB_FLIGHT, 3.0f, 1.5f);
        SkillTreeScreen.place(SkillTree.Branch.MOB, Ability.MOB_SPECIAL, 3.0f, 2.5f);
        SkillTreeScreen.place(SkillTree.Branch.MOVEMENT, Ability.SWARM, 0.0f, 1.0f);
        SkillTreeScreen.place(SkillTree.Branch.MOVEMENT, Ability.SQUEEZE, 1.0f, 0.0f);
        SkillTreeScreen.place(SkillTree.Branch.MOVEMENT, Ability.CLIMB, 1.0f, 1.0f);
        SkillTreeScreen.place(SkillTree.Branch.MOVEMENT, Ability.TRANSFER, 1.0f, 2.0f);
        SkillTreeScreen.place(SkillTree.Branch.WORLD, Ability.SWARM, 0.0f, 1.5f);
        SkillTreeScreen.place(SkillTree.Branch.WORLD, Ability.CARRY_BLOCK, 1.0f, 0.0f);
        SkillTreeScreen.place(SkillTree.Branch.WORLD, Ability.CARRY_WATER, 1.0f, 1.0f);
        SkillTreeScreen.place(SkillTree.Branch.WORLD, Ability.SMOTHER, 1.0f, 2.0f);
        SkillTreeScreen.place(SkillTree.Branch.WORLD, Ability.TOOL_ARM, 1.0f, 3.0f);
        SkillTreeScreen.place(SkillTree.Branch.PROTECTION, Ability.SWARM, 0.0f, 1.0f);
        SkillTreeScreen.place(SkillTree.Branch.PROTECTION, Ability.FALLS, 1.0f, 0.0f);
        SkillTreeScreen.place(SkillTree.Branch.PROTECTION, Ability.PROJECTILES, 1.0f, 1.0f);
        SkillTreeScreen.place(SkillTree.Branch.PROTECTION, Ability.EXPLOSIONS, 1.0f, 2.0f);
        for (SkillTree.Branch branch : SkillTree.Branch.values()) {
            Map<Ability, float[]> grid = LAYOUT.get((Object)branch);
            float column = 0.0f;
            for (float[] at : grid.values()) {
                column = Math.max(column, at[0]);
            }
            int row = 0;
            for (Ability skill : branch.skills()) {
                if (grid.containsKey((Object)skill)) continue;
                SkillTreeScreen.place(branch, skill, column + 1.0f, row++);
            }
        }
        lastBranch = SkillTree.Branch.FORMS;
    }

    private static enum State {
        OWNED,
        BUYABLE,
        TOO_EXPENSIVE,
        LOCKED,
        DISABLED;

    }

    private static final class Bit {
        float x;
        float y;
        float vx;
        float vy;
        float age;
        float life;
        int color;
        int size;
        @Nullable
        Ability target;
        float x0;
        float y0;
        float bx;
        float by;

        private Bit() {
        }
    }
}

