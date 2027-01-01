/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_11909
 *  net.minecraft.class_124
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  net.minecraft.class_156
 *  net.minecraft.class_1657
 *  net.minecraft.class_1937
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_3414
 *  net.minecraft.class_3417
 *  net.minecraft.class_3532
 *  net.minecraft.class_437
 *  net.minecraft.class_5250
 *  net.minecraft.class_5348
 *  net.minecraft.class_5481
 *  net.minecraft.class_7923
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.gui;

import fr.skindeep.ability.Abilities;
import fr.skindeep.ability.Ability;
import fr.skindeep.client.ability.ClientAbilities;
import fr.skindeep.client.gui.Canvas;
import fr.skindeep.client.gui.SkillTreeScreen;
import fr.skindeep.client.mob.MobLook;
import fr.skindeep.client.power.LocalPower;
import fr.skindeep.network.MobForm;
import fr.skindeep.network.PowerState;
import fr.skindeep.power.MobAction;
import fr.skindeep.power.MobTraits;
import fr.skindeep.power.PowerHitbox;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_124;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_156;
import net.minecraft.class_1657;
import net.minecraft.class_1937;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_3414;
import net.minecraft.class_3417;
import net.minecraft.class_3532;
import net.minecraft.class_437;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_5481;
import net.minecraft.class_7923;
import org.jetbrains.annotations.Nullable;

