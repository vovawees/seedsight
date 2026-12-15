package kaptainwutax.seedcrackerX.util;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Navigation aid: remembers the flight lines of thrown eyes of ender and estimates
 * where they converge (the nearest stronghold), least-squares style. This does not
 * feed the seed cracker (stronghold placement cannot be expressed as per-chunk
 * start data); it only helps the player walk to the stronghold.
 */
public final class StrongholdTracker {
    private StrongholdTracker() {
    }

    private record EyeThrow(Vec3 origin, double dirX, double dirZ) {
    }

    private static final int MAX_THROWS = 16;
    private static final long STALE_TICKS = 20 * 60 * 10;

    private static final List<EyeThrow> THROWS = new ArrayList<>();
    private static final Set<Integer> SEEN_EYE_IDS = new HashSet<>();
    private static BlockPos estimate;
    private static long lastThrowTick;

    public static void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            clear();
            return;
        }

        long tick = mc.level.getGameTime();

        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof EyeOfEnder eye && SEEN_EYE_IDS.add(entity.getId())) {
                Vec3 vel = eye.getDeltaMovement();
                double len = Math.hypot(vel.x, vel.z);
                if (len > 1e-4) {
                    THROWS.add(new EyeThrow(eye.position(), vel.x / len, vel.z / len));
                    if (THROWS.size() > MAX_THROWS) {
                        THROWS.remove(0);
                    }
                    if (SEEN_EYE_IDS.size() > 512) {
                        SEEN_EYE_IDS.clear();
                    }
                    lastThrowTick = tick;
                    recompute(mc);
                }
            }
        }

        if (estimate != null && tick - lastThrowTick > STALE_TICKS) {
            estimate = null;
        }
    }

    private static void recompute(Minecraft mc) {
        if (THROWS.size() < 2) {
            estimate = null;
            return;
        }

        // Least squares point minimizing squared distance to all throw lines (XZ plane).
        double a00 = 0, a01 = 0, a11 = 0, b0 = 0, b1 = 0;
        for (EyeThrow t : THROWS) {
            double m00 = 1 - t.dirX() * t.dirX();
            double m01 = -t.dirX() * t.dirZ();
            double m11 = 1 - t.dirZ() * t.dirZ();
            a00 += m00;
            a01 += m01;
            a11 += m11;
            b0 += m00 * t.origin.x + m01 * t.origin.z;
            b1 += m01 * t.origin.x + m11 * t.origin.z;
        }

        double det = a00 * a11 - a01 * a01;
        if (Math.abs(det) < 1e-9) {
            estimate = null;
            return;
        }

        double x = (b0 * a11 - b1 * a01) / det;
        double z = (a00 * b1 - a01 * b0) / det;
        estimate = BlockPos.containing(x, mc.player.getY(), z);
    }

    public static BlockPos getEstimate() {
        return estimate;
    }

    public static int getThrowCount() {
        return THROWS.size();
    }

    private static void clear() {
        THROWS.clear();
        SEEN_EYE_IDS.clear();
        estimate = null;
    }
}
