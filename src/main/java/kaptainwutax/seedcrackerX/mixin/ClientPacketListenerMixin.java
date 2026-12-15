package kaptainwutax.seedcrackerX.mixin;

import com.seedfinding.mccore.rand.seed.WorldSeed;
import kaptainwutax.seedcrackerX.SeedCracker;
import kaptainwutax.seedcrackerX.config.Config;
import kaptainwutax.seedcrackerX.config.StructureSave;
import kaptainwutax.seedcrackerX.cracker.DataAddedEvent;
import kaptainwutax.seedcrackerX.cracker.HashedSeedData;
import kaptainwutax.seedcrackerX.finder.FinderQueue;
import kaptainwutax.seedcrackerX.finder.ReloadFinders;
import kaptainwutax.seedcrackerX.util.Database;
import kaptainwutax.seedcrackerX.util.Log;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    @Shadow
    private ClientLevel level;

    @Shadow public abstract Connection getConnection();

    @Inject(method = "handleLevelChunkWithLight", at = @At(value = "TAIL"))
    private void onChunkData(ClientboundLevelChunkWithLightPacket packet, CallbackInfo ci) {
        int chunkX = packet.x();
        int chunkZ = packet.z();
        FinderQueue.get().onChunkData(this.level, new ChunkPos(chunkX, chunkZ));
    }

    @Inject(method = "handleLogin", at = @At(value = "TAIL"))
    public void onGameJoin(ClientboundLoginPacket packet, CallbackInfo ci) {
        if (Minecraft.getInstance().getConnection() != null) {
            SeedCracker.detectServerVersion(Minecraft.getInstance().getConnection().serverBrand());
        }
        newDimension(false);
        tryDatabase();
        var preloaded = StructureSave.loadStructures();
        if (!preloaded.isEmpty()) {
            Log.warn("foundRestorableStructures", preloaded.size());
        }
    }

    @Inject(method = "handleRespawn", at = @At(value = "TAIL"))
    public void onPlayerRespawn(ClientboundRespawnPacket packet, CallbackInfo ci) {
        newDimension(true);
        tryDatabase();
    }

    @Unique
    private void newDimension(boolean dimensionChange) {
        DimensionType dimension = Minecraft.getInstance().level.dimensionType();
        ReloadFinders.reloadHeight(dimension.minY(), dimension.minY() + dimension.logicalHeight());

        // 26.4: the server no longer sends the hashed seed to the client, so it can only
        // be captured from the integrated server in singleplayer. In multiplayer the
        // cracker finishes via biome search instead (see TimeMachine.pokeBiomes).
        HashedSeedData hashedSeedData = captureHashedSeed();
        if (hashedSeedData != null) {
            if (SeedCracker.get().getDataStorage().addHashedSeedData(hashedSeedData, DataAddedEvent.POKE_BIOMES) && Config.get().active && dimensionChange) {
                Log.error(Log.translate("fetchedHashedSeed"));
                if (Config.get().debug) {
                    Log.error("Hashed seed [" + hashedSeedData.getHashedSeed() + "]");
                }
            }
        } else {
            SeedCracker.get().getDataStorage().schedule(DataAddedEvent.POKE_BIOMES::onDataAdded);
        }
    }

    @Unique
    private HashedSeedData captureHashedSeed() {
        Minecraft client = Minecraft.getInstance();
        if (client.hasSingleplayerServer() && client.level != null) {
            var serverLevel = client.getSingleplayerServer().getLevel(client.level.dimension());
            if (serverLevel != null) {
                return new HashedSeedData(WorldSeed.toHash(serverLevel.getSeed()));
            }
        }
        return null;
    }

    @Unique
    private void tryDatabase() {
        if (SeedCracker.get().getDataStorage().hashedSeedData == null) {
            return;
        }
        Long seed = Database.getSeed(this.getConnection().getRemoteAddress().toString(), SeedCracker.get().getDataStorage().hashedSeedData.getHashedSeed());
        if (seed == null) {
            return;
        }
        Log.printSeed("tmachine.foundWorldSeedFromDatabase", seed);
    }
}
