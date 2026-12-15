package kaptainwutax.seedcrackerX.config;

import com.seedfinding.mccore.version.MCVersion;
import kaptainwutax.seedcrackerX.SeedCracker;
import kaptainwutax.seedcrackerX.command.DatabaseCommand;
import kaptainwutax.seedcrackerX.cracker.HashedSeedData;
import kaptainwutax.seedcrackerX.finder.Finder;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.impl.builders.DropdownMenuBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


public class ConfigScreen {

    private static final Config config = Config.get();

    private ArrayList<MCVersion> getSupportedVersions() {
        ArrayList<MCVersion> newerVersions = new ArrayList<>();
        for (MCVersion version : MCVersion.values()) {
            if (version.isOlderThan(MCVersion.v1_8)) continue;
            newerVersions.add(version);
        }
        return newerVersions;
    }

    private MCVersion mcVersionFromString(String version) {
        MCVersion mcVersion = MCVersion.fromString(version);
        if (mcVersion == null) return MCVersion.latest();
        return mcVersion;
    }

    public Screen getConfigScreenByCloth(Screen parent) {

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("title"))
                .setDefaultBackgroundTexture(Identifier.parse("minecraft:textures/block/blackstone.png"))
                .setTransparentBackground(true);
        ConfigEntryBuilder eb = builder.entryBuilder();

        //=============================CONFIG========================
        ConfigCategory settings = builder.getOrCreateCategory(Component.translatable("settings"));

        settings.addEntry(eb.startBooleanToggle(Component.translatable("settings.active"), config.active)
                .setTooltip(Component.translatable("settings.activeExplained"))
                .setSaveConsumer(val -> config.active = val).build());
        settings.addEntry(eb.startBooleanToggle(Component.translatable("settings.easyMode"), config.easyMode)
                .setTooltip(Component.translatable("settings.easyModeExplained"))
                .setSaveConsumer(val -> {
                    if (val) {
                        Config.applyEasyProfile();
                    } else {
                        config.easyMode = false;
                    }
                }).build());
        settings.addEntry(eb.startEnumSelector(Component.translatable("settings.outline"), Config.RenderType.class, config.render)
                .setTooltip(Component.translatable("settings.outlineExplained"))
                .setSaveConsumer(val -> config.render = val).build());
        settings.addEntry(eb.startBooleanToggle(Component.translatable("settings.showHud"), config.showHud)
                .setSaveConsumer(val -> config.showHud = val).build());
        settings.addEntry(eb.startBooleanToggle(Component.translatable("settings.structureBeacons"), config.structureBeacons)
                .setSaveConsumer(val -> config.structureBeacons = val).build());
        settings.addEntry(eb.startDropdownMenu(Component.translatable("settings.version"), DropdownMenuBuilder.TopCellElementBuilder.of(config.getVersion(), this::mcVersionFromString))
                .setSelections(getSupportedVersions())
                .setSuggestionMode(false)
                .setDefaultValue(config.getVersion())
                .setSaveConsumer(config::setVersion)
                .build());
        settings.addEntry(eb.startBooleanToggle(Component.translatable("settings.passiveMode"), config.passiveMode)
                .setTooltip(Component.translatable("settings.passiveExplained"))
                .setSaveConsumer(val -> config.passiveMode = val).build());
        settings.addEntry(eb.startBooleanToggle(Component.translatable("settings.probeJitter"), config.probeJitter)
                .setTooltip(Component.translatable("settings.probeJitterExplained"))
                .setSaveConsumer(val -> config.probeJitter = val).build());

        ConfigCategory structures = builder.getOrCreateCategory(Component.translatable("category.structures"));
        for (Finder.Type finder : Finder.Type.getForCategory(Finder.Category.STRUCTURES)) {
            structures.addEntry(eb.startBooleanToggle(Component.translatable(finder.nameKey), finder.enabled.get()).setSaveConsumer(val -> finder.enabled.set(val)).build());
        }

        ConfigCategory decorators = builder.getOrCreateCategory(Component.translatable("category.decorators"));
        for (Finder.Type finder : Finder.Type.getForCategory(Finder.Category.DECORATORS)) {
            decorators.addEntry(eb.startBooleanToggle(Component.translatable(finder.nameKey), finder.enabled.get()).setSaveConsumer(val -> finder.enabled.set(val)).build());
        }
        for (Finder.Type finder : Finder.Type.getForCategory(Finder.Category.BIOMES)) {
            var toggle = eb.startBooleanToggle(Component.translatable(finder.nameKey), finder.enabled.get());
            if (finder == Finder.Type.BIOME) {
                toggle.setTooltip(Component.translatable("settings.biomeExplained"));
            }
            decorators.addEntry(toggle.setSaveConsumer(val -> finder.enabled.set(val)).build());
        }

