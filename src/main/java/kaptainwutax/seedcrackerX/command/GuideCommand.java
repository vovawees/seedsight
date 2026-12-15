package kaptainwutax.seedcrackerX.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import kaptainwutax.seedcrackerX.util.Guide;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

public class GuideCommand extends ClientCommand {

    @Override
    public String getName() {
        return "guide";
    }

    @Override
    public void build(LiteralArgumentBuilder<FabricClientCommandSource> builder) {
        builder.executes(this::printGuide);
    }

    private int printGuide(CommandContext<FabricClientCommandSource> context) {
        for (Component line : Guide.fullGuide()) {
            sendFeedback(line.getString(), ChatFormatting.GREEN);
        }
        return 0;
    }
}
