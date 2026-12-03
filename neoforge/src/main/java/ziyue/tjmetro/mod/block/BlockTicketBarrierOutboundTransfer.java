package ziyue.tjmetro.mod.block;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.BlockGetter;
import org.mtr.block.BlockTicketBarrier;
import ziyue.tjmetro.mod.IGuiExtension;

import javax.annotation.Nullable;

import java.util.List;

/**
 * Ticket barrier variant used for outbound transfers: passing through it records
 * the station and time so the next entry can be charged at the transfer fare
 * instead of a full new journey. The actual logic lives in {@code TicketSystemMixin}.
 *
 * @author ZiYueCommentary
 * @see BlockTicketBarrier
 * @since 1.1.3
 */

public class BlockTicketBarrierOutboundTransfer extends BlockTicketBarrier implements IBlockTooltip
{
    public BlockTicketBarrierOutboundTransfer() {
        super(BlockBehaviour.Properties.of(), false);
    }

    @Override
    public void addTooltips(ItemStack stack, @Nullable BlockGetter world, List<MutableComponent> tooltip, Item.TooltipContext options) {
        IGuiExtension.addHoldShiftTooltip(tooltip, Component.translatable("tooltip.tjmetro.outbound_transfer"));
    }
}
