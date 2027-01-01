/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3532
 */
package fr.skindeep.client.swarm;

import fr.skindeep.client.swarm.BodyFrame;
import fr.skindeep.client.swarm.Flock;
import fr.skindeep.client.swarm.Funnel;
import fr.skindeep.client.swarm.Swarm;
import net.minecraft.class_3532;

public final class Flight {
    private static final byte WAITING = 0;
    private static final byte FLYING = 1;
    private static final byte LANDED = 2;
    float destX;
    float destY;
    float destZ;
    private final float[] departAt;
    private final float[] duration;
    private final float[] sx;
    private final float[] sy;
    private final float[] sz;
    private final byte[] state;
    private final float lastArrival;
    private final Funnel funnel;
    private final Flock flock;
    private float glideFrom;
    private final float[] place = new float[3];

    private Flight(int size, float lastArrival, float[] departAt, float[] duration, Funnel funnel, Flock flock) {
        this.departAt = departAt;
        this.duration = duration;
        this.lastArrival = lastArrival;
        this.funnel = funnel;
        this.flock = flock;
        this.sx = new float[size];
        this.sy = new float[size];
        this.sz = new float[size];
        this.state = new byte[size];
    }

    static Flight plan(Swarm swarm, BodyFrame body, float time, float dx, float dy, float dz, float hx, float hy, float hz) {
        int n = swarm.size;
        float[] departAt = new float[n];
        float[] duration = new float[n];
        Flock flock = Flock.plan(swarm, body, time, dx, dy, dz, hx, hy, hz, departAt, duration);
        float last = time;
        for (int k = 0; k < n; ++k) {
            last = Math.max(last, departAt[k] + duration[k]);
        }
        Flight flight = new Flight(n, last, departAt, duration, null, flock);
        flight.destX = dx;
        flight.destY = dy;
        flight.destZ = dz;
        return flight;
    }

    static Flight squeeze(Swarm swarm, BodyFrame body, float time, float dx, float dy, float dz, float[] holes, float dirX, float dirZ, float depth) {
        int n = swarm.size;
        float[] departAt = new float[n];
        float[] duration = new float[n];
        Funnel funnel = Funnel.plan(swarm, body, time, holes, dirX, dirZ, depth, dx, dy, dz, departAt, duration);
        float last = time;
        for (int k = 0; k < n; ++k) {
            last = Math.max(last, departAt[k] + duration[k]);
        }
        Flight flight = new Flight(n, last, departAt, duration, funnel, null);
        flight.glideFrom = funnel.firstOut(departAt);
        flight.destX = dx;
        flight.destY = dy;
        flight.destZ = dz;
        return flight;
    }

    public static float departDelay(float shareFromHand) {
        return 0.6f * shareFromHand;
    }

    float cameraGlide(float time) {
        if (this.flock != null) {
            return this.flock.cameraTravel(time);
        }
        float span = Math.max(0.001f, this.lastArrival - this.glideFrom);
        return Swarm.smooth(class_3532.method_15363((float)((time - this.glideFrom) / span), (float)0.0f, (float)1.0f));
    }

    void cameraArc(float glide, float[] out) {
        if (this.flock != null) {
            this.flock.cameraArc(glide, out);
        } else {
            out[2] = 0.0f;
            out[1] = 0.0f;
            out[0] = 0.0f;
        }
    }

    boolean squeeze() {
        return this.funnel != null;
    }

    boolean departed(int k) {
        return this.state[k] != 0;
    }

    boolean aimsAtDestination(int k, float time) {
        return this.state[k] != 0 || time >= this.departAt[k];
    }

    public boolean allLanded(float time) {
        return time >= this.lastArrival;
    }

    boolean reached() {
        return this.destX * this.destX + this.destY * this.destY + this.destZ * this.destZ < 0.25f;
    }

    void followAnchor(float mx, float my, float mz) {
        this.destX -= mx;
        this.destY -= my;
        this.destZ -= mz;
        if (this.funnel != null) {
            this.funnel.followAnchor(mx, my, mz);
        }
        if (this.flock != null) {
            this.flock.followAnchor(mx, my, mz);
        }
        for (int k = 0; k < this.state.length; ++k) {
            if (this.state[k] != 1) continue;
            int n = k;
            this.sx[n] = this.sx[n] - mx;
            int n2 = k;
            this.sy[n2] = this.sy[n2] - my;
            int n3 = k;
            this.sz[n3] = this.sz[n3] - mz;
        }
    }

    boolean fly(Swarm s, int k, float time, float dt) {
        float u;
        if (this.state[k] == 2 || time < this.departAt[k]) {
            return false;
        }
        if (this.state[k] == 0) {
            this.depart(s, k);
        }
        if ((u = (time - this.departAt[k]) / this.duration[k]) >= 1.0f) {
            this.state[k] = 2;
            s.cohesion[k] = 0.35f;
            s.holdUntil[k] = time;
            return false;
        }
        if (this.funnel != null) {
            this.funnel.place(s, k, time, this.departAt[k], this.sx[k], this.sy[k], this.sz[k], this.place);
        } else {
            this.flock.place(s, k, time, this.sx[k], this.sy[k], this.sz[k], this.place);
        }
        Flight.moveTo(s, k, this.place[0], this.place[1], this.place[2], dt);
        return true;
    }

    private static void moveTo(Swarm s, int k, float x, float y, float z, float dt) {
        if (dt > 0.0f) {
            s.vx[k] = (x - s.px[k]) / dt;
            s.vy[k] = (y - s.py[k]) / dt;
            s.vz[k] = (z - s.pz[k]) / dt;
        }
        s.px[k] = x;
        s.py[k] = y;
        s.pz[k] = z;
    }

    private void depart(Swarm s, int k) {
        this.state[k] = 1;
        float px = class_3532.method_16439((float)s.pin[k], (float)s.px[k], (float)(s.tx[k] - this.destX));
        float py = class_3532.method_16439((float)s.pin[k], (float)s.py[k], (float)(s.ty[k] - this.destY));
        float pz = class_3532.method_16439((float)s.pin[k], (float)s.pz[k], (float)(s.tz[k] - this.destZ));
        s.px[k] = this.sx[k] = px;
        s.py[k] = this.sy[k] = py;
        s.pz[k] = this.sz[k] = pz;
        s.pin[k] = 0.0f;
        s.cohesion[k] = 0.0f;
    }
}

