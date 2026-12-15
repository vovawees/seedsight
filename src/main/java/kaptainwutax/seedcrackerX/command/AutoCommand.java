package kaptainwutax.seedcrackerX.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import kaptainwutax.seedcrackerX.config.Config;
import kaptainwutax.seedcrackerX.util.Guide;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

public class AutoCommand extends ClientCommand {

    @Override
    public String getName() {
        return "auto";
    }

    @Override
    public void build(LiteralArgumentBuilder<FabricClientCommandSource> builder) {
        builder.executes(this::applyAuto);
    }

    private int applyAuto(CommandContext<FabricClientCommandSource> context) {
        Config.applyEasyProfile();
        sendFeedback(Language.getInstance().getOrDefault("auto.done"), ChatFormatting.GREEN);
        for (Component line : Guide.fullGuide()) {
            sendFeedback(line.getString(), ChatFormatting.GREEN);
        }
        return 0;
    }
}
