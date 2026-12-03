package ziyue.tjmetro.mod.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.mtr.MTR;
import org.mtr.block.IBlock;
import org.mtr.client.IDrawing;
import org.mtr.data.IGui;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.render.BlockEntityRendererExtension;
import org.mtr.render.MainRenderer;
import org.mtr.render.QueuedRenderLayer;
import org.mtr.render.StoredMatrixTransformations;
import ziyue.tjmetro.mod.block.BlockRailwaySignSingle;

import static org.mtr.data.IGui.*;

/**
 * Renders a {@link BlockRailwaySignSingle}: one sign on the front face and one on the back,
 * drawn through {@link RenderRailwaySignWallDouble#drawSign} so that exits / lines / platforms /
 * stations render identically to the double-sided signs.
 *
 * @author ZiYueCommentary
 * @see BlockRailwaySignSingle
 * @since 1.1.3
 */

public class RenderRailwaySignSingle<T extends BlockRailwaySignSingle.BlockEntity> extends BlockEntityRendererExtension<T> implements IBlock, IGui, IDrawing
{
    public RenderRailwaySignSingle(BlockEntityRendererProvider.Context dispatcher) {
    }

    @Override
    public void render(T entity, PoseStack graphicsHolder, MultiBufferSource bufferSource, ClientLevel level, LocalPlayer player, float tickDelta, int light, int overlay) {
        final Level world = entity.getLevel();
        if (world == null) {
            return;
        }

        final BlockPos pos = entity.getBlockPos();
        final BlockState state = world.getBlockState(pos);

        final Direction facing = IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING);

        final StoredMatrixTransformations storedMatrixTransformations = new StoredMatrixTransformations(
                0.5 + entity.getBlockPos().getX(), 0.5 + entity.getBlockPos().getY(), 0.5 + entity.getBlockPos().getZ());
        storedMatrixTransformations.add(graphicsHolderNew -> {
            graphicsHolderNew.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            graphicsHolderNew.mulPose(Axis.ZP.rotationDegrees(180));
            graphicsHolderNew.translate(-0.25, -0.218, -0.1);
        });
        renderSign(graphicsHolder, bufferSource, storedMatrixTransformations, facing, pos, entity.getSignId(0));

        final StoredMatrixTransformations storedMatrixTransformations1 = storedMatrixTransformations.copy();
        storedMatrixTransformations1.add(graphicsHolderNew -> {
            graphicsHolderNew.mulPose(Axis.YP.rotationDegrees(180));
            graphicsHolderNew.translate(-0.5, 0, -0.2);
        });
        renderSign(graphicsHolder, bufferSource, storedMatrixTransformations1, facing, pos, entity.getSignId(1));
    }

    protected void renderSign(PoseStack graphicsHolder, MultiBufferSource bufferSource, StoredMatrixTransformations storedMatrixTransformations, Direction facing, BlockPos pos, String signId) {
        MainRenderer.scheduleRender(ResourceLocation.fromNamespaceAndPath(MTR.MOD_ID, "textures/block/white.png"), false, QueuedRenderLayer.LIGHT, (poseStack, vertexConsumer, offset) -> {
            storedMatrixTransformations.transform(poseStack, offset);
            IDrawing.drawTexture(poseStack, vertexConsumer, 0, 0, SMALL_OFFSET, 0.5F, 0.5F, SMALL_OFFSET, facing, ARGB_BLACK, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        });
        if (signId != null) {
            final RenderRailwaySignHelper.DrawTexture drawTexture = (textureId, x, y, size, flipTexture) -> MainRenderer.scheduleRender(textureId, true, QueuedRenderLayer.LIGHT_TRANSLUCENT, (poseStack, vertexConsumer, offset) -> {
                storedMatrixTransformations.transform(poseStack, offset);
                IDrawing.drawTexture(poseStack, vertexConsumer, x, y, size, size, flipTexture ? 1 : 0, 0, flipTexture ? 0 : 1, 1, facing, -1, LightTexture.FULL_BRIGHT);
                poseStack.popPose();
            });
            RenderRailwaySignWallDouble.drawSign(graphicsHolder, bufferSource, storedMatrixTransformations, pos, signId,
                    0, 0, 0.5F, 0.5F, 0.5F,
                    new LongAVLTreeSet(), facing, ARGB_BLACK, drawTexture, false);
        }
    }
}
