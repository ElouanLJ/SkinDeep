/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_332
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_5250
 *  net.minecraft.class_5348
 *  net.minecraft.class_7842
 *  net.minecraft.class_7919
 *  org.jetbrains.annotations.Nullable
 */
package fr.skindeep.client.gui;

import fr.skindeep.ability.Ability;
import fr.skindeep.ability.AbilitySet;
import fr.skindeep.client.ability.ClientAbilities;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5250;
import net.minecraft.class_5348;
import net.minecraft.class_7842;
import net.minecraft.class_7919;
import org.jetbrains.annotations.Nullable;

public final class AbilityTreeScreen
extends class_437 {
    private static final int LINE = -9408400;
    private static final int ROW_HEIGHT = 20;
    private static final int SMALL_ROW_HEIGHT = 14;
    private static final int ROW_GAP = 2;
    private static final int COLUMN_GAP = 8;
    private static final int MAX_COLUMN_WIDTH = 130;
    private static final int INDENT = 12;
    private static final int TOGGLE = 12;
    private static final Set<Ability> COLLAPSED = EnumSet.noneOf(Ability.class);
    @Nullable
    private final class_437 parent;
    private AbilitySet edited;
    private boolean skillTree;
    private class_4185 skillTreeButton;
    private final Map<Ability, class_4185> nodes = new LinkedHashMap<Ability, class_4185>();
    private final Map<Ability, class_4185> toggles = new LinkedHashMap<Ability, class_4185>();
    private final Map<Ability, Integer> rowLeft = new HashMap<Ability, Integer>();
    private final List<int[]> lines = new ArrayList<int[]>();

    public AbilityTreeScreen(@Nullable class_437 parent) {
        super((class_2561)class_2561.method_43471((String)"skindeep.screen.abilities.title"));
        this.parent = parent;
        this.edited = ClientAbilities.rules();
        this.skillTree = ClientAbilities.skillTreeOn();
    }

    protected void method_25426() {
        this.nodes.clear();
        this.toggles.clear();
        this.rowLeft.clear();
        this.lines.clear();
        int center = this.field_22789 / 2;
        this.centeredText(this.field_22785, 8);
        this.centeredText((class_2561)class_2561.method_43471((String)"skindeep.screen.abilities.subtitle").method_27692(class_124.field_1080), 20);
        int top = 34;
        int bottom = this.field_22790 - 30;
        int nodeHeight = this.columnWidth(14, top, bottom) > this.columnWidth(20, top, bottom) ? 14 : 20;
        int step = nodeHeight + 2;
        int rootWidth = Math.min(160, this.field_22789 - 20);
        class_4185 root = this.node(Ability.MOD, center - rootWidth / 2, top, rootWidth, nodeHeight);
        class_4185 swarm = this.node(Ability.SWARM, center - rootWidth / 2, top + step, rootWidth, nodeHeight);
        this.vertical(center, root.method_46427() + nodeHeight, swarm.method_46427());
        int columnsY = top + 2 * step + step / 3;
        int rowsTop = columnsY + step;
        int perColumn = AbilityTreeScreen.perColumn(nodeHeight, top, bottom);
        ArrayList<Ability> columns = new ArrayList<Ability>();
        ArrayList<ArrayList<Ability>> rows = new ArrayList<ArrayList<Ability>>();
        int subColumns = 0;
        for (Ability ability : Ability.values()) {
            if (ability.depth() != 2) continue;
            ArrayList<Ability> shown = new ArrayList<Ability>();
            if (!COLLAPSED.contains((Object)ability)) {
                AbilityTreeScreen.listUnfolded(ability, shown);
            }
            columns.add(ability);
            rows.add(shown);
            subColumns += AbilityTreeScreen.splits(shown.size(), perColumn);
        }
        int columnWidth = Math.min(130, (this.field_22789 - 20 - (subColumns - 1) * 8) / subColumns);
        int span = subColumns * columnWidth + (subColumns - 1) * 8;
        int busY = (swarm.method_46427() + nodeHeight + columnsY) / 2;
        this.vertical(center, swarm.method_46427() + nodeHeight, busY);
        int x = center - span / 2;
        for (int i = 0; i < columns.size(); ++i) {
            List shown = (List)rows.get(i);
            int splits = AbilityTreeScreen.splits(shown.size(), perColumn);
            int headerWidth = splits * columnWidth + (splits - 1) * 8;
            class_4185 header = this.row((Ability)((Object)columns.get(i)), x, columnsY, headerWidth, nodeHeight);
            int headerCenter = header.method_46426() + header.method_25368() / 2;
            this.horizontal(Math.min(center, headerCenter), Math.max(center, headerCenter), busY);
            this.vertical(headerCenter, busY, header.method_46427());
            for (int r = 0; r < shown.size(); ++r) {
                Ability ability = (Ability)((Object)shown.get(r));
                int subX = x + r / perColumn * (columnWidth + 8);
                int y = rowsTop + r % perColumn * step;
                int indent = (ability.depth() - 2) * 12;
                class_4185 node = this.row(ability, subX + indent, y, columnWidth - indent, nodeHeight);
                class_4185 parentNode = this.nodes.get((Object)ability.parent());
                boolean sameColumn = parentNode.method_46427() < y && parentNode.method_46426() >= subX && parentNode.method_46426() < subX + columnWidth;
                int spineX = sameColumn ? this.rowLeft.get((Object)ability.parent()) + 6 : subX + (ability.depth() - 3) * 12 + 6;
                this.vertical(spineX, sameColumn ? parentNode.method_46427() + nodeHeight : rowsTop - 2, node.method_46427() + nodeHeight / 2 + 1);
                this.horizontal(spineX, this.rowLeft.get((Object)ability), node.method_46427() + nodeHeight / 2);
            }
            x += headerWidth + 8;
        }
        int buttonsY = this.field_22790 - 26;
        int buttonW = Math.min(100, (this.field_22789 - 20 - 12) / 4);
        int buttonsX = center - (4 * buttonW + 12) / 2;
        this.skillTreeButton = (class_4185)this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43473(), b -> {
            this.skillTree = !this.skillTree;
            this.refresh();
        }).method_46434(buttonsX, buttonsY, buttonW, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43471((String)"skindeep.screen.abilities.apply"), b -> this.apply()).method_46434(buttonsX + (buttonW + 4), buttonsY, buttonW, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43471((String)"skindeep.screen.abilities.all_on"), b -> {
            this.edited = AbilitySet.ALL;
            this.refresh();
        }).method_46434(buttonsX + 2 * (buttonW + 4), buttonsY, buttonW, 20).method_46431());
        this.method_37063((class_364)class_4185.method_46430((class_2561)class_2561.method_43471((String)"gui.cancel"), b -> this.method_25419()).method_46434(buttonsX + 3 * (buttonW + 4), buttonsY, buttonW, 20).method_46431());
        this.refresh();
    }

    private static void listUnfolded(Ability parent, List<Ability> out) {
        for (Ability child : parent.children()) {
            out.add(child);
            if (COLLAPSED.contains((Object)child)) continue;
            AbilityTreeScreen.listUnfolded(child, out);
        }
    }

    private static int perColumn(int nodeHeight, int top, int bottom) {
        int step = nodeHeight + 2;
        int rowsTop = top + 2 * step + step / 3 + step;
        return Math.max(1, (bottom - rowsTop + 2) / step);
    }

    private int columnWidth(int nodeHeight, int top, int bottom) {
        int perColumn = AbilityTreeScreen.perColumn(nodeHeight, top, bottom);
        int subColumns = 0;
        for (Ability ability : Ability.values()) {
            if (ability.depth() != 2) continue;
            ArrayList<Ability> shown = new ArrayList<Ability>();
            if (!COLLAPSED.contains((Object)ability)) {
                AbilityTreeScreen.listUnfolded(ability, shown);
            }
            subColumns += AbilityTreeScreen.splits(shown.size(), perColumn);
        }
        return Math.min(130, (this.field_22789 - 20 - (subColumns - 1) * 8) / subColumns);
    }

    private static int splits(int rows, int perColumn) {
        return Math.max(1, (rows + perColumn - 1) / perColumn);
    }

    private class_4185 row(Ability ability, int x, int y, int w, int h) {
        this.rowLeft.put(ability, x);
        if (ability.children().isEmpty()) {
            return this.node(ability, x, y, w, h);
        }
        boolean folded = COLLAPSED.contains((Object)ability);
        class_4185 toggle = class_4185.method_46430((class_2561)class_2561.method_43470((String)(folded ? "+" : "-")), b -> {
            if (!COLLAPSED.remove((Object)ability)) {
                COLLAPSED.add(ability);
            }
            this.method_41843();
        }).method_46434(x, y, 12, h).method_46431();
        toggle.method_47400(class_7919.method_47407((class_2561)class_2561.method_43469((String)(folded ? "skindeep.screen.abilities.expand" : "skindeep.screen.abilities.collapse"), (Object[])new Object[]{class_2561.method_43471((String)ability.nameKey())})));
        this.toggles.put(ability, (class_4185)this.method_37063((class_364)toggle));
        return this.node(ability, x + 12 + 2, y, w - 12 - 2, h);
    }

    public void expandAll() {
        COLLAPSED.clear();
        this.method_41843();
    }

    public static void resetFolds() {
        COLLAPSED.clear();
        for (Ability ability : Ability.values()) {
            if (ability.depth() <= 2 || ability.children().isEmpty()) continue;
            COLLAPSED.add(ability);
        }
    }

    public List<class_4185> treeWidgets() {
        ArrayList<class_4185> all = new ArrayList<class_4185>(this.nodes.values());
        all.addAll(this.toggles.values());
        return all;
    }

    private void centeredText(class_2561 text, int y) {
        int w = this.field_22793.method_27525((class_5348)text);
        this.method_37063((class_364)new class_7842(this.field_22789 / 2 - w / 2, y, w, 9, text, this.field_22793));
    }

    private class_4185 node(Ability ability, int x, int y, int w, int h) {
        class_4185 button = class_4185.method_46430((class_2561)class_2561.method_43473(), b -> {
            this.edited = this.edited.with(ability, !this.edited.contains(ability));
            this.refresh();
        }).method_46434(x, y, w, h).method_46431();
        this.nodes.put(ability, button);
        return (class_4185)this.method_37063((class_364)button);
    }

    private void refresh() {
        if (this.skillTreeButton != null) {
            this.skillTreeButton.method_25355((class_2561)class_2561.method_43471((String)"skindeep.screen.abilities.skill_tree").method_10852((class_2561)class_2561.method_43470((String)": ")).method_10852((class_2561)class_2561.method_43471((String)(this.skillTree ? "options.on" : "options.off")).method_27692(this.skillTree ? class_124.field_1060 : class_124.field_1061)));
            this.skillTreeButton.method_47400(class_7919.method_47407((class_2561)class_2561.method_43471((String)"skindeep.screen.abilities.skill_tree.desc")));
        }
        for (Map.Entry<Ability, class_4185> entry : this.nodes.entrySet()) {
            Ability ability = entry.getKey();
            class_4185 button = entry.getValue();
            boolean on = this.edited.contains(ability);
            Ability blocking = this.blocking(ability);
            button.field_22763 = blocking == null;
            class_5250 label = class_2561.method_43470((String)(on ? "\u2714 " : "\u2716 ")).method_27692(on ? class_124.field_1060 : class_124.field_1061).method_10852((class_2561)class_2561.method_43471((String)ability.nameKey()).method_27692(on ? class_124.field_1068 : class_124.field_1080));
            if (COLLAPSED.contains((Object)ability) && !ability.children().isEmpty()) {
                int[] count = new int[2];
                this.countOn(ability, count);
                label.method_10852((class_2561)class_2561.method_43470((String)(" " + count[0] + "/" + count[1])).method_27692(class_124.field_1080));
            }
            button.method_25355((class_2561)label);
            class_5250 hover = class_2561.method_43471((String)ability.nameKey()).method_27692(class_124.field_1068).method_10852((class_2561)class_2561.method_43470((String)"\n")).method_10852((class_2561)class_2561.method_43471((String)ability.descriptionKey()).method_27692(class_124.field_1080));
            if (blocking != null) {
                hover.method_10852((class_2561)class_2561.method_43470((String)"\n\n")).method_10852((class_2561)class_2561.method_43469((String)"skindeep.screen.abilities.needs", (Object[])new Object[]{class_2561.method_43471((String)blocking.nameKey())}).method_27692(class_124.field_1065));
            }
            button.method_47400(class_7919.method_47407((class_2561)hover));
        }
    }

    private void countOn(Ability parent, int[] count) {
        for (Ability child : parent.children()) {
            if (this.edited.contains(child)) {
                count[0] = count[0] + 1;
            }
            count[1] = count[1] + 1;
            this.countOn(child, count);
        }
    }

    @Nullable
    private Ability blocking(Ability ability) {
        Ability a;
        for (a = ability.parent(); a != null; a = a.parent()) {
            if (this.edited.contains(a)) continue;
            return a;
        }
        for (a = ability; a != null; a = a.parent()) {
            Ability required = a.requires();
            if (required == null || this.edited.usable(required)) continue;
            return required;
        }
        return null;
    }

    private void apply() {
        ClientAbilities.sendRules(this.edited, this.skillTree);
        this.method_25419();
    }

    public void method_25419() {
        this.field_22787.method_1507(this.parent);
    }

    private void vertical(int x, int y0, int y1) {
        this.lines.add(new int[]{x, Math.min(y0, y1), x + 1, Math.max(y0, y1)});
    }

    private void horizontal(int x0, int x1, int y) {
        this.lines.add(new int[]{Math.min(x0, x1), y, Math.max(x0, x1) + 1, y + 1});
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float a) {
        super.method_25394(graphics, mouseX, mouseY, a);
        for (int[] line : this.lines) {
            graphics.method_25294(line[0], line[1], line[2], line[3], -9408400);
        }
    }

    static {
        for (Ability ability : Ability.values()) {
            if (ability.depth() <= 2 || ability.children().isEmpty()) continue;
            COLLAPSED.add(ability);
        }
    }
}

