package kaptainwutax.seedcrackerX.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import kaptainwutax.seedcrackerX.SeedCracker;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.locale.Language;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

public class WaypointCommand extends ClientCommand {

    @Override
    public String getName() {
        return "waypoint";
    }

    @Override
    public void build(LiteralArgumentBuilder<FabricClientCommandSource> builder) {
        builder.then(literal("set").executes(this::setWaypoint));
        builder.then(literal("clear").executes(this::clearWaypoint));
    }

    private int setWaypoint(CommandContext<FabricClientCommandSource> context) {
        var player = Minecraft.getInstance().player;
        if (player == null) return 0;

        BlockPos pos = player.blockPosition();
        SeedCracker.get().getDataStorage().waypoint = pos;
        SeedCracker.get().getDataStorage().waypointDimension = player.level().dimension();
        sendFeedback(Language.getInstance().getOrDefault("waypoint.set").formatted(
                pos.getX(), pos.getY(), pos.getZ()), ChatFormatting.GREEN);
        return 0;
    }

    private int clearWaypoint(CommandContext<FabricClientCommandSource> context) {
        SeedCracker.get().getDataStorage().waypoint = null;
        SeedCracker.get().getDataStorage().waypointDimension = null;
        sendFeedback(Language.getInstance().getOrDefault("waypoint.cleared"), ChatFormatting.GREEN);
        return 0;
    }
}
