package xyz.dicedpixels.vwoops.client.gui;

import java.util.Objects;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.GridLayout.RowHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xyz.dicedpixels.tessel.client.gui.AbstractConfigScreen;
import xyz.dicedpixels.tessel.client.gui.Buttons;
import xyz.dicedpixels.vwoops.Holdables;
import xyz.dicedpixels.vwoops.Vwoops;

public class ConfigScreen extends AbstractConfigScreen<ConfigList> {
    public ConfigScreen(Screen parent) {
        super(parent, Vwoops.MOD_ID, Component.literal("Vwoops"), 4);
    }

    @Override
    protected void addButtons(RowHelper adder, ConfigList list) {
        var search = new EditBox(font, 0, 0, 200, 20, Component.empty());
        search.setHint(Component.translatable("tessel.gui.search"));
        search.setResponder(list::filter);
        adder.addChild(search);
        adder.addChild(Buttons.createOn(list::checkAll));
        adder.addChild(Buttons.createOff(list::uncheckAll));
        adder.addChild(Buttons.createDone(this::onClose));
    }

    @Override
    protected ConfigList createList(int width, int height) {
        var level = Objects.requireNonNull(minecraft.level);
        return new ConfigList(minecraft, width, height, 10, Holdables.collectCandidates(level.registryAccess()));
    }
}
