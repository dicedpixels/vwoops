package xyz.dicedpixels.vwoops.config;

import java.nio.file.Path;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.jspecify.annotations.Nullable;
import xyz.dicedpixels.tessel.config.Configs;
import xyz.dicedpixels.tessel.config.Configs.Result;
import xyz.dicedpixels.vwoops.Holdables;
import xyz.dicedpixels.vwoops.Vwoops;

public final class ConfigHolder {
    public static final ServerConfig serverConfig = new ServerConfig();
    private static @Nullable Path configFile;
    private static @Nullable RegistryAccess registry;

    private ConfigHolder() {
    }

    private static synchronized void load(MinecraftServer server) {
        var file = Configs.file(server.getWorldPath(LevelResource.ROOT), Vwoops.MOD_ID);
        var result = Configs.load(serverConfig, file, ServerConfig::new);
        configFile = file;
        registry = server.registryAccess();
        var stale = Holdables.load(server.registryAccess());
        if (result == Result.MISSING) {
            initialize(server);
            save();
        } else if (result == Result.INVALID) {
            initialize(server);
            Vwoops.LOGGER.warn("Config '{}' is invalid, using all holdable blocks and leaving the file unchanged", file);
        } else if (!stale.isEmpty()) {
            Vwoops.LOGGER.info("Removed {} stale holdable blocks: {}", stale.size(), stale);
            save();
        }
    }

    private static void initialize(MinecraftServer server) {
        Holdables.addAll(server.registryAccess());
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTED.register(ConfigHolder::load);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, _, success) -> reload(server, success));
    }

    private static synchronized void reload(MinecraftServer server, boolean success) {
        if (success) {
            load(server);
        }
    }

    public static synchronized void save() {
        // both stay null until a server starts, since the config lives inside the world folder
        var file = configFile;
        var access = registry;
        if (file != null && access != null) {
            Holdables.sync(access);
            Configs.save(serverConfig, file);
        }
    }
}
