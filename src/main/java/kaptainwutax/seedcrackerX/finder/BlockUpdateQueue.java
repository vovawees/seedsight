package kaptainwutax.seedcrackerX.finder;

import com.mojang.datafixers.util.Pair;
import kaptainwutax.seedcrackerX.SeedCracker;
import kaptainwutax.seedcrackerX.config.Config;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ThreadLocalRandom;

public class BlockUpdateQueue {
    // Deliberately slow: a burst of 5 packets per tick (100/s) is trivially
    // visible in server logs. Probing happens in small, jittered bursts.
    private static final int MAX_PROBES_PER_TICK = 2;

    private final Queue<Pair<Runnable, ArrayList<BlockPos>>> blocksAndAction = new LinkedList<>();
    private final HashSet<BlockPos> alreadyChecked = new HashSet<>();
    private int pauseTicks = 0;

    public boolean add(ArrayList<BlockPos> blockPoses, BlockPos originPos, Runnable operationAtEnd) {
        if (Config.get().passiveMode) {
            return false;
        }
        if (alreadyChecked.add(originPos)) {
            if (Config.get().probeJitter) {
                Collections.shuffle(blockPoses, ThreadLocalRandom.current());
            }
            blocksAndAction.add(new Pair<>(operationAtEnd, blockPoses));
            return true;
        }
        return false;
    }

    public void tick() {
        if (blocksAndAction.isEmpty() || Config.get().passiveMode) return;

        if (this.pauseTicks > 0) {
            this.pauseTicks--;
            return;
        }

        Pair<Runnable, ArrayList<BlockPos>> current = blocksAndAction.peek();
        ArrayList<BlockPos> currentBlocks = current.getSecond();
        for (int i = 0; i < MAX_PROBES_PER_TICK; i++) {
            if (currentBlocks.isEmpty()) {
                this.finishCurrent();
                if (blocksAndAction.isEmpty()) {
                    return;
                } else {
                    current = blocksAndAction.peek();
                    currentBlocks = current.getSecond();
                }
            }
            if (Minecraft.getInstance().getConnection() == null) {
                blocksAndAction.clear();
                return;
            }
            ServerboundPlayerActionPacket p = new ServerboundPlayerActionPacket(ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK, currentBlocks.remove(0),
                    Direction.DOWN);
            Minecraft.getInstance().getConnection().send(p);
        }

        if (Config.get().probeJitter) {
            this.pauseTicks = ThreadLocalRandom.current().nextInt(3);
        }
    }

    private void finishCurrent() {
        Pair<Runnable, ArrayList<BlockPos>> finished = blocksAndAction.poll();
        // Run on the shared cracker pool instead of a raw thread per dungeon.
        SeedCracker.get().getDataStorage().getTimeMachine().SERVICE.submit(finished.getFirst());
    }
}