        ConfigCategory database = builder.getOrCreateCategory(Component.translatable("category.database"));
        database.addEntry(eb.startBooleanToggle(Component.translatable("settings.database"), config.databaseSubmits)
                .setSaveConsumer(val -> config.databaseSubmits = val).build());
        database.addEntry(eb.startBooleanToggle(Component.translatable("settings.hideNameDatabase"), config.anonymusSubmits)
                .setSaveConsumer(val -> config.anonymusSubmits = val).build());
        database.addEntry(eb.startTextDescription(Component.translatable("settings.openDatabase").withStyle(s -> s
                .withClickEvent(new ClickEvent.OpenUrl(DatabaseCommand.DATABASE_URL))
                .withHoverEvent(new HoverEvent.ShowText(Component.literal("google sheet")))
                .withColor(ChatFormatting.BLUE)
                .withUnderlined(true)
                .withItalic(true)))
                .build());

        ConfigCategory advanced = builder.getOrCreateCategory(Component.translatable("category.advanced"));
        advanced.addEntry(eb.startBooleanToggle(Component.translatable("settings.antiXrayMode"), config.antiXrayBypass).setSaveConsumer(val -> config.antiXrayBypass = val).build());
        advanced.addEntry(eb.startTextDescription(Component.translatable("settings.antiAntiXrayExplained")).build());

        //=============================INFO========================
        ConfigCategory info = builder.getOrCreateCategory(Component.translatable("info"));
        //Clear data
        info.addEntry(eb.startBooleanToggle(Component.translatable("info.clearData"), false).setSaveConsumer(val -> {
            if (val) {
                SeedCracker.get().reset();
            }
        }).build());
        //List worldseeds
        Set<Long> worldSeeds = SeedCracker.get().getDataStorage().getTimeMachine().worldSeeds;
        if (!worldSeeds.isEmpty()) {
            SubCategoryBuilder world = eb.startSubCategory(Component.translatable("info.worldSeeds"));
            for (long worldSeed : worldSeeds) {
                world.add(eb.startTextField(Component.literal(""), String.valueOf(worldSeed)).build());
            }
            info.addEntry(world.setExpanded(true).build());
        } else {
            info.addEntry(eb.startTextDescription(Component.translatable("info.noWorldSeeds")).build());
        }
        //List structureseeds
        Set<Long> structureSeeds = SeedCracker.get().getDataStorage().getTimeMachine().structureSeeds;
        if (!structureSeeds.isEmpty()) {
            SubCategoryBuilder struc = eb.startSubCategory(Component.translatable("info.structureSeeds"));
            for (long structureSeed : structureSeeds) {
                struc.add(eb.startTextField(Component.literal(""), String.valueOf(structureSeed)).build());
            }
            info.addEntry(struc.setExpanded(true).build());
        } else {
            info.addEntry(eb.startTextDescription(Component.translatable("info.noStructureSeeds")).build());
        }

        if (config.debug) {
            //List pillarseeds
            List<Integer> pillarSeeds = SeedCracker.get().getDataStorage().getTimeMachine().pillarSeeds;
            if (pillarSeeds != null) {
                SubCategoryBuilder pillar = eb.startSubCategory(Component.translatable("info.pillarSeeds"));
                for (long structureSeed : pillarSeeds) {
                    pillar.add(eb.startTextField(Component.literal(""), String.valueOf(structureSeed)).build());
                }
                info.addEntry(pillar.setExpanded(true).build());
            } else {
                info.addEntry(eb.startTextDescription(Component.translatable("info.noPillarSeeds")).build());
            }
            //Hashed seed
            HashedSeedData hashedSeed = SeedCracker.get().getDataStorage().hashedSeedData;
            if (hashedSeed != null) {
                info.addEntry(eb.startTextField(Component.translatable("info.hashedSeed"), String.valueOf(hashedSeed.getHashedSeed())).build());
            } else {
                info.addEntry(eb.startTextDescription(Component.translatable("info.noHashedSeed")).build());
            }
        }

        builder.setSavingRunnable(Config::save);

        return builder.build();

    }
}
