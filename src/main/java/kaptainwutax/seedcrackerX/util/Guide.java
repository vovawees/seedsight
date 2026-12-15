package kaptainwutax.seedcrackerX.util;

import com.seedfinding.mcfeature.structure.RegionStructure;
import kaptainwutax.seedcrackerX.Features;
import kaptainwutax.seedcrackerX.SeedCracker;
import kaptainwutax.seedcrackerX.cracker.storage.DataStorage;
import kaptainwutax.seedcrackerX.cracker.storage.TimeMachine;
import kaptainwutax.seedcrackerX.finder.Finder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.biome.Biome;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the current cracker state into plain-language next steps, so the user
 * never has to guess what to do next: what is missing, and where to look for it
 * (including structures that can spawn in the biome the player is standing in).
 */
public final class Guide {
    private Guide() {
    }

    private static String t(String key) {
        return Language.getInstance().getOrDefault(key);
    }

    public static Component nextStep() {
        DataStorage storage = SeedCracker.get().getDataStorage();
        TimeMachine timeMachine = storage.getTimeMachine();

        if (timeMachine.worldSeeds.size() == 1) {
            return Component.translatable("guide.done", timeMachine.worldSeeds.iterator().next());
        }
        if (timeMachine.isRunning) {
            return Component.translatable("guide.working");
        }

        double liftingBits = storage.getLiftingBits();
        double baseBits = storage.getBaseBits();
        boolean liftingReady = liftingBits >= 40;
        boolean pillarsReady = storage.hasPillarData() && baseBits >= storage.getWantedBits();

        if (!timeMachine.structureSeeds.isEmpty()) {
            if (!storage.hasHashedSeed() && storage.getBiomeDataSize() < 7) {
                return Component.translatable("guide.needBiomes", storage.getBiomeDataSize());
            }
            return Component.translatable("guide.needMoreData");
        }
        if (liftingReady) {
            return Component.translatable("guide.liftingReady");
        }
        if (pillarsReady) {
            return Component.translatable("guide.pillarsReady");
        }

        int missingLift = Math.max(0, (int) Math.ceil(40 - liftingBits));
        int missingBase = Math.max(0, (int) Math.ceil(storage.getWantedBits() - baseBits));
        return Component.translatable("guide.collectStructures", missingLift, missingBase);
    }

    public static List<Component> fullGuide() {
        DataStorage storage = SeedCracker.get().getDataStorage();
        TimeMachine timeMachine = storage.getTimeMachine();

        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("guide.header"));
        lines.add(Component.translatable("guide.now",
                (int) storage.getBaseBits(), (int) storage.getLiftingBits(),
                storage.getBiomeDataSize(),
                timeMachine.structureSeeds.size(), timeMachine.worldSeeds.size()));
        lines.add(nextStep());

        List<Finder.Type> here = structuresHere();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null) {
            Biome biome = mc.level.getBiome(mc.player.blockPosition()).value();
            var key = mc.level.registryAccess().lookupOrThrow(Registries.BIOME).getKey(biome);
            String biomeName = key != null ? key.getPath() : "?";
            if (here.isEmpty()) {
                lines.add(Component.translatable("guide.hereNone", biomeName));
            } else {
                MutableComponent names = Component.empty();
                for (int i = 0; i < here.size(); i++) {
                    if (i > 0) names.append(", ");
                    names.append(Component.translatable(here.get(i).nameKey));
                }
                lines.add(Component.translatable("guide.here", biomeName, names));
            }
        }

        for (String key : WHERE_KEYS) {
            lines.add(Component.translatable(key));
        }
        lines.add(Component.translatable("guide.tip"));
        return lines;
    }

    private static final String[] WHERE_KEYS = {
            "guide.where.igloo",
            "guide.where.pyramidDesert",
            "guide.where.jungleTemple",
            "guide.where.swampHut",
            "guide.where.shipwreck",
            "guide.where.outpost",
            "guide.where.monument",
            "guide.where.portal",
            "guide.where.chambers",
            "guide.where.endCity",
            "guide.where.dungeon"
    };

    /** Structure types whose biome rules accept the biome the player is currently in. */
    public static List<Finder.Type> structuresHere() {
        List<Finder.Type> result = new ArrayList<>();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return result;

        Biome biome = mc.level.getBiome(mc.player.blockPosition()).value();
        var swapped = BiomeFixer.swap(biome);
        if (swapped == com.seedfinding.mcbiome.biome.Biomes.VOID
                || swapped == com.seedfinding.mcbiome.biome.Biomes.THE_VOID) {
            return result;
        }

        addIfValid(result, Features.IGLOO, Finder.Type.IGLOO, swapped);
        addIfValid(result, Features.DESERT_PYRAMID, Finder.Type.DESERT_TEMPLE, swapped);
        addIfValid(result, Features.JUNGLE_PYRAMID, Finder.Type.JUNGLE_TEMPLE, swapped);
        addIfValid(result, Features.SWAMP_HUT, Finder.Type.SWAMP_HUT, swapped);
        addIfValid(result, Features.SHIPWRECK, Finder.Type.SHIPWRECK, swapped);
        addIfValid(result, Features.PILLAGER_OUTPOST, Finder.Type.PILLAGER_OUTPOST, swapped);
        addIfValid(result, Features.MONUMENT, Finder.Type.MONUMENT, swapped);
        addIfValid(result, Features.END_CITY, Finder.Type.END_CITY, swapped);
        addIfValid(result, Features.RUINED_PORTAL_OVERWORLD, Finder.Type.RUINED_PORTAL, swapped);
        addIfValid(result, Features.TRIAL_CHAMBERS, Finder.Type.TRIAL_CHAMBERS, swapped);
        addIfValid(result, Features.BURIED_TREASURE, Finder.Type.BURIED_TREASURE, swapped);

        return result;
    }

    private static void addIfValid(List<Finder.Type> out, RegionStructure<?, ?> feature,
                                   Finder.Type type, com.seedfinding.mcbiome.biome.Biome biome) {
        if (feature != null && feature.isValidBiome(biome)) {
            out.add(type);
        }
    }
}
