package xyz.dicedpixels.vwoops.config;

import java.util.Set;
import java.util.TreeSet;

public final class ServerConfig {
    // missing or invalid config files default to every block in #minecraft:enderman_holdable
    public Set<String> holdableBlocks = new TreeSet<>();
}
