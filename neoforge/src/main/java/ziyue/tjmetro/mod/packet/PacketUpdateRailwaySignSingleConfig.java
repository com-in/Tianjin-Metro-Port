package ziyue.tjmetro.mod.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.mtr.packet.PacketHandler;
import org.mtr.packet.PacketBufferReceiver;
import org.mtr.packet.PacketBufferSender;
import ziyue.tjmetro.mod.block.*;

/**
 * Persists a single sign id (front or back) for {@link BlockRailwaySignSingle}.
 *
 * @author ZiYueCommentary
 * @see BlockRailwaySignSingle.BlockEntity
 * @since 1.1.3
 */

public final class PacketUpdateRailwaySignSingleConfig extends PacketHandler
{
    private final BlockPos blockPos;
    private final int index;
    private final String signId;

    public PacketUpdateRailwaySignSingleConfig(PacketBufferReceiver packetBufferReceiver) {
        blockPos = BlockPos.of(packetBufferReceiver.readLong());
        index = packetBufferReceiver.readInt();
        final String packetSignId = packetBufferReceiver.readString();
        signId = packetSignId.isEmpty() ? null : packetSignId;
    }

    public PacketUpdateRailwaySignSingleConfig(BlockPos blockPos, int index, String signId) {
        this.blockPos = blockPos;
        this.index = index;
        this.signId = signId;
    }

    @Override
    public void write(PacketBufferSender packetBufferSender) {
        packetBufferSender.writeLong(blockPos.asLong());
        packetBufferSender.writeInt(index);
        packetBufferSender.writeString(signId == null ? "" : signId);
    }

    @Override
    public void runServer(MinecraftServer minecraftServer, ServerPlayer serverPlayerEntity) {
        if (index < 0 || index > 1 || !serverPlayerEntity.level().hasChunkAt(blockPos)) return;
        final BlockEntity entity = serverPlayerEntity.level().getBlockEntity(blockPos);
        if (entity instanceof BlockRailwaySignSingle.BlockEntity blockEntity) {
            blockEntity.setData(index, signId);
        }
    }
}