public final class FormsScreen
extends class_437 {
    private static final int HEADER = 20;
    private static final int FOOTER = 20;
    private static final int CARD_W = 52;
    private static final int CARD_H = 64;
    private static final int VIEW_H = 48;
    private static final int GAP = 6;
    private static final String ELLIPSIS = "\u2026";
    private static final int SEARCH_MAX = 32;
    private static final int KEY_BACKSPACE = 259;
    private static int seen;
    @Nullable
    private final class_437 parent;
    private final List<Card> cards = new ArrayList<Card>();
    private final List<Card> shown = new ArrayList<Card>();
    private String query = "";
    private boolean searching = true;
    private int searchX;
    private int searchY;
    private int searchW;
    private int searchH;
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;
    private int areaX;
    private int areaY;
    private int areaW;
    private int areaH;
    private int columns;
    private int visibleRows;
    private int gridX;
    private int scroll;
    private int hovered = -1;
    private int shaken = -1;
    private float shake;
    private long lastFrame;
    private float time;

    public FormsScreen(@Nullable class_437 parent) {
        super((class_2561)class_2561.method_43471((String)"skindeep.forms.title"));
        this.parent = parent;
    }

    public static boolean somethingNew() {
        return ClientAbilities.forms().size() > seen;
    }

    protected void method_25426() {
        seen = ClientAbilities.forms().size();
        this.panelW = Math.min(this.field_22789 - 16, 340);
        this.panelH = Math.min(this.field_22790 - 16, 232);
        this.panelX = (this.field_22789 - this.panelW) / 2;
        this.panelY = (this.field_22790 - this.panelH) / 2;
        this.areaX = this.panelX + 6;
        this.areaY = this.panelY + 20 + 2;
        this.areaW = this.panelW - 12;
        this.areaH = this.panelH - 20 - 20 - 6;
        this.columns = Math.max(1, (this.areaW - 6) / 58);
        this.visibleRows = Math.max(1, (this.areaH - 6) / 70);
        this.gridX = this.areaX + (this.areaW - (this.columns * 58 - 6)) / 2;
        if (this.cards.isEmpty()) {
            this.buildCards();
        }
        this.filter();
        this.textInput(this.searching);
        this.scroll = class_3532.method_15340((int)this.scroll, (int)0, (int)this.maxScroll());
    }

    private void buildCards() {
        this.cards.add(new Card(null, (class_1309)this.field_22787.field_1724, (class_2561)class_2561.method_43471((String)"skindeep.forms.swarm")));
        ArrayList<Card> mobs = new ArrayList<Card>();
        for (String id : ClientAbilities.forms()) {
            class_1309 sample;
            class_1299 type = class_7923.field_41177.method_10220().filter(t -> class_7923.field_41177.method_10221(t).toString().equals(id)).findFirst().orElse(null);
            if (type == null) continue;
            class_1309 class_13092 = sample = this.field_22787.field_1687 != null ? MobLook.sample(type, (class_1937)this.field_22787.field_1687) : null;
            if (sample == null) continue;
            mobs.add(new Card(type, sample, type.method_5897()));
        }
        mobs.sort(Comparator.comparing(card -> card.name().getString()));
        this.cards.addAll(mobs);
    }

    private void filter() {
        this.shown.clear();
        String needle = this.query.trim().toLowerCase(Locale.ROOT);
        for (Card card : this.cards) {
            if (!needle.isEmpty() && !card.name().getString().toLowerCase(Locale.ROOT).contains(needle) && (card.type() == null || !FormsScreen.idOf(card.type()).contains(needle))) continue;
            this.shown.add(card);
        }
        this.scroll = class_3532.method_15340((int)this.scroll, (int)0, (int)this.maxScroll());
    }

    private void setQuery(String text) {
        if (text.equals(this.query)) {
            return;
        }
        this.query = text;
        this.scroll = 0;
        this.filter();
    }

    private int rows() {
        return (this.shown.size() + this.columns - 1) / this.columns;
    }

    private int maxScroll() {
        return Math.max(0, this.rows() - this.visibleRows);
    }

    private int[] cardAt(int index) {
        int row = index / this.columns - this.scroll;
        int column = index % this.columns;
        return new int[]{this.gridX + column * 58, this.areaY + 6 + row * 70};
    }

    private boolean visible(int index) {
        int row = index / this.columns - this.scroll;
        return row >= 0 && row < this.visibleRows;
    }

    private int cardUnder(double x, double y) {
        for (int i = 0; i < this.shown.size(); ++i) {
            int[] at;
            if (!this.visible(i) || !(x >= (double)(at = this.cardAt(i))[0]) || !(x < (double)(at[0] + 52)) || !(y >= (double)at[1]) || !(y < (double)(at[1] + 64))) continue;
            return i;
        }
        return -1;
    }

    private State state(Card card) {
        boolean current;
        PowerState now = this.field_22787.field_1724 != null ? PowerHitbox.stateOf((class_1657)this.field_22787.field_1724) : null;
        class_1299<?> pending = LocalPower.pendingForm();
        boolean bl = card.type() == null ? now != null && now.swarm() && now.mob() == null && pending == null : (current = pending == card.type() || pending == null && now != null && now.mob() != null && now.mob().type() == card.type());
        if (current) {
            return State.CURRENT;
        }
        Ability needed = card.type() == null ? Ability.SWARM : Ability.MOB;
        return this.field_22787.field_1724 != null && Abilities.allows((class_1657)this.field_22787.field_1724, needed) ? State.AVAILABLE : State.LOCKED;
    }

    private boolean pressed(double x, double y, int button) {
        boolean onSearch;
        if (button != 0) {
            return false;
        }
        boolean bl = onSearch = x >= (double)this.searchX && x < (double)(this.searchX + this.searchW) && y >= (double)this.searchY && y < (double)(this.searchY + this.searchH);
        if (onSearch != this.searching) {
            this.textInput(onSearch);
        }
        this.searching = onSearch;
        if (onSearch) {
            return true;
        }
        int index = this.cardUnder(x, y);
        if (index < 0) {
            return false;
        }
        this.choose(index);
        return true;
    }

    private void choose(int index) {
        Card card = this.shown.get(index);
        State state = this.state(card);
        if (state == State.CURRENT) {
            this.sound((class_3414)class_3417.field_15015.comp_349(), 0.7f, 0.3f);
            return;
        }
        if (state == State.LOCKED || this.field_22787.field_1724 == null) {
            this.shaken = index;
            this.shake = 0.3f;
            this.sound((class_3414)class_3417.field_14624.comp_349(), 0.7f, 0.6f);
            return;
        }
        LocalPower.requestForm(this.field_22787.field_1724, card.type());
        this.sound(class_3417.field_14941, 1.2f, 0.5f);
        this.field_22787.method_1507(null);
    }

    private boolean scrolled(double amount) {
        int before = this.scroll;
        this.scroll = class_3532.method_15340((int)(this.scroll - (int)Math.signum(amount)), (int)0, (int)this.maxScroll());
        return this.scroll != before;
    }

    private boolean typed(int codepoint) {
        if (!this.searching || codepoint < 32 || codepoint == 127 || codepoint == 167) {
            return false;
        }
        if (this.query.length() < 32) {
            this.setQuery(this.query + new String(Character.toChars(codepoint)));
        }
        return true;
    }

    private boolean searchKey(int key, boolean inventoryKey) {
        if (!this.searching) {
            return false;
        }
        if (key == 259) {
            if (!this.query.isEmpty()) {
                this.setQuery(this.query.substring(0, this.query.offsetByCodePoints(this.query.length(), -1)));
            }
            return true;
        }
        return inventoryKey;
    }

    private void sound(class_3414 event, float pitch, float volume) {
        this.field_22787.method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)event, (float)pitch, (float)volume));
    }

    private void draw(Canvas canvas, int mouseX, int mouseY) {
        int i;
        long now = class_156.method_658();
        float dt = this.lastFrame == 0L ? 0.0f : class_3532.method_15363((float)((float)(now - this.lastFrame) / 1000.0f), (float)0.0f, (float)0.1f);
        this.lastFrame = now;
        this.time += dt;
        this.shake = Math.max(0.0f, this.shake - dt);
        this.hovered = this.cardUnder(mouseX, mouseY);
        this.drawPanel(canvas);
        SkillTreeScreen.voxelField(canvas, this.areaX, this.areaY, this.areaW, this.areaH, this.time);
        canvas.clip(this.areaX, this.areaY, this.areaX + this.areaW, this.areaY + this.areaH);
        for (i = 0; i < this.shown.size(); ++i) {
            if (!this.visible(i)) continue;
            this.drawCard(canvas, i, mouseX, mouseY);
        }
        canvas.unclip();
        canvas.raise();
        for (i = 0; i < this.shown.size(); ++i) {
            if (!this.visible(i)) continue;
            this.drawCardOverlay(canvas, i);
        }
        if (this.cards.size() == 1) {
            this.drawEmpty(canvas, (class_2561)class_2561.method_43471((String)"skindeep.forms.none"));
        } else if (this.shown.isEmpty()) {
            this.drawEmpty(canvas, (class_2561)class_2561.method_43469((String)"skindeep.forms.no_match", (Object[])new Object[]{this.query}));
        }
        this.drawScrollBar(canvas);
        this.drawHeader(canvas);
        this.drawFooter(canvas);
        canvas.raise();
        if (this.hovered >= 0) {
            this.drawCardBox(canvas, this.hovered);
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

    private int[] shaken(int index, int[] at) {
        if (index != this.shaken || this.shake <= 0.0f) {
            return at;
        }
        return new int[]{at[0] + Math.round((float)Math.sin(this.time * 70.0f) * 2.0f * this.shake / 0.3f), at[1]};
    }

    private void drawCard(Canvas canvas, int index, int mouseX, int mouseY) {
        int light;
        int fill;
        Card card = this.shown.get(index);
        int[] at = this.shaken(index, this.cardAt(index));
        int x = at[0];
        int y = at[1];
        State state = this.state(card);
        if (state == State.CURRENT) {
            float pulse = 0.5f + 0.5f * (float)Math.sin(this.time * 3.0f);
            canvas.frame(x - 2, y - 2, 56, 68, SkillTreeScreen.alpha(-12454, 0.15f + 0.25f * pulse));
            canvas.frame(x - 1, y - 1, 54, 66, SkillTreeScreen.alpha(-12454, 0.35f + 0.35f * pulse));
        }
        boolean hot = index == this.hovered && state == State.AVAILABLE;
        int dark = switch (state.ordinal()) {
            case 0 -> {
                fill = -11650542;
                light = -9096;
                yield -8760832;
            }
            case 1 -> {
                fill = hot ? -13882312 : -14408660;
                light = hot ? -4934456 : -7697768;
                yield -13882314;
            }
            default -> {
                fill = -15527144;
                light = -13092798;
                yield -16053490;
            }
        };
        canvas.frame(x, y, 52, 64, -16777216);
        canvas.fill(x + 1, y + 1, x + 52 - 1, y + 64 - 1, fill);
        SkillTreeScreen.bevel(canvas, x + 1, y + 1, 50, 62, light, dark);
        int wx = x + 3;
        int wy = y + 3;
        int ww = 46;
        int wh = 45;
        canvas.fill(wx, wy, wx + ww, wy + wh, -16053488);
        SkillTreeScreen.bevel(canvas, wx, wy, ww, wh, -16448249, -12961208);
        class_1309 sample = card.sample();
        if (sample != null) {
            int boxW = ww - 4;
            int boxH = wh - 4;
            float h = Math.max(sample.method_17682(), 0.3f);
            float w = Math.max(sample.method_17681(), 0.3f);
            int scale = Math.round(class_3532.method_15363((float)Math.min((float)(boxH - 4) / h, (float)boxW / (w * 1.5f)), (float)2.0f, (float)40.0f));
            canvas.entity(sample, wx + 2, wy + 2, wx + 2 + boxW, wy + 2 + boxH, scale, mouseX, mouseY);
        }
        Object name = card.name().getString();
        int maxWidth = 48;
        if (canvas.font.method_1727((String)name) > maxWidth) {
            name = canvas.font.method_27523((String)name, maxWidth - canvas.font.method_1727(ELLIPSIS)) + ELLIPSIS;
        }
        int color = state == State.CURRENT ? -12454 : (state == State.LOCKED ? -9539972 : (hot ? -1 : -1513236));
        canvas.text((String)name, x + (52 - canvas.font.method_1727((String)name)) / 2, y + 48 + 3, color, true);
    }

    private void drawCardOverlay(Canvas canvas, int index) {
        Card card = this.shown.get(index);
        int[] at = this.shaken(index, this.cardAt(index));
        int x = at[0];
        int y = at[1];
        if (y + 64 <= this.areaY || y >= this.areaY + this.areaH) {
            return;
        }
        State state = this.state(card);
        if (state == State.LOCKED) {
            canvas.fill(x + 1, y + 1, x + 52 - 1, y + 64 - 1, -1475342316);
        }
        if (index == this.hovered) {
            canvas.frame(x - 1, y - 1, 54, 66, -1);
        }
        if (state == State.CURRENT) {
            int cx = x + 52 - 7;
            int cy = y + 5;
            canvas.fill(cx - 1, cy - 3, cx + 2, cy + 4, -16777216);
            canvas.fill(cx - 3, cy - 1, cx + 4, cy + 2, -16777216);
            canvas.fill(cx, cy - 2, cx + 1, cy + 3, -12454);
            canvas.fill(cx - 2, cy, cx + 3, cy + 1, -12454);
        }
    }

    private void drawEmpty(Canvas canvas, class_2561 text) {
        int y = this.areaY + 6 + 64 + 6 + 10;
        for (class_5481 line : canvas.font.method_1728((class_5348)text, this.areaW - 40)) {
            canvas.text(line, this.areaX + (this.areaW - canvas.font.method_30880(line)) / 2, y, -6908252, true);
            y += 10;
        }
    }

    private void drawScrollBar(Canvas canvas) {
        int max = this.maxScroll();
        if (max == 0) {
            return;
        }
        int x = this.areaX + this.areaW - 4;
        int top = this.areaY + 2;
        int length = this.areaH - 4;
        int thumb = Math.max(10, length * this.visibleRows / this.rows());
        int y = top + (length - thumb) * this.scroll / max;
        canvas.fill(x, top, x + 2, top + length, -16250869);
        canvas.fill(x, y, x + 2, y + thumb, -11776930);
    }

    private void drawHeader(Canvas canvas) {
        class_5250 title = class_2561.method_43471((String)"skindeep.forms.title").method_27692(class_124.field_1067);
        canvas.text((class_2561)title, this.panelX + 8, this.panelY + 7, -12454, true);
        class_5250 count = class_2561.method_43469((String)"skindeep.forms.count", (Object[])new Object[]{this.cards.size() - 1});
        int countX = this.panelX + this.panelW - 8 - canvas.font.method_27525((class_5348)count);
        canvas.text((class_2561)count, countX, this.panelY + 7, -6908252, true);
        this.searchX = this.panelX + 8 + canvas.font.method_27525((class_5348)title) + 10;
        this.searchW = Math.max(40, Math.min(150, countX - 10 - this.searchX));
        this.searchY = this.panelY + 4;
        this.searchH = 13;
        this.drawSearch(canvas);
    }

    private void drawSearch(Canvas canvas) {
        int x = this.searchX;
        int y = this.searchY;
        int w = this.searchW;
        int h = this.searchH;
        canvas.frame(x, y, w, h, this.searching ? -4934456 : -16777216);
        canvas.fill(x + 1, y + 1, x + w - 1, y + h - 1, -16053488);
        SkillTreeScreen.bevel(canvas, x + 1, y + 1, w - 2, h - 2, -16448249, -12961208);
        int room = w - 10;
        if (this.query.isEmpty()) {
            canvas.text(class_2561.method_43471((String)"skindeep.forms.search").getString(), x + 5, y + 3, -9539972, false);
        } else {
            String text = canvas.font.method_27524(this.query, room, true);
            canvas.text(text, x + 4, y + 3, -1513236, false);
        }
        if (this.searching && this.time % 1.0f < 0.55f) {
            int cx = x + 4 + (this.query.isEmpty() ? 0 : canvas.font.method_1727(canvas.font.method_27524(this.query, room, true)));
            canvas.fill(cx, y + 2, cx + 1, y + h - 2, -1513236);
        }
    }

    private void drawFooter(Canvas canvas) {
        List lines;
        class_5250 line;
        int color = -6908252;
        if (this.hovered >= 0) {
            switch (this.state(this.shown.get(this.hovered)).ordinal()) {
                case 0: {
                    line = class_2561.method_43471((String)"skindeep.forms.current");
                    color = -12454;
                    break;
                }
                case 1: {
                    line = class_2561.method_43471((String)"skindeep.forms.take");
                    color = -8323296;
                    break;
                }
                default: {
                    line = class_2561.method_43471((String)(this.shown.get(this.hovered).type() == null ? "skindeep.forms.locked_swarm" : "skindeep.forms.locked"));
                    color = -21948;
                    break;
                }
            }
        } else {
            line = class_2561.method_43471((String)"skindeep.forms.hint");
        }
        if (!(lines = canvas.font.method_1728((class_5348)line, this.panelW - 16)).isEmpty()) {
            canvas.text((class_5481)lines.get(0), this.panelX + 8, this.panelY + this.panelH - 20 + 6, color, true);
        }
    }

    private void drawCardBox(Canvas canvas, int index) {
        Card card = this.shown.get(index);
        int wrap = 160;
        ArrayList<class_5481> lines = new ArrayList<class_5481>();
        ArrayList<Integer> colors = new ArrayList<Integer>();
        FormsScreen.add(canvas, lines, colors, (class_2561)card.name().method_27661().method_27692(class_124.field_1067), -1513236, wrap);
        if (card.type() == null) {
            FormsScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43471((String)"skindeep.forms.swarm.desc"), -6908252, wrap);
        } else if (this.field_22787.field_1687 != null) {
            MobTraits traits = MobTraits.of(card.type(), (class_1937)this.field_22787.field_1687);
            ArrayList keys = new ArrayList();
            if (traits.flies()) {
                keys.add("flies");
            }
            if (traits.flutters()) {
                keys.add("flutters");
            }
            if (traits.climbs()) {
                keys.add("climbs");
            }
            if (traits.swims()) {
                keys.add("swims");
            }
            if (traits.breathesWater()) {
                keys.add("breathes");
            }
            if (traits.fireImmune()) {
                keys.add("fire");
            }
            if (traits.fallImmune()) {
                keys.add("falls");
            }
            Iterator iterator = keys.iterator();
            while (iterator.hasNext()) {
                String key = (String)iterator.next();
                FormsScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43471((String)("skindeep.forms.trait." + key)), -6908252, wrap);
            }
            MobAction action = MobAction.of(new MobForm(0, card.type(), List.of(), List.of(), 1.0f, 1.0f, 0.5f), (class_1937)this.field_22787.field_1687);
            if (action != null) {
                FormsScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43469((String)"skindeep.forms.power", (Object[])new Object[]{class_2561.method_43471((String)("skindeep.mob_action." + action.id()))}), -12454, wrap);
            }
            if (keys.isEmpty() && action == null) {
                FormsScreen.add(canvas, lines, colors, (class_2561)class_2561.method_43471((String)"skindeep.forms.plain"), -6908252, wrap);
            }
        }
        int boxW = 0;
        for (class_5481 line : lines) {
            boxW = Math.max(boxW, canvas.font.method_30880(line));
        }
        int boxH = lines.size() * 10 + 7;
        int[] at = this.cardAt(index);
        int x = at[0] + 52 + 6;
        if (x + (boxW += 10) > this.field_22789 - 4) {
            x = at[0] - 6 - boxW;
        }
        int y = class_3532.method_15340((int)at[1], (int)4, (int)(this.field_22790 - boxH - 4));
        State state = this.state(card);
        SkillTreeScreen.box(canvas, x, y, boxW, boxH, state == State.CURRENT ? -7706080 : (state == State.AVAILABLE ? -13731276 : -12961206));
        for (int i = 0; i < lines.size(); ++i) {
            canvas.text((class_5481)lines.get(i), x + 5, y + 5 + i * 10, (int)((Integer)colors.get(i)), true);
        }
    }

    private static void add(Canvas canvas, List<class_5481> lines, List<Integer> colors, class_2561 text, int color, int width) {
        for (class_5481 line : canvas.font.method_1728((class_5348)text, width)) {
            lines.add(line);
            colors.add(color);
        }
    }

    public List<String> formsForTest() {
        ArrayList<String> forms = new ArrayList<String>();
        for (Card card : this.shown) {
            forms.add(FormsScreen.idOf(card.type()));
        }
        return forms;
    }

    public void searchForTest(String text) {
        this.searching = true;
        this.setQuery("");
        text.codePoints().forEach(this::typed);
    }

    @Nullable
    public int[] cardCenterForTest(String id) {
        for (int i = 0; i < this.shown.size(); ++i) {
            if (!FormsScreen.idOf(this.shown.get(i).type()).equals(id) || !this.visible(i)) continue;
            int[] at = this.cardAt(i);
            return new int[]{at[0] + 26, at[1] + 32};
        }
        return null;
    }

    public void chooseForTest(String id) {
        for (int i = 0; i < this.shown.size(); ++i) {
            if (!FormsScreen.idOf(this.shown.get(i).type()).equals(id)) continue;
            this.choose(i);
            return;
        }
    }

    private static String idOf(@Nullable class_1299<?> type) {
        return type == null ? "" : class_7923.field_41177.method_10221(type).toString();
    }

    public boolean method_25421() {
        return false;
    }

    private void textInput(boolean focused) {
    }

    public void method_25432() {
        this.textInput(false);
        super.method_25432();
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

    public boolean method_25401(double mouseX, double mouseY, double horizontal, double vertical) {
        return this.scrolled(vertical) || super.method_25401(mouseX, mouseY, horizontal, vertical);
    }

    public boolean method_25404(class_11908 event) {
        boolean inventoryKey = this.field_22787.field_1690.field_1822.method_1417(event);
        if (this.searchKey(event.comp_4795(), inventoryKey)) {
            return true;
        }
        if (inventoryKey) {
            this.method_25419();
            return true;
        }
        return super.method_25404(event);
    }

    public boolean method_25400(class_11905 event) {
        return this.typed(event.comp_4793()) || super.method_25400(event);
    }

    private record Card(@Nullable class_1299<?> type, @Nullable class_1309 sample, class_2561 name) {
    }

    private static enum State {
        CURRENT,
        AVAILABLE,
        LOCKED;

    }
}

