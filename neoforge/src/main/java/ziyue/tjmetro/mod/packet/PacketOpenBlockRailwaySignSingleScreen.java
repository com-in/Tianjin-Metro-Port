package ziyue.tjmetro.mod.packet;

import net.minecraft.core.BlockPos;
import org.mtr.packet.PacketHandler;
import org.mtr.packet.PacketBufferReceiver;
import org.mtr.packet.PacketBufferSender;

/**
 * Opens the single railway sign editor on the client.
 *
 * @author ZiYueCommentary
 * @since 1.1.3
 */

public final class PacketOpenBlockRailwaySignSingleScreen extends PacketHandler
{
    private final BlockPos blockPos;
    private final int index;

    public PacketOpenBlockRailwaySignSingleScreen(PacketBufferReceiver packetBufferReceiver) {
        blockPos = BlockPos.of(packetBufferReceiver.readLong());
        index = packetBufferReceiver.readInt();
    }

    public PacketOpenBlockRailwaySignSingleScreen(BlockPos blockPos, int index) {
        this.blockPos = blockPos;
        this.index = index;
    }

    @Override
    public void write(PacketBufferSender packetBufferSender) {
        packetBufferSender.writeLong(blockPos.asLong());
        packetBufferSender.writeInt(index);
    }

    @Override
    public void runClient() {
        ClientPacketHelper.openRailwaySignSingleScreen(blockPos, index);
    }
}
