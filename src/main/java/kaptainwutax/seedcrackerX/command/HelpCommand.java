package kaptainwutax.seedcrackerX.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.*;

public class HelpCommand extends ClientCommand {

    private static final String[] LINES = {
            "help.header",
            "help.status",
            "help.data",
            "help.cracker",
            "help.finder",
            "help.gui",
            "help.render",
            "help.version",
            "help.waypoint",
            "help.guide",
            "help.auto",
            "help.keys"
    };

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public void build(LiteralArgumentBuilder<FabricClientCommandSource> builder) {
        builder.executes(this::printHelp);
    }

    private int printHelp(CommandContext<FabricClientCommandSource> context) {
        for (String key : LINES) {
            sendFeedback(Language.getInstance().getOrDefault(key), ChatFormatting.GREEN);
        }
        return 0;
    }
}
