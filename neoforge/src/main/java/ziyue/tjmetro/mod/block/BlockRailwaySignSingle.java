package ziyue.tjmetro.mod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.server.level.ServerPlayer;
import org.mtr.block.BlockEntityExtension;
import org.mtr.block.IBlock;
import ziyue.tjmetro.mod.BlockEntityTypes;
import ziyue.tjmetro.mod.IGuiExtension;
import ziyue.tjmetro.mod.Registry;
import ziyue.tjmetro.mod.packet.PacketOpenBlockRailwaySignSingleScreen;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

/**
 * Single-sided railway sign. Stores up to two sign ids (front and back),
 * edited through the single railway sign screen.
 *
 * @author ZiYueCommentary
 * @see BlockEntity
 * @since 1.1.3
 */

public class BlockRailwaySignSingle extends Block implements IBlock, IBlockTooltip, EntityBlock
{
    public BlockRailwaySignSingle() {
        super(BlockBehaviour.Properties.of().lightLevel(state -> 15));
    }

    @Override
    public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx) {
        return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, ctx.getHorizontalDirection());
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        final Direction facing = IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING);
        final Direction hitSide = hit.getDirection();
        if (hitSide == facing.getCounterClockWise() || hitSide == facing.getClockWise())
            return InteractionResult.PASS;
        return IBlockExtension.checkHoldingBrushOrWrench(world, player, () -> Registry.sendPacketToClient(((ServerPlayer) player),
                new PacketOpenBlockRailwaySignSingleScreen(pos, hitSide == facing ? 1 : 0)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new BlockEntity(blockPos, blockState);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        final Direction facing = IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING);
        return Shapes.or(
                IBlock.getVoxelShapeByDirection(3.5, 3, 6, 12.5, 12, 10, facing),
                IBlock.getVoxelShapeByDirection(7.5, 12, 7.5, 8.5, 16, 8.5, facing)
        );
    }

    @Override
    public void addTooltips(ItemStack stack, @Nullable BlockGetter world, List<MutableComponent> tooltip, TooltipContext options) {
        IGuiExtension.addHoldShiftTooltip(tooltip, Component.translatable("tooltip.tjmetro.railway_sign_single"));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override
    public String getDescriptionId() {
        return "block.tjmetro.railway_sign_single";
    }

    public static class BlockEntity extends BlockEntityExtension
    {
        protected String[] signIds = new String[2];
        protected static final String KEY_SIGN_ID = "sign_id";

        public BlockEntity(BlockPos pos, BlockState state) {
            super(BlockEntityTypes.RAILWAY_SIGN_SINGLE.get(), pos, state);
        }

        @Override
        public void readNbt(CompoundTag compoundTag) {
            for (int i = 0; i < signIds.length; i++) {
                final String signId = compoundTag.getString(KEY_SIGN_ID + i);
                signIds[i] = signId.isEmpty() ? null : signId.toLowerCase(Locale.ENGLISH);
            }
        }

        @Override
        public void writeNbt(CompoundTag compoundTag) {
            for (int i = 0; i < signIds.length; i++) {
                compoundTag.putString(KEY_SIGN_ID + i, signIds[i] == null ? "" : signIds[i]);
            }
        }

        public void setData(int index, String signId) {
            this.signIds[index] = signId;
            setChanged();
        }

        public String getSignId(int index) {
            return signIds[index];
        }
    }
}
