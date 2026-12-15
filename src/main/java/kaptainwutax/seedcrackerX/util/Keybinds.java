package kaptainwutax.seedcrackerX.util;

import kaptainwutax.seedcrackerX.SeedCracker;
import kaptainwutax.seedcrackerX.config.Config;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class Keybinds {
    private Keybinds() {
    }

    private static KeyMapping toggleHudKey;
    private static KeyMapping openGuiKey;

    public static void register() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("seedcrackerx", "main"));

        // GLFW key codes: RIGHT_SHIFT = 344, RIGHT_CONTROL = 345.
        toggleHudKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.seedcrackerx.toggle_hud", InputConstants.Type.KEYBOARD, 344, category),
                KeyMappingContext.IN_GAME);

        openGuiKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.seedcrackerx.open_gui", InputConstants.Type.KEYBOARD, 345, category),
                KeyMappingContext.IN_GAME);

        ClientTickEvents.END_CLIENT_TICK.register(Keybinds::tick);
    }

    private static void tick(Minecraft client) {
        while (toggleHudKey.consumeClick()) {
            Config.get().showHud = !Config.get().showHud;
            Config.save();
        }
        while (openGuiKey.consumeClick()) {
            if (SeedCracker.get() != null) {
                SeedCracker.get().getDataStorage().openGui = true;
            }
        }
        StrongholdTracker.tick(client);
    }
}
