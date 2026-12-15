package kaptainwutax.seedcrackerX.finder.structure;

import com.seedfinding.mccore.util.block.BlockMirror;
import com.seedfinding.mccore.util.block.BlockRotation;
import com.seedfinding.mccore.util.pos.BPos;
import com.seedfinding.mcfeature.structure.RegionStructure;
import com.seedfinding.mcfeature.structure.RuinedPortal;
import kaptainwutax.seedcrackerX.Features;
import kaptainwutax.seedcrackerX.SeedCracker;
import kaptainwutax.seedcrackerX.config.Config;
import kaptainwutax.seedcrackerX.cracker.DataAddedEvent;
import kaptainwutax.seedcrackerX.finder.Finder;
import kaptainwutax.seedcrackerX.render.Cuboid;
import kaptainwutax.seedcrackerX.util.BiomeFixer;
import kaptainwutax.seedcrackerX.util.Log;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Ruined portal finder based on full template matching around the portal chest.
 *
 * <p>Vanilla generation places one of 13 templates (portal_1..10, giant_portal_1..3)
 * so that the template pivot at (sizeX/2, 0, sizeZ/2) lands exactly on the corner
 * of the structure start chunk, with a random mirror and rotation. So for every
 * chest found in the world we enumerate template x mirror x rotation hypotheses,
 * keep only placements whose implied anchor is chunk-aligned, and verify every
 * non-air template block against the world (obsidian also accepts crying obsidian,
 * which the generator substitutes randomly). Data is only added when all matching
 * hypotheses agree on a single start chunk, which makes false positives from
 * villages/shipwrecks (also containing chests) practically impossible; terrain
 * damage simply causes a miss instead of wrong data.
 *
 * <p>Templates are loaded from the game's own datapack resources at runtime, so
 * they always match the running version.
 */
public class RuinedPortalFinder extends Finder {

    private static final Logger LOGGER = LoggerFactory.getLogger("ruinedPortalFinder");

    private static final String[] TEMPLATE_NAMES = {
            "portal_1", "portal_2", "portal_3", "portal_4", "portal_5",
            "portal_6", "portal_7", "portal_8", "portal_9", "portal_10",
            "giant_portal_1", "giant_portal_2", "giant_portal_3"
    };

    private record Variant(String name, Map<BPos, Block> blocks, List<BPos> chests) {
    }

    private record Hypothesis(int chunkX, int chunkZ, BoundingBox box, BlockPos chestPos) {
    }

    private static volatile List<Variant> variants;
    private static volatile boolean variantsFailed;

    public RuinedPortalFinder(Level world, ChunkPos chunkPos) {
        super(world, chunkPos);
    }

    public static List<Finder> create(Level world, ChunkPos chunkPos) {
        List<Finder> finders = new ArrayList<>();
        finders.add(new RuinedPortalFinder(world, chunkPos));
        finders.add(new RuinedPortalFinder(world, new ChunkPos(chunkPos.x() - 1, chunkPos.z())));
        finders.add(new RuinedPortalFinder(world, new ChunkPos(chunkPos.x(), chunkPos.z() - 1)));
        finders.add(new RuinedPortalFinder(world, new ChunkPos(chunkPos.x() - 1, chunkPos.z() - 1)));
        finders.add(new RuinedPortalFinder(world, new ChunkPos(chunkPos.x() + 1, chunkPos.z())));
        finders.add(new RuinedPortalFinder(world, new ChunkPos(chunkPos.x(), chunkPos.z() + 1)));
        finders.add(new RuinedPortalFinder(world, new ChunkPos(chunkPos.x() + 1, chunkPos.z() + 1)));
        finders.add(new RuinedPortalFinder(world, new ChunkPos(chunkPos.x() + 1, chunkPos.z() - 1)));
        finders.add(new RuinedPortalFinder(world, new ChunkPos(chunkPos.x() - 1, chunkPos.z() + 1)));
        return finders;
    }

