package xyz.dicedpixels.vwoops.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.world.item.ItemStack;
import xyz.dicedpixels.tessel.client.gui.AbstractConfigList;
import xyz.dicedpixels.tessel.client.gui.ToggleButtons;
import xyz.dicedpixels.vwoops.Holdables;
import xyz.dicedpixels.vwoops.Holdables.Candidate;
import xyz.dicedpixels.vwoops.Vwoops;
import xyz.dicedpixels.vwoops.config.ConfigHolder;

public class ConfigList extends AbstractConfigList {
    private static final int ITEM_HEIGHT = 28;
    private final List<Row> rows = new ArrayList<>();

    public ConfigList(Minecraft minecraft, int width, int height, int y, List<Candidate> candidates) {
        super(Vwoops.MOD_ID, minecraft, width, height, y, ITEM_HEIGHT);
        for (var candidate : candidates) {
            var row = new Row(candidate);
            rows.add(row);
            addEntry(row);
        }
    }

    public void checkAll() {
        var level = Minecraft.getInstance().level;
        if (level != null) {
            var added = Holdables.addAll(level.registryAccess()) > 0;
            if (added) {
                ConfigHolder.save();
            }
        }
        for (var row : rows) {
            row.sync();
        }
    }

    // rows keeps every entry while the list widget only shows the ones matching the filter
    public void filter(String text) {
        var needle = text.toLowerCase(Locale.ROOT);
        clearEntries();
        for (var row : rows) {
            if (row.candidate.description().getString().toLowerCase(Locale.ROOT).contains(needle) || row.candidate.id()
                .contains(needle)) {
                addEntry(row);
            }
        }
        setScrollAmount(0);
    }

    public void uncheckAll() {
        if (Holdables.clear() > 0) {
            ConfigHolder.save();
        }
        for (var row : rows) {
            row.sync();
        }
    }

    public static class Row extends AbstractConfigList.Row {
        private final Candidate candidate;
        private final Component description;
        private final ItemStack icon;
        private final Component id;
        private final CycleButton<Boolean> toggle;

        Row(Candidate candidate) {
            this(candidate, createToggle(candidate));
        }

        private Row(Candidate candidate, CycleButton<Boolean> toggle) {
            super(0, toggle);
            this.candidate = candidate;
            this.toggle = toggle;
            icon = candidate.createIcon();
            description = candidate.description();
            id = Component.literal(candidate.id());
        }

        private static void change(Candidate candidate, boolean value) {
            var changed = value ? Holdables.add(candidate.holder()) : Holdables.remove(candidate.holder());
            if (changed) {
                ConfigHolder.save();
            }
        }

        private static CycleButton<Boolean> createToggle(Candidate candidate) {
            return ToggleButtons.createValueOnly(44, 20, candidate.description(),
                Holdables.contains(candidate.holder().value()), value -> change(candidate, value));
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
            if (hovered) {
                graphics.outline(getX(), getY(), getWidth(), getHeight(), CommonColors.WHITE);
            }
            var font = Minecraft.getInstance().font;
            graphics.item(icon, getX() + 6, getY() + 6);
            graphics.text(font, description, getX() + 28, getY() + 4, ARGB.opaque(CommonColors.WHITE));
            graphics.text(font, id, getX() + 28, getY() + 15, ARGB.opaque(CommonColors.GRAY));
            toggle.setX(getX() + getWidth() - toggle.getWidth() - 6);
            toggle.setY(getY() + 4);
            toggle.extractRenderState(graphics);
        }

        void sync() {
            toggle.setValue(Holdables.contains(candidate.holder().value()));
        }
    }
}
