package kaptainwutax.seedcrackerX.util;

import kaptainwutax.seedcrackerX.SeedCracker;
import kaptainwutax.seedcrackerX.config.Config;
import kaptainwutax.seedcrackerX.cracker.storage.DataStorage;
import kaptainwutax.seedcrackerX.cracker.storage.TimeMachine;
import kaptainwutax.seedcrackerX.finder.Finder;
import kaptainwutax.seedcrackerX.finder.FinderQueue;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class HudOverlay implements HudElement {

    private static final int BG_COLOR = 0x9A000000;
    private static final int TITLE_COLOR = 0xFFFFD24A;
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int GOOD_COLOR = 0xFF55FF55;
    private static final int WARN_COLOR = 0xFFFFAA00;

    private record Line(Component text, int color) {
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        Config config = Config.get();
        if (!config.showHud || !config.active) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.screen() != null) return;

        DataStorage storage = SeedCracker.get().getDataStorage();
        TimeMachine timeMachine = storage.getTimeMachine();
        Font font = mc.font;

        List<Line> lines = new ArrayList<>();
        lines.add(new Line(Component.translatable("title"), TITLE_COLOR));

        int baseBits = (int) storage.getBaseBits();
        int wantedBits = (int) storage.getWantedBits();
        int liftingBits = (int) storage.getLiftingBits();
        lines.add(new Line(Component.translatable("hud.bits", baseBits, wantedBits, liftingBits),
                baseBits >= wantedBits ? GOOD_COLOR : TEXT_COLOR));

        int biomes = storage.getBiomeDataSize();
        lines.add(new Line(Component.translatable("hud.biomes", biomes), biomes >= 7 ? GOOD_COLOR : TEXT_COLOR));

        if (timeMachine.worldSeeds.size() == 1) {
            long seed = timeMachine.worldSeeds.iterator().next();
            lines.add(new Line(Component.translatable("hud.seed", seed), GOOD_COLOR));
        } else if (timeMachine.isRunning) {
            lines.add(new Line(Component.translatable("hud.cracking",
                    timeMachine.structureSeeds.size(), timeMachine.worldSeeds.size()), WARN_COLOR));
        } else {
            lines.add(new Line(Component.translatable("hud.idle"), TEXT_COLOR));
        }

        Line nearest = nearestStructureLine(storage);
        if (nearest != null) lines.add(nearest);

        if (storage.waypoint != null && mc.player.level().dimension() == storage.waypointDimension) {
            lines.add(waypointLine(mc, storage.waypoint));
        }

        BlockPos stronghold = StrongholdTracker.getEstimate();
        if (stronghold != null) {
            lines.add(new Line(Component.translatable("hud.stronghold", stronghold.getX(), stronghold.getZ()), WARN_COLOR));
        }

        lines.add(new Line(Guide.nextStep(), WARN_COLOR));

        int x = 6;
        int y = 6;
        int lineHeight = font.lineHeight + 2;
        int maxWidth = 0;
        for (Line line : lines) {
            maxWidth = Math.max(maxWidth, font.width(line.text()));
        }

        graphics.fill(x - 3, y - 3, x + maxWidth + 3, y + lines.size() * lineHeight + 1, BG_COLOR);
        for (Line line : lines) {
            graphics.text(font, line.text(), x, y, line.color(), true);
            y += lineHeight;
        }
    }

    private Line nearestStructureLine(DataStorage storage) {
        var player = Minecraft.getInstance().player;
        if (player == null) return null;

        Finder.Type bestType = null;
        BlockPos bestPos = null;
        double bestDistSq = Double.MAX_VALUE;

        for (Map.Entry<Finder.Type, Queue<Finder>> entry : FinderQueue.get().finderControl.getActiveFindersByType().entrySet()) {
            for (Finder finder : entry.getValue()) {
                if (finder.getCuboids().isEmpty()) continue;
                BlockPos pos = finder.getCuboids().get(0).getCenterPos();
                double dx = pos.getX() - player.getX();
                double dz = pos.getZ() - player.getZ();
                double distSq = dx * dx + dz * dz;
                if (distSq < bestDistSq) {
                    bestDistSq = distSq;
                    bestType = entry.getKey();
                    bestPos = pos;
                }
            }
        }

        if (bestPos == null) return null;

        int dist = (int) Math.sqrt(bestDistSq);
        String dir = direction(player.getX(), player.getZ(), bestPos.getX(), bestPos.getZ());

        Component text = Component.translatable("hud.nearest",
                Component.translatable(bestType.nameKey),
                bestPos.getX(), bestPos.getY(), bestPos.getZ(), dist, dir);
        return new Line(text, GOOD_COLOR);
    }

    private Line waypointLine(Minecraft mc, BlockPos waypoint) {
        var player = mc.player;
        int dist = (int) Math.hypot(waypoint.getX() - player.getX(), waypoint.getZ() - player.getZ());
        String dir = direction(player.getX(), player.getZ(), waypoint.getX(), waypoint.getZ());
        return new Line(Component.translatable("hud.waypoint",
                waypoint.getX(), waypoint.getY(), waypoint.getZ(), dist, dir), 0xFF55EEFF);
    }

    private static String direction(double fromX, double fromZ, double toX, double toZ) {
        double dx = toX - fromX;
        double dz = toZ - fromZ;
        double bearing = (Math.toDegrees(Math.atan2(dx, -dz)) + 360.0) % 360.0;
        String[] dirs = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        return Language.getInstance().getOrDefault("hud.dir." + dirs[(int) Math.round(bearing / 45.0) % 8]);
    }
}