    @Override
    public List<BlockPos> findInChunk() {
        List<BlockPos> result = new ArrayList<>();

        List<Variant> templates = loadVariants();
        if (templates == null || templates.isEmpty()) return result;

        RuinedPortal feature = this.world.dimensionType().skybox() == DimensionType.Skybox.NONE
                ? Features.RUINED_PORTAL_NETHER
                : Features.RUINED_PORTAL_OVERWORLD;
        if (feature == null) return result;

        Set<Long> startChunks = new HashSet<>();
        List<Hypothesis> hypotheses = new ArrayList<>();

        for (BlockPos chestPos : findChests()) {
            for (Variant variant : templates) {
                matchVariant(variant, chestPos, startChunks, hypotheses);
            }
        }

        if (startChunks.size() != 1) return result;

        Hypothesis accepted = hypotheses.get(0);
        Biome biome = this.world.getBiome((accepted.chunkX() << 2) + 2, 64, (accepted.chunkZ() << 2) + 2).value();
        var swapped = BiomeFixer.swap(biome);
        if (swapped == com.seedfinding.mcbiome.biome.Biomes.VOID
                || swapped == com.seedfinding.mcbiome.biome.Biomes.THE_VOID
                || !feature.isValidBiome(swapped)) {
            return result;
        }

        RegionStructure.Data<?> data = feature.at(accepted.chunkX(), accepted.chunkZ());
        if (SeedCracker.get().getDataStorage().addBaseData(data, DataAddedEvent.POKE_STRUCTURES)) {
            this.cuboids.add(new Cuboid(accepted.box(), ARGB.color(255, 170, 0)));
            if (Config.get().debug) {
                Log.debug("Ruined portal at chunk " + accepted.chunkX() + ", " + accepted.chunkZ()
                        + " (chest at " + accepted.chestPos().toShortString() + ")");
            }
        }
        result.add(accepted.chestPos());
        return result;
    }

