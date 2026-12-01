package xyz.dicedpixels.vwoops.client.gui;

import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xyz.dicedpixels.tessel.client.gui.Buttons;

public class NoWorldScreen extends Screen {
    private final Component message;
    private final Screen parent;

    public NoWorldScreen(Screen parent, Component message) {
        super(Component.literal("Vwoops"));
        this.parent = parent;
        this.message = message;
    }

    @Override
    protected void init() {
        var message = new StringWidget(this.message, font);
        message.setPosition(width / 2 - message.getWidth() / 2, height / 2 - 16);
        addRenderableWidget(message);
        var done = Buttons.createDone(this::onClose);
        done.setPosition(width / 2 - done.getWidth() / 2, height / 2 + 4);
        addRenderableWidget(done);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
