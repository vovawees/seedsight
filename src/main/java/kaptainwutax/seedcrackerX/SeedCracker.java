package kaptainwutax.seedcrackerX;

import com.mojang.logging.LogUtils;
import com.seedfinding.mccore.version.MCVersion;
import kaptainwutax.seedcrackerX.api.SeedCrackerAPI;
import kaptainwutax.seedcrackerX.config.Config;
import kaptainwutax.seedcrackerX.cracker.storage.DataStorage;
import kaptainwutax.seedcrackerX.finder.FinderQueue;
import kaptainwutax.seedcrackerX.init.ClientCommands;
import kaptainwutax.seedcrackerX.util.Database;
import kaptainwutax.seedcrackerX.util.HudOverlay;
import kaptainwutax.seedcrackerX.util.Keybinds;
import kaptainwutax.seedcrackerX.util.Log;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.regex.Pattern;

public class SeedCracker implements ModInitializer {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final ArrayList<SeedCrackerAPI> entrypoints = new ArrayList<>();
    private static SeedCracker INSTANCE;
    private final DataStorage dataStorage = new DataStorage();

    public static SeedCracker get() {
        return INSTANCE;
    }

    @Override
    public void onInitialize() {
        INSTANCE = this;
        Config.load();
        Features.init(Config.get().getVersion());
        FabricLoader.getInstance().getEntrypointContainers("seedcrackerx", SeedCrackerAPI.class).forEach(entrypoint ->
                entrypoints.add(entrypoint.getEntrypoint()));

        FinderQueue.registerEvents();

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("seedcrackerx", "hud"), new HudOverlay());
        Keybinds.register();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> ClientCommands.registerCommands(dispatcher));

        Database.fetchSeeds();

        // The server MC version is auto-detected from the server brand string
        // on join (see ClientPacketListenerMixin), so users never have to hunt
        // for the right Version setting themselves.
    }

    private static final Pattern BRAND_VERSION = Pattern.compile("(\\d+\\.\\d+(?:\\.\\d+)?)");

    public static void detectServerVersion(String brand) {
        if (brand == null) return;

        var matcher = BRAND_VERSION.matcher(brand);
        if (!matcher.find()) return;

        MCVersion detected = MCVersion.fromString(matcher.group(1));
        if (detected == null || detected == Config.get().getVersion()) return;

        Config.get().setVersion(detected);
        Config.save();
        Log.warn("version.autoDetected", detected);
    }

    public DataStorage getDataStorage() {
        return this.dataStorage;
    }

    public void reset() {
        SeedCracker.get().getDataStorage().clear();
        FinderQueue.get().finderControl.deleteFinders();
    }
}
