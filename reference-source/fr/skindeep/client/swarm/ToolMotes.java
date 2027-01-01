/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 *  org.jetbrains.annotations.Nullable
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.ArmFrame;
import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Swarm;
import fr.skindeep.client.swarm.ToolShape;
import fr.skindeep.power.ArmTool;
import java.util.Arrays;
import net.minecraft.class_3532;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class ToolMotes {
    private static final byte HOME = 0;
    private static final byte FLYING = 1;
    private static final byte SET = 2;
    private static final byte COLLAR = 0;
    private static final byte HANDLE = 1;
    private static final byte HEAD = 2;
    private static final float FOREARM = 6.0f;
    private static final float APPEAR_AFTER = 0.15f;
    private static final float[] COLLAR_AT = new float[]{0.05f, 0.95f, 1.8f, 2.6f, 3.3f};
    private static final float[] COLLAR_WIDTH = new float[]{1.0f, 0.92f, 0.78f, 0.68f, 0.62f};
    private static final float[] COLLAR_FILL = new float[]{1.0f, 0.8f, 0.55f, 0.36f, 0.16f};
    private static final ArmTool[] TOOLS = new ArmTool[]{ArmTool.PICKAXE, ArmTool.AXE, ArmTool.SHOVEL, ArmTool.HOE, ArmTool.SWORD};
    private final int size;
    @Nullable
    private ArmFrame frame;
    private boolean searched;
    private boolean found;
    private ArmTool tool = ArmTool.OFF;
    private boolean hurried;
    private boolean active;
    private boolean leftHanded;
    private boolean firstPerson;
    private int motes;
    private int[] source = new int[0];
    private boolean[] main = new boolean[0];
    private float[] fromTip = new float[0];
    private byte[] state = new byte[0];
    private boolean[] waiting = new boolean[0];
    private int[] place = new int[0];
    private int[] next = new int[0];
    private float[] start = new float[0];
    private float[] time = new float[0];
    private boolean[] owner = new boolean[0];
    private boolean[] nextOwner = new boolean[0];
    private float[] wind = new float[0];
    private float[] bulge = new float[0];
    private float[] strand = new float[0];
    private int[] turns = new int[0];
    private float[] h0 = new float[0];
    private float[] h1 = new float[0];
    private float[] h2 = new float[0];
    private float[] sPos = new float[0];
    private float[] sVel = new float[0];
    private float[] sRot = new float[0];
    private float[] sHalf = new float[0];
    private float[] sBend = new float[0];
    private int[] sColor = new int[0];
    private float[] pos = new float[0];
    private float[] vel = new float[0];
    private float[] rot = new float[0];
    private float[] half = new float[0];
    private float[] bend = new float[0];
    private float[] stiff = new float[0];
    private float[] sStiff = new float[0];
    private int[] rgb = new int[0];
    private float[] center = new float[0];
    private float[] axes = new float[0];
    private float[] shine = new float[0];
    private final boolean[] hidden;
    private final float[] firm;
    private int places;
    private float[] pPos = new float[0];
    private float[] pRot = new float[0];
    private float[] pHalf = new float[0];
    private float[] pReach = new float[0];
    private float[] pAlong = new float[0];
    private int[] pColor = new int[0];
    private int[] pKey = new int[0];
    private byte[] pKind = new byte[0];
    private final float[] lagLow = new float[3];
    private final float[] lagHigh = new float[3];
    private float ex;
    private float ey;
    private float ez;
    private float px;
    private final float[] basis = new float[9];
    private float completeAt = -100.0f;
    private float lastTime;
    private float fastest;
    private final Quaternionf qa = new Quaternionf();
    private final Quaternionf qb = new Quaternionf();
    private final Quaternionf qc = new Quaternionf();
    private final Matrix3f matrix = new Matrix3f();
    private final Vector3f vec = new Vector3f();
    private final float[] live = new float[8];
    private int[] heldKey = new int[0];
    private boolean colorPending;

    ToolMotes(int size) {
        this.size = size;
        this.hidden = new boolean[size];
        this.firm = new float[size];
    }

    public boolean active() {
        return this.active;
    }

    public boolean hides(int k) {
        return this.active && this.hidden[k];
    }

    float firmness(int k) {
        return this.active ? this.firm[k] : 0.0f;
    }

    public int motes() {
        return this.motes;
    }

    public boolean drawn(int m) {
        return this.state[m] != 0 && this.half[m] > 0.001f;
    }

    public float x(int m) {
        return this.center[m * 3];
    }

    public float y(int m) {
        return this.center[m * 3 + 1];
    }

    public float z(int m) {
        return this.center[m * 3 + 2];
    }

    public void axes(int m, float[] out) {
        System.arraycopy(this.axes, m * 9, out, 0, 9);
    }

    public int color(int m) {
        return this.rgb[m];
    }

    public float shine(int m) {
        return this.shine[m];
    }

    public ArmTool tool() {
        return this.tool;
    }

    public boolean formed() {
        if (!this.active || !this.tool.isTool()) {
            return false;
        }
        for (int m = 0; m < this.motes; ++m) {
            if (this.state[m] == 2 && !this.waiting[m]) continue;
            return false;
        }
        return true;
    }

    public float takeFastest() {
        float f = this.fastest;
        this.fastest = 0.0f;
        return f;
    }

    public float gapAtElbow(Swarm s) {
        if (this.frame == null || !this.active) {
            return 0.0f;
        }
        float x = 0.0f;
        float y = 0.0f;
        float z = 0.0f;
        int n = 0;
        for (int k = 0; k < this.size; ++k) {
            if (this.frame.part[k] != 1 || this.frame.row[k] < 0.8f || s.cohesion[k] < 0.6f) continue;
            x += s.px[k];
            y += s.py[k];
            z += s.pz[k];
            ++n;
        }
        if (n < 4) {
            return 0.0f;
        }
        x = x / (float)n - this.ex + this.basis[0] * this.px * 0.5f;
        y = y / (float)n - this.ey + this.basis[1] * this.px * 0.5f;
        z = z / (float)n - this.ez + this.basis[2] * this.px * 0.5f;
        return class_3532.method_15355((float)(x * x + y * y + z * z));
    }

    void begin(BodyFrame body, Swarm.Motion m) {
        boolean late;
        ArmTool wanted;
        ArmTool armTool = wanted = m.tool.isTool() ? m.tool : ArmTool.OFF;
        if (wanted == ArmTool.OFF && !this.active && this.tool == ArmTool.OFF) {
            return;
        }
        if (!this.searched) {
            this.search(body, m);
        }
        if (!this.found) {
            return;
        }
        this.frame.update(body);
        if (wanted == this.tool) {
            if (this.tool == ArmTool.OFF && this.active && m.toolHurry && !this.hurried) {
                this.goHome(m.time, true);
            }
            return;
        }
        boolean bl = late = m.toolTime > 0.15f;
        if (wanted == ArmTool.OFF) {
            this.tool = ArmTool.OFF;
            if (late) {
                this.returned();
            } else {
                this.goHome(m.time, m.toolHurry);
            }
            return;
        }
        ToolShape shape = ToolShape.of(wanted);
        if (shape == null) {
            return;
        }
        boolean swap = this.tool.isTool() && this.active;
        this.tool = wanted;
        this.makePlaces(shape);
        this.assign(swap && !late);
        if (late) {
            this.appear(m.time);
        } else if (swap) {
            this.goSwap(m.time);
        } else {
            this.goTool(m.time);
        }
        this.active = true;
    }

    void finish(Swarm s, BodyFrame body, Swarm.Motion m) {
        if (!this.active) {
            return;
        }
        this.followArm(s, body, m.dt);
        boolean away = false;
        float latest = 0.0f;
        for (int i = 0; i < this.motes; ++i) {
            if (this.waiting[i] && m.time >= this.start[i]) {
                this.leave(i, s, body);
            }
            if (this.state[i] == 1) {
                this.fly(i, s, body, m);
            }
            if (this.state[i] != 0 || this.waiting[i]) {
                away = true;
            }
            latest = Math.max(latest, this.waiting[i] || this.state[i] == 1 ? m.time : this.start[i] + this.time[i]);
            if (!this.main[i]) continue;
            this.hidden[this.source[i]] = this.state[i] != 0;
        }
        this.lastTime = m.time;
        if (!away) {
            this.active = false;
            return;
        }
        this.completeAt = latest;
        this.draw(m);
    }

    public void fadeWith(Swarm s) {
        if (!this.active) {
            return;
        }
        for (int m = 0; m < this.motes; ++m) {
            float scale;
            if (this.state[m] != 1 || this.place[m] >= 0 || (scale = class_3532.method_15363((float)s.scale[this.source[m]], (float)0.0f, (float)1.0f)) >= 1.0f) continue;
            int i = m * 9;
            while (i < m * 9 + 9) {
                int n = i++;
                this.axes[n] = this.axes[n] * scale;
            }
        }
    }

    private void search(BodyFrame body, Swarm.Motion m) {
        this.searched = true;
        this.leftHanded = m.toolLeft;
        this.firstPerson = m.firstPerson;
        this.frame = new ArmFrame(this.size);
        if (!this.frame.classify(body, this.size, !this.leftHanded)) {
            return;
        }
        int voxels = 0;
        for (int k = 0; k < this.size; ++k) {
            if (this.frame.part[k] != 2) continue;
            ++voxels;
        }
        if (voxels < 8) {
            return;
        }
        int most = 0;
        for (ArmTool t : TOOLS) {
            ToolShape shape = ToolShape.of(t);
            if (shape == null) continue;
            most = Math.max(most, shape.count * 1);
        }
        if (most == 0) {
            this.searched = false;
            return;
        }
        this.found = true;
        this.motes = Math.max(voxels, most + 64);
        this.allocate(this.motes);
        Integer[] order = new Integer[voxels];
        float[] angle = new float[this.size];
        int n = 0;
        for (int k = 0; k < this.size; ++k) {
            if (this.frame.part[k] == 1) {
                this.firm[k] = this.frame.row[k] * this.frame.row[k];
            }
            if (this.frame.part[k] != 2) continue;
            float dx = body.cx[k] - this.frame.x;
            float dy = body.cy[k] - this.frame.y;
            float dz = body.cz[k] - this.frame.z;
            angle[k] = (float)class_3532.method_15349((double)(dx * this.frame.rx + dy * this.frame.ry + dz * this.frame.rz), (double)(dx * this.frame.fx + dy * this.frame.fy + dz * this.frame.fz));
            order[n++] = k;
        }
        Arrays.sort(order, (a, b) -> {
            int rb;
            int ra = Math.round(this.frame.row[a]);
            return ra != (rb = Math.round(this.frame.row[b])) ? Integer.compare(ra, rb) : Float.compare(angle[a], angle[b]);
        });
        int last = -1;
        for (int i = 0; i < this.motes; ++i) {
            int k;
            int rank = (int)((long)i * (long)voxels / (long)this.motes);
            this.source[i] = k = order[rank].intValue();
            this.main[i] = rank != last;
            last = rank;
            this.fromTip[i] = 1.0f - class_3532.method_15363((float)(this.frame.row[k] / 6.0f), (float)0.0f, (float)1.0f);
            this.h0[i] = ToolMotes.hash(i, 11);
            this.h1[i] = ToolMotes.hash(i, 12);
            this.h2[i] = ToolMotes.hash(i, 13);
        }
    }

    private void allocate(int n) {
        this.source = new int[n];
        this.main = new boolean[n];
        this.fromTip = new float[n];
        this.state = new byte[n];
        this.waiting = new boolean[n];
        this.place = new int[n];
        this.next = new int[n];
        this.start = new float[n];
        this.time = new float[n];
        this.owner = new boolean[n];
        this.nextOwner = new boolean[n];
        this.wind = new float[n];
        this.bulge = new float[n];
        this.strand = new float[n];
        this.turns = new int[n];
        this.h0 = new float[n];
        this.h1 = new float[n];
        this.h2 = new float[n];
        this.sPos = new float[n * 3];
        this.sVel = new float[n * 3];
        this.sRot = new float[n * 4];
        this.sHalf = new float[n];
        this.sBend = new float[n];
        this.sColor = new int[n];
        this.pos = new float[n * 3];
        this.vel = new float[n * 3];
        this.rot = new float[n * 4];
        this.half = new float[n];
        this.bend = new float[n];
        this.rgb = new int[n];
        this.stiff = new float[n];
        this.sStiff = new float[n];
        this.center = new float[n * 3];
        this.axes = new float[n * 9];
        this.shine = new float[n];
        this.pPos = new float[n * 3];
        this.pRot = new float[n * 4];
        this.pHalf = new float[n];
        this.pReach = new float[n];
        this.pAlong = new float[n];
        this.pColor = new int[n];
        this.pKey = new int[n];
        this.pKind = new byte[n];
        Arrays.fill(this.place, -1);
        Arrays.fill(this.next, -1);
    }

    private void makePlaces(ToolShape shape) {
        this.places = 0;
        float w = this.frame.width;
        float collarTurn = this.firstPerson ? -0.65f * (this.leftHanded ? -1.0f : 1.0f) : 0.0f;
        float cc = class_3532.method_15362((double)collarTurn);
        float nc = class_3532.method_15374((double)collarTurn);
        for (int ring = 0; ring < COLLAR_AT.length; ++ring) {
            for (int c = 0; c < this.frame.width; ++c) {
                for (int d = 0; d < 4; ++d) {
                    float r = (float)c + 0.5f - w * 0.5f;
                    float f = (float)d + 0.5f - 2.0f;
                    boolean corner = !(c != 0 && c != this.frame.width - 1 || d != 0 && d != 3);
                    boolean core = Math.abs(r) < 1.1f && Math.abs(f) < 1.1f;
                    int cell = ring * 16 + c * 4 + d;
                    float keep = COLLAR_FILL[ring] * (core ? 1.6f : (corner ? 0.55f : 1.0f));
                    if (ring > 0 && ToolMotes.hash(cell, 21) > keep) continue;
                    float in = COLLAR_WIDTH[ring];
                    int p = this.addPlace(COLLAR_AT[ring] + (ring == 0 ? 0.0f : 0.35f * (ToolMotes.hash(cell, 22) - 0.5f)), (f * cc - r * nc) * in, (f * nc + r * cc) * in, 0.43f, -1, (byte)0, (float)ring / (float)(COLLAR_AT.length - 1), -1 - cell);
                    float tilt = 1.0f * (ToolMotes.hash(cell, 23) - 0.5f);
                    float axis = ToolMotes.hash(cell, 24) * ((float)Math.PI * 2);
                    this.qa.rotationAxis(tilt, 0.5f, class_3532.method_15362((double)axis), class_3532.method_15374((double)axis));
                    this.qc.rotationAxis(collarTurn, 1.0f, 0.0f, 0.0f).mul((Quaternionfc)this.qa, this.qa);
                    ToolMotes.store(this.pRot, p, this.qa);
                    if (this.places < this.motes) continue;
                    return;
                }
            }
        }
        float pitch = this.firstPerson ? 0.65f : 0.85f;
        float turn = (this.firstPerson ? -1.5314f : (float)Math.PI) * (this.leftHanded ? -1.0f : 1.0f);
        float ct = class_3532.method_15362((double)turn);
        float nt = class_3532.method_15374((double)turn);
        this.qa.rotationAxis(turn, 1.0f, 0.0f, 0.0f).rotateAxis(0.7853982f, 0.0f, 0.0f, 1.0f);
        float root = this.firstPerson ? 2.6000001f : -1.5f;
        int layers = 1;
        Integer[] integerArray = shape.fromHandle();
        int n = integerArray.length;
        for (int i = 0; i < n; ++i) {
            int i2 = integerArray[i];
            for (int layer = 0; layer < layers; ++layer) {
                if (this.places >= this.motes) {
                    return;
                }
                float a = shape.along[i2] * pitch + root;
                float c = shape.across[i2] * pitch;
                float n2 = ((float)layer - (float)(layers - 1) * 0.5f) * pitch;
                int p = this.addPlace(a, c * ct - n2 * nt, c * nt + n2 * ct, pitch * 0.5f * 0.95f, shape.color[i2], shape.head[i2] ? (byte)2 : 1, shape.reach[i2], shape.cell[i2] * layers + layer);
                this.pRot[p * 4] = this.qa.x;
                this.pRot[p * 4 + 1] = this.qa.y;
                this.pRot[p * 4 + 2] = this.qa.z;
                this.pRot[p * 4 + 3] = this.qa.w;
                this.pAlong[p] = shape.along[i2] / shape.length + 0.012f * shape.across[i2];
            }
        }
    }

    private int addPlace(float a, float f, float r, float halfEdge, int color, byte kind, float reach, int key) {
        int p = this.places++;
        this.pPos[p * 3] = a;
        this.pPos[p * 3 + 1] = f;
        this.pPos[p * 3 + 2] = r;
        this.pRot[p * 4 + 3] = 0.0f;
        this.pRot[p * 4 + 2] = 0.0f;
        this.pRot[p * 4 + 1] = 0.0f;
        this.pRot[p * 4] = 0.0f;
        this.pHalf[p] = halfEdge;
        this.pColor[p] = color;
        this.pKind[p] = kind;
        this.pReach[p] = reach;
        this.pAlong[p] = 0.0f;
        this.pKey[p] = key;
        return p;
    }

    private void assign(boolean swap) {
        int p;
        if (this.heldKey.length < this.motes) {
            this.heldKey = new int[this.motes];
        }
        if (!swap) {
            int last = -1;
            for (int m = 0; m < this.motes; ++m) {
                int p2;
                this.next[m] = p2 = (int)((long)m * (long)this.places / (long)this.motes);
                this.nextOwner[m] = p2 != last;
                last = p2;
                this.heldKey[m] = this.pKey[p2];
            }
            return;
        }
        boolean[] taken = new boolean[this.places];
        Integer[] left = new Integer[this.motes];
        int n = 0;
        for (int m = 0; m < this.motes; ++m) {
            boolean kept = false;
            if (this.nextOwner[m]) {
                for (p = 0; p < this.places && !kept; ++p) {
                    if (taken[p] || this.pKey[p] != this.heldKey[m]) continue;
                    taken[p] = true;
                    this.next[m] = p;
                    kept = true;
                }
            }
            if (kept) continue;
            left[n++] = m;
        }
        Arrays.sort(left, 0, n, (a, b) -> {
            int c = Float.compare(this.pos[a * 3], this.pos[b * 3]);
            return c != 0 ? c : Integer.compare(a, b);
        });
        int[] free = new int[this.places];
        int f = 0;
        for (p = 0; p < this.places; ++p) {
            if (taken[p]) continue;
            free[f++] = p;
        }
        int last = -1;
        for (int i = 0; i < n; ++i) {
            int m = left[i];
            int slot = f > 0 ? (int)((long)i * (long)f / (long)n) : -1;
            this.next[m] = slot >= 0 ? free[slot] : (int)((long)m * (long)this.places / (long)this.motes);
            this.nextOwner[m] = slot >= 0 && slot != last;
            last = slot;
        }
        for (int m = 0; m < this.motes; ++m) {
            this.heldKey[m] = this.pKey[this.next[m]];
        }
    }

    private void appear(float now) {
        for (int m = 0; m < this.motes; ++m) {
            this.place[m] = this.next[m];
            this.owner[m] = this.nextOwner[m];
            this.waiting[m] = false;
            this.start[m] = now - 100.0f;
            this.time[m] = 0.0f;
            this.state[m] = 2;
            this.set(m);
        }
    }

    private void returned() {
        Arrays.fill(this.state, (byte)0);
        Arrays.fill(this.waiting, false);
        Arrays.fill(this.hidden, false);
        this.active = false;
    }

    private void goTool(float now) {
        float whole = 1.2f;
        for (int m = 0; m < this.motes; ++m) {
            float land;
            int p = this.next[m];
            float leave = 0.34f * this.fromTip[m] + 0.05f * this.h0[m];
            switch (this.pKind[p]) {
                case 0: {
                    float f = 0.46f + 0.14f * this.pReach[p] + 0.05f * this.h1[m];
                    break;
                }
                case 1: {
                    float f = 0.44f + 0.22f * this.pReach[p] + 0.03f * this.h1[m];
                    break;
                }
                default: {
                    float f = land = 0.72f + 0.25f * this.pReach[p] + 0.03f * this.h1[m];
                }
            }
            if (this.pKind[p] == 0) {
                leave = Math.min(leave, 0.16f + 0.1f * this.h0[m]);
            }
            this.depart(m, now, leave * whole, Math.max(land - leave, 0.26f) * whole, 1.0f, this.pKind[p] == 0 ? 0.35f : (this.pKind[p] == 1 ? 0.6f : 1.0f));
        }
    }

    private void goSwap(float now) {
        float whole = 0.7f;
        for (int m = 0; m < this.motes; ++m) {
            int p = this.next[m];
            if (this.state[m] == 2 && !this.waiting[m] && this.nextOwner[m] == this.owner[m] && this.samePlace(m, p)) {
                this.place[m] = p;
                continue;
            }
            float leave = 0.3f * (1.0f - class_3532.method_15363((float)(this.pos[m * 3] / 14.0f), (float)0.0f, (float)1.0f)) + 0.06f * this.h0[m];
            float land = 0.62f + 0.32f * (this.pKind[p] == 2 ? this.pReach[p] : 0.4f) + 0.06f * this.h1[m];
            this.depart(m, now, leave * whole, Math.max(land - leave, 0.35f) * whole, 1.0f, 0.55f);
        }
    }

    private boolean samePlace(int m, int p) {
        float a = this.pos[m * 3] - this.pPos[p * 3];
        float f = this.pos[m * 3 + 1] - this.pPos[p * 3 + 1];
        float r = this.pos[m * 3 + 2] - this.pPos[p * 3 + 2];
        return a * a + f * f + r * r < 1.0E-4f && (this.pColor[p] < 0 || this.pColor[p] == this.rgb[m]);
    }

    private void goHome(float now, boolean hurry) {
        this.hurried = hurry;
        float whole = hurry ? 0.28f : 0.95f;
        for (int m = 0; m < this.motes; ++m) {
            float land;
            float leave;
            this.next[m] = -1;
            if (this.state[m] == 0) {
                this.waiting[m] = false;
                continue;
            }
            int p = this.place[m];
            if (hurry) {
                leave = 0.12f * this.h0[m];
                land = 0.78f + 0.2f * this.h1[m];
            } else {
                leave = switch (this.pKind[p]) {
                    case 0 -> 0.34f + 0.08f * this.h0[m];
                    case 1 -> 0.4f - 0.18f * this.pReach[p] + 0.03f * this.h0[m];
                    default -> 0.24f * (1.0f - this.pReach[p]) + 0.03f * this.h0[m];
                };
                land = 0.62f + 0.33f * (1.0f - this.fromTip[m]) + 0.04f * this.h1[m];
            }
            this.depart(m, now, leave * whole, Math.max(land - leave, 0.24f) * whole, -1.0f, hurry ? 0.3f : (this.pKind[p] == 0 ? 0.35f : 1.0f));
        }
    }

    private void depart(int m, float now, float wait, float duration, float way, float swirl) {
        if (this.state[m] == 1) {
            duration = Math.max(duration, 0.8f * (wait + duration));
            wait = 0.0f;
        }
        this.waiting[m] = true;
        this.start[m] = now + wait;
        this.time[m] = duration;
        this.wind[m] = way * (this.leftHanded ? -1.0f : 1.0f) * 7.0f * duration * (0.95f + 0.1f * this.h2[m]) * swirl;
        this.bulge[m] = 2.6f * (0.8f + 0.4f * this.h0[m]) * swirl * (this.firstPerson ? 0.85f : 1.0f);
        if (this.next[m] >= 0) {
            float f = this.pPos[this.next[m] * 3 + 1];
            float r = this.pPos[this.next[m] * 3 + 2];
            int n = m;
            this.bulge[n] = this.bulge[n] * class_3532.method_15363((float)(1.1f - class_3532.method_15355((float)(f * f + r * r)) / 6.0f), (float)0.15f, (float)1.0f);
        }
        this.turns[m] = Math.max(1, Math.round(duration * 4.0f * swirl)) * (this.h1[m] < 0.5f ? -1 : 1);
    }

    private void leave(int m, Swarm s, BodyFrame body) {
        this.waiting[m] = false;
        if (this.state[m] == 0) {
            this.homeOf(this.source[m], s, body);
            System.arraycopy(this.live, 0, this.sPos, m * 3, 3);
            System.arraycopy(this.live, 3, this.sRot, m * 4, 4);
            this.sHalf[m] = this.main[m] ? this.live[7] : 0.0f;
            this.sBend[m] = 0.0f;
            this.sStiff[m] = this.next[m] >= 0 && this.pKind[this.next[m]] != 0 ? 1.0f : 0.0f;
            this.sColor[m] = Math.max(0, body.pixelColor(this.source[m]));
            this.sVel[m * 3 + 2] = 0.0f;
            this.sVel[m * 3 + 1] = 0.0f;
            this.sVel[m * 3] = 0.0f;
        } else {
            System.arraycopy(this.pos, m * 3, this.sPos, m * 3, 3);
            System.arraycopy(this.rot, m * 4, this.sRot, m * 4, 4);
            this.sHalf[m] = this.half[m];
            this.sBend[m] = this.bend[m];
            this.sStiff[m] = this.stiff[m];
            this.sColor[m] = this.half[m] <= 0.0f && this.next[m] >= 0 && this.pColor[this.next[m]] >= 0 ? this.pColor[this.next[m]] : this.rgb[m];
            System.arraycopy(this.vel, m * 3, this.sVel, m * 3, 3);
        }
        this.place[m] = this.next[m];
        this.owner[m] = this.nextOwner[m];
        this.state[m] = 1;
        float gap = (float)Math.PI;
        float off = (float)class_3532.method_15349((double)this.sPos[m * 3 + 2], (double)this.sPos[m * 3 + 1]) - 0.35f * this.sPos[m * 3];
        off -= gap * (float)Math.round(off / gap);
        this.strand[m] = -off * 0.75f * Math.min(1.0f, Math.abs(this.wind[m]) / 2.0f);
    }

    private void fly(int i, Swarm s, BodyFrame body, Swarm.Motion m) {
        int goalColor;
        float goalHalf;
        float gr;
        float gf;
        float ga;
        float t = m.time - this.start[i];
        float p = class_3532.method_15363((float)(t / this.time[i]), (float)0.0f, (float)1.0f);
        int to = this.place[i];
        if (to >= 0) {
            ga = this.pPos[to * 3];
            gf = this.pPos[to * 3 + 1];
            gr = this.pPos[to * 3 + 2];
            this.qb.set(this.pRot[to * 4], this.pRot[to * 4 + 1], this.pRot[to * 4 + 2], this.pRot[to * 4 + 3]);
            goalHalf = this.owner[i] ? this.pHalf[to] : 0.0f;
            goalColor = this.pColor[to] >= 0 ? this.pColor[to] : Math.max(0, body.pixelColor(this.source[i]));
        } else {
            this.homeOf(this.source[i], s, body);
            ga = this.live[0];
            gf = this.live[1];
            gr = this.live[2];
            this.qb.set(this.live[3], this.live[4], this.live[5], this.live[6]);
            goalHalf = this.main[i] ? this.live[7] : 0.0f;
            goalColor = Math.max(0, body.pixelColor(this.source[i]));
        }
        float early = (float)Math.pow(p, 0.65f);
        float ease = ToolMotes.smoother(early);
        float land = class_3532.method_15363((float)((p - 0.72f) / 0.28f), (float)0.0f, (float)1.0f);
        float over = 16.0f * land * land * (1.0f - land) * (1.0f - land);
        float e = ease + 0.05f * over;
        float w1 = this.wind[i] * ease;
        float w2 = -this.wind[i] * (1.0f - ease);
        float c1 = class_3532.method_15362((double)w1);
        float n1 = class_3532.method_15374((double)w1);
        float c2 = class_3532.method_15362((double)w2);
        float n2 = class_3532.method_15374((double)w2);
        float sf = this.sPos[i * 3 + 1];
        float sr = this.sPos[i * 3 + 2];
        float f1 = sf * c1 - sr * n1;
        float r1 = sf * n1 + sr * c1;
        float f2 = gf * c2 - gr * n2;
        float r2 = gf * n2 + gr * c2;
        float f = f1 + (f2 - f1) * e;
        float r = r1 + (r2 - r1) * e;
        float way = class_3532.method_15374((double)((float)Math.PI * early));
        way *= way;
        float cg = class_3532.method_15362((double)(this.strand[i] * way));
        float ng = class_3532.method_15374((double)(this.strand[i] * way));
        float gf1 = f * cg - r * ng;
        r = f * ng + r * cg;
        f = gf1;
        gf1 = f1 * cg - r1 * ng;
        r1 = f1 * ng + r1 * cg;
        f1 = gf1;
        float radius = class_3532.method_15355((float)(f1 * f1 + r1 * r1));
        float swing = way * this.bulge[i];
        if (radius > 0.3f) {
            f += f1 / radius * swing;
            r += r1 / radius * swing;
        } else {
            float angle = this.h2[i] * ((float)Math.PI * 2) + w1;
            f += class_3532.method_15362((double)angle) * swing;
            r += class_3532.method_15374((double)angle) * swing;
        }
        float a = this.sPos[i * 3] + (ga - this.sPos[i * 3]) * e;
        float drift = t * (float)Math.exp(-t / 0.07f) * (1.0f - ease);
        a += this.sVel[i * 3] * drift;
        f += this.sVel[i * 3 + 1] * drift;
        r += this.sVel[i * 3 + 2] * drift;
        float step = m.time - this.lastTime;
        if (step > 0.0f) {
            float va = (a - this.pos[i * 3]) / step;
            float vf = (f - this.pos[i * 3 + 1]) / step;
            float vr = (r - this.pos[i * 3 + 2]) / step;
            if (t > step * 1.5f) {
                this.vel[i * 3] = va;
                this.vel[i * 3 + 1] = vf;
                this.vel[i * 3 + 2] = vr;
                this.fastest = Math.max(this.fastest, class_3532.method_15355((float)(va * va + vf * vf + vr * vr)));
            }
        }
        this.pos[i * 3] = a;
        this.pos[i * 3 + 1] = f;
        this.pos[i * 3 + 2] = r;
        this.qa.set(this.sRot[i * 4], this.sRot[i * 4 + 1], this.sRot[i * 4 + 2], this.sRot[i * 4 + 3]);
        this.qa.slerp((Quaternionfc)this.qb, ease);
        float tumble = (float)this.turns[i] * 1.5707964f * ease;
        int axis = (int)(this.h1[i] * 2.999f);
        this.qc.rotationAxis(tumble, axis == 0 ? 1.0f : 0.0f, axis == 1 ? 1.0f : 0.0f, axis == 2 ? 1.0f : 0.0f);
        this.qa.mul((Quaternionfc)this.qc);
        ToolMotes.store(this.rot, i, this.qa);
        float grow = this.sHalf[i] <= 0.0f ? ToolMotes.smooth(class_3532.method_15363((float)(p / 0.45f), (float)0.0f, (float)1.0f)) : (goalHalf <= 0.0f ? ToolMotes.smooth(class_3532.method_15363((float)((p - 0.6f) / 0.4f), (float)0.0f, (float)1.0f)) : ease);
        float dip = class_3532.method_15374((double)((float)Math.PI * p));
        this.half[i] = class_3532.method_16439((float)grow, (float)this.sHalf[i], (float)goalHalf) * (1.0f - 0.12f * dip * dip + 0.22f * over);
        this.rgb[i] = ToolMotes.mix(this.sColor[i], goalColor, ToolMotes.smooth(class_3532.method_15363((float)((p - 0.5f) / 0.22f), (float)0.0f, (float)1.0f)));
        this.bend[i] = class_3532.method_16439((float)ease, (float)this.sBend[i], (float)(to >= 0 ? 1.0f : 0.0f));
        float f3 = to >= 0 ? class_3532.method_16439((float)ease, (float)this.sStiff[i], (float)(this.pKind[to] == 0 ? 0.0f : 1.0f)) : (this.stiff[i] = this.sStiff[i]);
        if (p >= 1.0f) {
            if (to >= 0) {
                this.state[i] = 2;
                this.set(i);
            } else {
                this.state[i] = 0;
            }
        }
    }

    private void set(int m) {
        int p = this.place[m];
        System.arraycopy(this.pPos, p * 3, this.pos, m * 3, 3);
        System.arraycopy(this.pRot, p * 4, this.rot, m * 4, 4);
        this.vel[m * 3 + 2] = 0.0f;
        this.vel[m * 3 + 1] = 0.0f;
        this.vel[m * 3] = 0.0f;
        this.half[m] = this.owner[m] ? this.pHalf[p] : 0.0f;
        this.bend[m] = 1.0f;
        float f = this.stiff[m] = this.pKind[p] == 0 ? 0.0f : 1.0f;
        if (this.pColor[p] >= 0) {
            this.rgb[m] = this.pColor[p];
        } else {
            this.colorPending = true;
        }
    }

    private void homeOf(int k, Swarm s, BodyFrame body) {
        float pin = s.pin[k];
        float form = s.form[k];
        float edge = class_3532.method_16439((float)form, (float)1.0f, (float)(0.78f * (0.85f + 0.3f * s.r0[k]) * s.scale[k])) * 0.5f;
        float sink = edge * class_3532.method_16439((float)form, (float)0.02f, (float)1.0f);
        float dx = class_3532.method_16439((float)pin, (float)s.px[k], (float)s.tx[k]) - body.nx[k] * sink - this.ex;
        float dy = class_3532.method_16439((float)pin, (float)s.py[k], (float)s.ty[k]) - body.ny[k] * sink - this.ey;
        float dz = class_3532.method_16439((float)pin, (float)s.pz[k], (float)s.tz[k]) - body.nz[k] * sink - this.ez;
        for (int i = 0; i < 3; ++i) {
            this.live[i] = (dx * this.basis[i * 3] + dy * this.basis[i * 3 + 1] + dz * this.basis[i * 3 + 2]) / this.px;
        }
        float angle = s.spin[k] * (1.0f - pin);
        this.qc.rotationAxis(angle, s.spinX[k], s.spinY[k], s.spinZ[k]);
        this.vec.set(body.ux[k], body.uy[k], body.uz[k]);
        float length = this.vec.length() + 1.0E-9f;
        this.vec.div(length).rotate((Quaternionfc)this.qc);
        this.toArm(this.vec);
        float ua = this.vec.x;
        float uf = this.vec.y;
        float ur = this.vec.z;
        this.vec.set(body.vx[k], body.vy[k], body.vz[k]).normalize().rotate((Quaternionfc)this.qc);
        this.toArm(this.vec);
        this.matrix.setColumn(0, ua, uf, ur);
        this.matrix.setColumn(1, this.vec.x, this.vec.y, this.vec.z);
        this.matrix.setColumn(2, uf * this.vec.z - ur * this.vec.y, ur * this.vec.x - ua * this.vec.z, ua * this.vec.y - uf * this.vec.x);
        this.qc.setFromNormalized((Matrix3fc)this.matrix);
        this.live[3] = this.qc.x;
        this.live[4] = this.qc.y;
        this.live[5] = this.qc.z;
        this.live[6] = this.qc.w;
        this.live[7] = edge * length / this.px;
    }

    private void toArm(Vector3f v) {
        v.set(v.x * this.basis[0] + v.y * this.basis[1] + v.z * this.basis[2], v.x * this.basis[3] + v.y * this.basis[4] + v.z * this.basis[5], v.x * this.basis[6] + v.y * this.basis[7] + v.z * this.basis[8]);
    }

    private void followArm(Swarm s, BodyFrame body, float dt) {
        float ease;
        float lx = 0.0f;
        float ly = 0.0f;
        float lz = 0.0f;
        float lw = 0.0f;
        float hx = 0.0f;
        float hy = 0.0f;
        float hz = 0.0f;
        float hw = 0.0f;
        for (int k = 0; k < this.size; ++k) {
            if (this.frame.part[k] != 1) continue;
            float hold = class_3532.method_15363((float)((s.cohesion[k] - 0.4f) / 0.5f), (float)0.0f, (float)1.0f);
            hold = hold * hold + 0.001f;
            float pin = s.pin[k];
            float dx = (class_3532.method_16439((float)pin, (float)s.px[k], (float)s.tx[k]) - body.cx[k]) * hold;
            float dy = (class_3532.method_16439((float)pin, (float)s.py[k], (float)s.ty[k]) - body.cy[k]) * hold;
            float dz = (class_3532.method_16439((float)pin, (float)s.pz[k], (float)s.tz[k]) - body.cz[k]) * hold;
            if (this.frame.row[k] > 0.5f) {
                lx += dx;
                ly += dy;
                lz += dz;
                lw += hold;
                continue;
            }
            hx += dx;
            hy += dy;
            hz += dz;
            hw += hold;
        }
        boolean first = this.lastTime == 0.0f;
        float f = ease = first ? 1.0f : 1.0f - (float)Math.exp(-dt / 0.02f);
        if (lw > 0.0f) {
            this.lagLow[0] = this.lagLow[0] + (lx / lw - this.lagLow[0]) * ease;
            this.lagLow[1] = this.lagLow[1] + (ly / lw - this.lagLow[1]) * ease;
            this.lagLow[2] = this.lagLow[2] + (lz / lw - this.lagLow[2]) * ease;
        }
        if (hw > 0.0f) {
            this.lagHigh[0] = this.lagHigh[0] + (hx / hw - this.lagHigh[0]) * ease;
            this.lagHigh[1] = this.lagHigh[1] + (hy / hw - this.lagHigh[1]) * ease;
            this.lagHigh[2] = this.lagHigh[2] + (hz / hw - this.lagHigh[2]) * ease;
        }
        this.px = this.frame.pixel;
        float tx = this.lagLow[0] - this.lagHigh[0];
        float ty = this.lagLow[1] - this.lagHigh[1];
        float tz = this.lagLow[2] - this.lagHigh[2];
        this.ex = this.frame.x + this.lagLow[0] + tx * 0.5f;
        this.ey = this.frame.y + this.lagLow[1] + ty * 0.5f;
        this.ez = this.frame.z + this.lagLow[2] + tz * 0.5f;
        float ax = this.frame.ax * 3.0f * this.px + tx;
        float ay = this.frame.ay * 3.0f * this.px + ty;
        float az = this.frame.az * 3.0f * this.px + tz;
        float length = class_3532.method_15355((float)(ax * ax + ay * ay + az * az)) + 1.0E-9f;
        this.qc.rotationTo(this.frame.ax, this.frame.ay, this.frame.az, ax /= length, ay /= length, az /= length);
        this.vec.set(this.frame.fx, this.frame.fy, this.frame.fz).rotate((Quaternionfc)this.qc);
        this.basis[0] = ax;
        this.basis[1] = ay;
        this.basis[2] = az;
        this.basis[3] = this.vec.x;
        this.basis[4] = this.vec.y;
        this.basis[5] = this.vec.z;
        this.basis[6] = ay * this.vec.z - az * this.vec.y;
        this.basis[7] = az * this.vec.x - ax * this.vec.z;
        this.basis[8] = ax * this.vec.y - ay * this.vec.x;
        if (this.colorPending) {
            this.colorPending = false;
            for (int m = 0; m < this.motes; ++m) {
                if (this.state[m] != 2 || this.pColor[this.place[m]] >= 0) continue;
                this.rgb[m] = Math.max(0, body.pixelColor(this.source[m]));
            }
        }
    }

    private void draw(Swarm.Motion motion) {
        float tilt = this.firstPerson ? 0.8878f : 1.7105f;
        float side = (this.firstPerson ? 1.1023f : 0.0f) * (this.leftHanded ? -1.0f : 1.0f);
        float collarTilt = this.firstPerson ? 0.12f : tilt;
        float root = this.firstPerson ? 2.9f : 0.0f;
        float tf = class_3532.method_15362((double)side);
        float tr = class_3532.method_15374((double)side);
        float glint = this.tool.isTool() ? (motion.time - this.completeAt) / 0.45f : -1.0f;
        for (int m = 0; m < this.motes; ++m) {
            if (this.state[m] == 0) continue;
            float a = this.pos[m * 3];
            float f = this.pos[m * 3 + 1];
            float r = this.pos[m * 3 + 2];
            this.qa.set(this.rot[m * 4], this.rot[m * 4 + 1], this.rot[m * 4 + 2], this.rot[m * 4 + 3]);
            float angle = this.bend[m] * class_3532.method_16439((float)this.stiff[m], (float)(collarTilt * ToolMotes.smooth(class_3532.method_15363((float)(a / 3.0f), (float)0.0f, (float)1.0f))), (float)tilt);
            if (angle != 0.0f) {
                float c = class_3532.method_15362((double)angle);
                float n = class_3532.method_15374((double)angle);
                float along = f * tf + r * tr;
                float across = r * tf - f * tr;
                float pivot = root * this.stiff[m];
                float past = a - pivot;
                a = pivot + past * c - along * n;
                along = past * n + along * c;
                f = along * tf - across * tr;
                r = along * tr + across * tf;
                this.qc.rotationAxis(angle, 0.0f, -tr, tf);
                this.qc.mul((Quaternionfc)this.qa, this.qa);
            }
            for (int i = 0; i < 3; ++i) {
                this.center[m * 3 + i] = (i == 0 ? this.ex : (i == 1 ? this.ey : this.ez)) + (a * this.basis[i] + f * this.basis[3 + i] + r * this.basis[6 + i]) * this.px;
            }
            float edge = this.half[m] * this.px * motion.scale;
            this.matrix.set((Quaternionfc)this.qa);
            for (int axis = 0; axis < 3; ++axis) {
                float va = this.matrix.get(axis, 0);
                float vf = this.matrix.get(axis, 1);
                float vr = this.matrix.get(axis, 2);
                for (int i = 0; i < 3; ++i) {
                    this.axes[m * 9 + axis * 3 + i] = (va * this.basis[i] + vf * this.basis[3 + i] + vr * this.basis[6 + i]) * edge;
                }
            }
            this.shine[m] = 0.0f;
            if (!(glint > 0.0f) || !(glint < 1.0f) || this.state[m] != 2 || this.pKind[this.place[m]] != 2) continue;
            float off = (this.pAlong[this.place[m]] - class_3532.method_16439((float)glint, (float)0.15f, (float)1.2f)) / 0.05f;
            this.shine[m] = (float)Math.exp(-off * off) * (1.0f - glint * 0.5f);
        }
    }

    private static void store(float[] out, int m, Quaternionf q) {
        out[m * 4] = q.x;
        out[m * 4 + 1] = q.y;
        out[m * 4 + 2] = q.z;
        out[m * 4 + 3] = q.w;
    }

    private static int mix(int a, int b, float t) {
        if (t <= 0.0f) {
            return a;
        }
        if (t >= 1.0f) {
            return b;
        }
        int r = Math.round(class_3532.method_16439((float)t, (float)(a >> 16 & 0xFF), (float)(b >> 16 & 0xFF)));
        int g = Math.round(class_3532.method_16439((float)t, (float)(a >> 8 & 0xFF), (float)(b >> 8 & 0xFF)));
        return r << 16 | g << 8 | Math.round(class_3532.method_16439((float)t, (float)(a & 0xFF), (float)(b & 0xFF)));
    }

    private static float smooth(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    private static float smoother(float t) {
        return t * t * t * (t * (t * 6.0f - 15.0f) + 10.0f);
    }

    private static float hash(int k, int salt) {
        int h = k * -1640531535 + salt * -2048144777;
        h ^= h >>> 15;
        h *= 739982445;
        h ^= h >>> 12;
        h *= 695872825;
        h ^= h >>> 15;
        return (float)(h >>> 8) / 1.6777216E7f;
    }
}

