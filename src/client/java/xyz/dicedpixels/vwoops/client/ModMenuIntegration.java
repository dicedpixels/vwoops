package xyz.dicedpixels.vwoops.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import xyz.dicedpixels.vwoops.client.gui.ConfigScreen;
import xyz.dicedpixels.vwoops.client.gui.NoWorldScreen;

public final class ModMenuIntegration implements ModMenuApi {
    private static Screen createConfigScreen(Screen parent) {
        var minecraft = Minecraft.getInstance();
        Screen screen;
        if (minecraft.level != null) {
            screen = minecraft.getSingleplayerServer() != null
                ? new ConfigScreen(parent)
                : new NoWorldScreen(parent, Component.translatable("vwoops.gui.config.multiplayer"));
        } else {
            screen = new NoWorldScreen(parent, Component.translatable("vwoops.gui.config.no_world"));
        }
        return screen;
    }

    @Override
    public ConfigScreenFactory<Screen> getModConfigScreenFactory() {
        return ModMenuIntegration::createConfigScreen;
    }
}