    private void matchVariant(Variant variant, BlockPos chestPos, Set<Long> startChunks, List<Hypothesis> hypotheses) {
        for (BPos chestLocal : variant.chests()) {
            int anchorX = chestPos.getX() - chestLocal.getX();
            int anchorZ = chestPos.getZ() - chestLocal.getZ();
            // The generator anchors the pivot on a chunk corner: reject unaligned placements.
            if ((anchorX & 15) != 0 || (anchorZ & 15) != 0) continue;

            int y0 = chestPos.getY() - chestLocal.getY();
            int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
            boolean matches = true;

            for (Map.Entry<BPos, Block> entry : variant.blocks().entrySet()) {
                BPos local = entry.getKey();
                BlockPos worldPos = new BlockPos(anchorX + local.getX(), y0 + local.getY(), anchorZ + local.getZ());
                Block worldBlock = this.world.getBlockState(worldPos).getBlock();
                Block templateBlock = entry.getValue();

                boolean blockMatches = worldBlock == templateBlock
                        || (templateBlock == Blocks.OBSIDIAN && worldBlock == Blocks.CRYING_OBSIDIAN);
                if (!blockMatches) {
                    matches = false;
                    break;
                }

                minX = Math.min(minX, worldPos.getX());
                minY = Math.min(minY, worldPos.getY());
                minZ = Math.min(minZ, worldPos.getZ());
                maxX = Math.max(maxX, worldPos.getX());
                maxY = Math.max(maxY, worldPos.getY());
                maxZ = Math.max(maxZ, worldPos.getZ());
            }

            if (!matches) continue;

            int chunkX = anchorX >> 4;
            int chunkZ = anchorZ >> 4;
            startChunks.add(((long) chunkX << 32) | (chunkZ & 0xFFFFFFFFL));
            hypotheses.add(new Hypothesis(chunkX, chunkZ, new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ), chestPos));
        }
    }

    private List<BlockPos> findChests() {
        List<BlockPos> result = new ArrayList<>();
        BlockPos chunkOrigin = this.chunkPos.getWorldPosition();
        for (BlockPos pos : CHUNK_POSITIONS) {
            BlockPos worldPos = chunkOrigin.offset(pos);
            if (this.world.getBlockState(worldPos).getBlock() == Blocks.CHEST) {
                result.add(worldPos);
            }
        }
        return result;
    }

    @Override
    public boolean isValidDimension(DimensionType dimension) {
        return dimension.skybox() == DimensionType.Skybox.OVERWORLD
                || dimension.skybox() == DimensionType.Skybox.NONE;
    }

    private static List<Variant> loadVariants() {
        if (variants != null) return variants;
        if (variantsFailed) return List.of();

        synchronized (RuinedPortalFinder.class) {
            if (variants != null) return variants;
            if (variantsFailed) return List.of();

            List<Variant> loaded = new ArrayList<>();
            for (String name : TEMPLATE_NAMES) {
                loaded.addAll(loadTemplateVariants(name));
            }

            if (loaded.isEmpty()) {
                variantsFailed = true;
                LOGGER.warn("Could not load any ruined portal templates from game resources; finder disabled");
                return List.of();
            }

            variants = loaded;
            return loaded;
        }
    }

    private static List<Variant> loadTemplateVariants(String name) {
        try {
            Optional<net.minecraft.server.packs.resources.Resource> resource = findTemplateResource(name);
            if (resource.isEmpty()) {
                LOGGER.warn("Ruined portal template {} not found in game resources", name);
                return List.of();
            }

            CompoundTag root;
            try (InputStream in = resource.get().open()) {
                root = NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
            }

            int[] size = root.getIntArray("size").orElse(new int[]{0, 0, 0});
            BPos pivot = new BPos(size[0] / 2, 0, size[2] / 2);

            ListTag palette = root.getList("palette").orElse(new ListTag());
            List<Identifier> paletteIds = new ArrayList<>();
            for (Tag tag : palette) {
                if (tag instanceof CompoundTag compound) {
                    paletteIds.add(compound.getString("Name").map(Identifier::parse).orElse(null));
                } else {
                    paletteIds.add(null);
                }
            }

            Map<BPos, Block> blocks = new LinkedHashMap<>();
            List<BPos> chests = new ArrayList<>();
            for (Tag tag : root.getList("blocks").orElse(new ListTag())) {
                if (!(tag instanceof CompoundTag blockTag)) continue;
                int[] pos = blockTag.getIntArray("pos").orElse(null);
                int state = blockTag.getInt("state").orElse(-1);
                if (pos == null || state < 0 || state >= paletteIds.size()) continue;

                Identifier id = paletteIds.get(state);
                if (id == null || id.getPath().equals("air")) continue;

                Block block = BuiltInRegistries.BLOCK.getValue(id);
                if (block == null) continue;

                BPos local = new BPos(pos[0], pos[1], pos[2]);
                blocks.put(local, block);
                if (block == Blocks.CHEST) {
                    chests.add(local);
                }
            }

            if (chests.isEmpty() || blocks.isEmpty()) {
                LOGGER.warn("Ruined portal template {} has no chest or blocks", name);
                return List.of();
            }

            // Expand all mirror/rotation combinations with the same pivot the
            // generator uses, so matching is a plain translation afterwards.
            List<Variant> expanded = new ArrayList<>();
            for (BlockMirror mirror : BlockMirror.values()) {
                for (BlockRotation rotation : BlockRotation.values()) {
                    Map<BPos, Block> transformed = new LinkedHashMap<>();
                    for (Map.Entry<BPos, Block> entry : blocks.entrySet()) {
                        transformed.put(entry.getKey().transform(mirror, rotation, pivot), entry.getValue());
                    }
                    List<BPos> transformedChests = new ArrayList<>();
                    for (BPos chest : chests) {
                        transformedChests.add(chest.transform(mirror, rotation, pivot));
                    }
                    expanded.add(new Variant(name, sortByRarity(transformed), transformedChests));
                }
            }
            return expanded;
        } catch (Exception e) {
            LOGGER.warn("Failed to load ruined portal template {}", name, e);
            return List.of();
        }
    }

    private static Optional<net.minecraft.server.packs.resources.Resource> findTemplateResource(String name) {
        var resourceManager = net.minecraft.client.Minecraft.getInstance().getResourceManager();
        List<String> candidates = List.of(
                "structure/ruined_portal/" + name + ".nbt",
                "structure/ruined_portal/" + name
        );
        for (String path : candidates) {
            var stack = resourceManager.getResourceStack(Identifier.withDefaultNamespace(path));
            if (!stack.isEmpty()) {
                return Optional.of(stack.get(0));
            }
        }
        return Optional.empty();
    }

    private static Map<BPos, Block> sortByRarity(Map<BPos, Block> blocks) {
        List<Map.Entry<BPos, Block>> entries = new ArrayList<>(blocks.entrySet());
        entries.sort(Comparator.comparingInt(e -> rarity(e.getValue())));
        Map<BPos, Block> sorted = new LinkedHashMap<>();
        for (Map.Entry<BPos, Block> entry : entries) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }

    private static int rarity(Block block) {
        if (block == Blocks.OBSIDIAN || block == Blocks.CRYING_OBSIDIAN) return 0;
        if (block == Blocks.GOLD_BLOCK) return 1;
        if (block == Blocks.CHEST) return 2;
        if (block == Blocks.MAGMA_BLOCK) return 3;
        return 4;
    }
}
