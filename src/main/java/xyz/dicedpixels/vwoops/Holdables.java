package xyz.dicedpixels.vwoops;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import xyz.dicedpixels.vwoops.config.ConfigHolder;

public final class Holdables {
    // the config stores the same selection as ids and is rebuilt from this set on save
    private static final Set<Block> holdableBlocks = ConcurrentHashMap.newKeySet();

    private Holdables() {
    }

    public static boolean add(Holder<Block> holder) {
        var added = false;
        if (holder.is(BlockTags.ENDERMAN_HOLDABLE)) {
            added = holdableBlocks.add(holder.value());
        }
        return added;
    }

    public static int addAll(RegistryAccess registry) {
        var count = 0;
        for (var holder : registry.lookupOrThrow(Registries.BLOCK).getTagOrEmpty(BlockTags.ENDERMAN_HOLDABLE)) {
            if (add(holder)) {
                count++;
            }
        }
        return count;
    }

    public static int clear() {
        var count = holdableBlocks.size();
        holdableBlocks.clear();
        return count;
    }

    // skips ids that fail to parse or no longer exist
    private static List<Candidate> collect(RegistryAccess registry, Collection<String> ids) {
        var candidates = new ArrayList<Candidate>();
        for (var id : ids) {
            find(registry, id).ifPresent(holder -> candidates.add(new Candidate(id, holder)));
        }
        candidates.sort(Comparator.comparing(candidate -> candidate.description().getString()));
        return candidates;
    }

    private static Set<String> collectActive(RegistryAccess registry) {
        var ids = new HashSet<String>();
        registry.lookupOrThrow(Registries.BLOCK).getTagOrEmpty(BlockTags.ENDERMAN_HOLDABLE)
            .forEach(holder -> holder.unwrapKey().ifPresent(key -> ids.add(key.identifier().toString())));
        return ids;
    }

    public static Set<String> collectAddable(RegistryAccess registry) {
        var ids = new HashSet<String>();
        for (var holder : registry.lookupOrThrow(Registries.BLOCK).getTagOrEmpty(BlockTags.ENDERMAN_HOLDABLE)) {
            if (!holdableBlocks.contains(holder.value())) {
                holder.unwrapKey().ifPresent(key -> ids.add(key.identifier().toString()));
            }
        }
        return ids;
    }

    public static List<Candidate> collectCandidates(RegistryAccess registry) {
        return collect(registry, collectActive(registry));
    }

    public static List<Candidate> collectConfigured(RegistryAccess registry) {
        return collect(registry, collectConfiguredIds(registry));
    }

    public static Set<String> collectConfiguredIds(RegistryAccess registry) {
        var blocks = registry.lookupOrThrow(Registries.BLOCK);
        var ids = new TreeSet<String>();
        for (var block : holdableBlocks) {
            var id = blocks.getKey(block);
            if (id != null) {
                ids.add(id.toString());
            }
        }
        return ids;
    }

    public static boolean contains(Block block) {
        return holdableBlocks.contains(block);
    }

    private static Optional<Reference<Block>> find(RegistryAccess registry, String id) {
        var result = Optional.<Reference<Block>>empty();
        var identifier = Identifier.tryParse(id);
        if (identifier != null) {
            result = registry.lookupOrThrow(Registries.BLOCK).get(ResourceKey.create(Registries.BLOCK, identifier));
        }
        return result;
    }

    public static Set<String> load(RegistryAccess registry) {
        var active = collectActive(registry);
        // configured ids that no longer resolve to a block in the tag, dropped on the next save
        var stale = new HashSet<>(ConfigHolder.serverConfig.holdableBlocks);
        stale.removeAll(active);
        holdableBlocks.clear();
        for (var id : active) {
            if (ConfigHolder.serverConfig.holdableBlocks.contains(id)) {
                find(registry, id).ifPresent(holder -> holdableBlocks.add(holder.value()));
            }
        }
        return stale;
    }

    public static boolean remove(Holder<Block> holder) {
        return holdableBlocks.remove(holder.value());
    }

    public static void sync(RegistryAccess registry) {
        ConfigHolder.serverConfig.holdableBlocks = collectConfiguredIds(registry);
    }

    public record Candidate(String id, Reference<Block> holder) {
        public ItemStack createIcon() {
            return new ItemStack(holder.value());
        }

        public MutableComponent description() {
            return holder.value().getName();
        }
    }
}
