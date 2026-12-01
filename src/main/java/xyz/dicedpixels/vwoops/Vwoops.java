package xyz.dicedpixels.vwoops;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.dicedpixels.vwoops.command.VwoopsCommand;
import xyz.dicedpixels.vwoops.config.ConfigHolder;

public class Vwoops implements ModInitializer {
    public static final String MOD_ID = "vwoops";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> VwoopsCommand.register(dispatcher));
        ConfigHolder.register();
    }
}
