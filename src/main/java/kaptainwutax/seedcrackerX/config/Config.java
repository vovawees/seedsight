package kaptainwutax.seedcrackerX.config;


import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.seedfinding.mccore.version.MCVersion;
import kaptainwutax.seedcrackerX.Features;
import kaptainwutax.seedcrackerX.util.FeatureToggle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;

public class Config {
    private static final Logger logger = LoggerFactory.getLogger("config");

    private static final File file = new File(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().toFile(), "seedcracker.json");
    private static Config INSTANCE = new Config();
    public FeatureToggle buriedTreasure = new FeatureToggle(true);
    public FeatureToggle desertTemple = new FeatureToggle(true);
    public FeatureToggle endCity = new FeatureToggle(true);
    public FeatureToggle jungleTemple = new FeatureToggle(true);
    public FeatureToggle monument = new FeatureToggle(true);
    public FeatureToggle swampHut = new FeatureToggle(true);
    public FeatureToggle shipwreck = new FeatureToggle(true);
    public FeatureToggle outpost = new FeatureToggle(true);
    public FeatureToggle igloo = new FeatureToggle(true);
    public FeatureToggle trialChambers = new FeatureToggle(true);
    public FeatureToggle ruinedPortal = new FeatureToggle(true);
    public FeatureToggle endPillars = new FeatureToggle(true);
    public FeatureToggle endGateway = new FeatureToggle(false);
    public FeatureToggle dungeon = new FeatureToggle(true);
    public FeatureToggle emeraldOre = new FeatureToggle(false);
    public FeatureToggle desertWell = new FeatureToggle(false);
    public FeatureToggle warpedFungus = new FeatureToggle(false);
    // On by default: since 26.4 multiplayer clients no longer receive the hashed seed,
    // so biome data is required to finish a search there. Existing config files win.
    public FeatureToggle biome = new FeatureToggle(true);
    public RenderType render = RenderType.XRAY;
    public boolean active = true;
    public boolean debug = false;
    public boolean antiXrayBypass = true;
    public boolean showHud = true;
    public boolean easyMode = false;
    public boolean structureBeacons = true;
    // Stealth: when enabled the mod never sends probe packets to the server
    // (no anti-xray block probing) and behaves purely passively.
    public boolean passiveMode = false;
    // Randomizes probe order and pauses between probe bursts.
    public boolean probeJitter = true;
    private MCVersion version = MCVersion.latest();
    public boolean databaseSubmits = false;
    public boolean anonymusSubmits = false;

    public static void save() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        // make sure that the config directory exists
        file.getParentFile().mkdirs();

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(INSTANCE, writer);
        } catch (IOException e) {
            logger.error("seedcracker couldn't save config", e);
        }
    }

    public static void load() {
        Gson gson = new Gson();

        if (!file.exists()) return;

        try (Reader reader = new FileReader(file)) {
            INSTANCE = gson.fromJson(reader, Config.class);
        } catch (Exception e) {
            logger.error("seedcracker couldn't load config, deleting it...", e);
            file.delete();
        }
    }

    public static Config get() {
        return INSTANCE;
    }

    /**
     * One-click profile for players who do not want to configure anything:
     * mod on, XRAY outlines, all structure finders + biome finder + end pillars on.
     * Legacy decorators (emerald ore, desert well, warped fungus, end gateway)
     * stay off because their data is invalid on modern versions.
     */
    public static void applyEasyProfile() {
        Config c = get();
        c.active = true;
        c.render = RenderType.XRAY;
        c.showHud = true;
        c.structureBeacons = true;
        c.biome.set(true);
        c.endPillars.set(true);
        for (kaptainwutax.seedcrackerX.finder.Finder.Type type
                : kaptainwutax.seedcrackerX.finder.Finder.Type.getForCategory(kaptainwutax.seedcrackerX.finder.Finder.Category.STRUCTURES)) {
            type.enabled.set(true);
        }
        c.easyMode = true;
        save();
    }

    public MCVersion getVersion() {
        return version;
    }

    public void setVersion(MCVersion version) {
        if (this.version == version) return;
        this.version = version;
        Features.init(version);
    }

    public enum RenderType {
        OFF, ON, XRAY
    }
}
