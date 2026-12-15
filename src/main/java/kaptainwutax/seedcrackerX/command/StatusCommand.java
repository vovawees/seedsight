package kaptainwutax.seedcrackerX.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import kaptainwutax.seedcrackerX.SeedCracker;
import kaptainwutax.seedcrackerX.config.Config;
import kaptainwutax.seedcrackerX.cracker.storage.DataStorage;
import kaptainwutax.seedcrackerX.cracker.storage.TimeMachine;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

public class StatusCommand extends ClientCommand {

    @Override
    public String getName() {
        return "status";
    }

    @Override
    public void build(LiteralArgumentBuilder<FabricClientCommandSource> builder) {
        builder.executes(this::printStatus);
    }

    private int printStatus(CommandContext<FabricClientCommandSource> context) {
        DataStorage storage = SeedCracker.get().getDataStorage();
        TimeMachine timeMachine = storage.getTimeMachine();
        Config config = Config.get();

        sendFeedback(translate("status.header"), ChatFormatting.AQUA);
        sendFeedback(translate("status.settings").formatted(config.active, config.getVersion(), config.render), ChatFormatting.GREEN);
        sendFeedback(translate("status.bits").formatted(
                (int) storage.getBaseBits(), (int) storage.getWantedBits(),
                (int) storage.getLiftingBits(),
                (int) storage.getDecoratorBits()), ChatFormatting.GREEN);
        sendFeedback(translate("status.biomes").formatted(storage.getBiomeDataSize()), ChatFormatting.GREEN);
        sendFeedback(translate("status.cracker").formatted(
                timeMachine.isRunning,
                timeMachine.structureSeeds.size(),
                timeMachine.worldSeeds.size(),
                storage.hasPillarData() ? "yes" : "no",
                TimeMachine.WORKER_COUNT), ChatFormatting.GREEN);

        if (storage.hasHashedSeed()) {
            sendFeedback(translate("status.hashedSeedPresent"), ChatFormatting.GREEN);
        } else {
            sendFeedback(translate("status.hashedSeedMissing"), ChatFormatting.YELLOW);
            sendFeedback(translate("status.hintBiomeFinder"), ChatFormatting.YELLOW);
        }
        return 0;
    }

    private static String translate(String key) {
        return Language.getInstance().getOrDefault(key);
    }
}
