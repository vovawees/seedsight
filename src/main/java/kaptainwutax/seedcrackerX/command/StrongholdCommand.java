package kaptainwutax.seedcrackerX.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import kaptainwutax.seedcrackerX.SeedCracker;
import kaptainwutax.seedcrackerX.cracker.storage.DataStorage;
import kaptainwutax.seedcrackerX.util.StrongholdTracker;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.locale.Language;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

public class StrongholdCommand extends ClientCommand {

    @Override
    public String getName() {
        return "stronghold";
    }

    @Override
    public void build(LiteralArgumentBuilder<FabricClientCommandSource> builder) {
        builder.executes(this::printStronghold);
    }

    private int printStronghold(CommandContext<FabricClientCommandSource> context) {
        var player = Minecraft.getInstance().player;
        if (player == null) return 0;

        BlockPos estimate = StrongholdTracker.getEstimate();
        if (estimate == null) {
            sendFeedback(Language.getInstance().getOrDefault("stronghold.notEnough")
                    .formatted(StrongholdTracker.getThrowCount()), ChatFormatting.YELLOW);
            return 0;
        }

        DataStorage storage = SeedCracker.get().getDataStorage();
        storage.waypoint = estimate;
        storage.waypointDimension = player.level().dimension();

        sendFeedback(Language.getInstance().getOrDefault("stronghold.estimate")
                .formatted(estimate.getX(), estimate.getZ(), StrongholdTracker.getThrowCount()), ChatFormatting.GREEN);
        return 0;
    }
}
