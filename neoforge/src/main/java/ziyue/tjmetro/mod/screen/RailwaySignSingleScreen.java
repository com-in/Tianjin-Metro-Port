package ziyue.tjmetro.mod.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.mtr.client.CustomResourceLoader;
import org.mtr.client.IDrawing;
import org.mtr.data.IGui;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.resource.SignResource;
import ziyue.tjmetro.mod.RegistryClient;
import ziyue.tjmetro.mod.block.BlockRailwaySignSingle;
import ziyue.tjmetro.mod.packet.PacketUpdateRailwaySignSingleConfig;

import javax.annotation.Nullable;

import static org.mtr.data.IGui.*;

import static ziyue.tjmetro.mod.screen.RailwaySignScreen.SIGN_BUTTON_SIZE;
import static ziyue.tjmetro.mod.screen.RailwaySignScreen.SIGN_SIZE;

/**
 * Editor for a single-sided {@link BlockRailwaySignSingle}. Only one sign id is
 * stored per face (front / back), selected through {@code allSignIds}.
 *
 * @author ZiYueCommentary
 * @see PacketUpdateRailwaySignSingleConfig
 * @since 1.1.3
 */

public class RailwaySignSingleScreen extends Screen implements IGui
{
    protected int editingIndex;
    protected int page;
    protected int totalPages;
    protected int columns;
    protected int rows;

    protected final BlockPos signPos;
    protected final int index;
    protected String signId;
    protected final ObjectArrayList<String> allSignIds = new ObjectArrayList<>();

    protected final Button buttonEdit;
    protected final Button[] buttonsSelection;
    protected final Button buttonClear;
    protected final Button buttonPrevPage;
    protected final Button buttonNextPage;

    protected static final int BUTTON_Y_START = (SQUARE_SIZE + SIGN_SIZE) * 2 + SIGN_BUTTON_SIZE / 2;

    public RailwaySignSingleScreen(BlockPos signPos, int signIndex) {
        super(Component.empty());
        editingIndex = -1;
        this.signPos = signPos;
        final ClientLevel world = Minecraft.getInstance().level;

        CustomResourceLoader.getSortedSigns().forEach(sign -> {
            if (!sign.hasCustomText) {
                allSignIds.add(sign.signId);
            }
        });

        if (world != null) {
            final BlockEntity entity = world.getBlockEntity(signPos);
            if (entity instanceof BlockRailwaySignSingle.BlockEntity entity1) {
                this.index = signIndex;
                signId = entity1.getSignId(signIndex);
            } else {
                this.index = -1;
                signId = null;
            }
        } else {
            throw new NullPointerException("World is null");
        }

        buttonEdit = Button.builder(Component.translatable("selectWorld.edit"), button -> edit(signIndex)).bounds(0, 0, 0, SQUARE_SIZE).build();

        buttonsSelection = new Button[allSignIds.size()];
        for (int i = 0; i < allSignIds.size(); i++) {
            final int selectionIndex = i;
            buttonsSelection[i] = Button.builder(Component.empty(), button -> setNewSignId(allSignIds.get(selectionIndex))).bounds(0, 0, 0, SIGN_BUTTON_SIZE).build();
        }

        buttonClear = Button.builder(Component.translatable("gui.mtr.reset_sign"), button -> setNewSignId(null)).bounds(0, 0, 0, SQUARE_SIZE).build();
        buttonPrevPage = Button.builder(Component.literal("<"), button -> setPage(page - 1)).bounds(0, 0, 0, SQUARE_SIZE).build();
        buttonNextPage = Button.builder(Component.literal(">"), button -> setPage(page + 1)).bounds(0, 0, 0, SQUARE_SIZE).build();
    }

    @Override
    protected void init() {
        super.init();

        IDrawing.setPositionAndWidth(buttonEdit, (width - SIGN_SIZE) / 2, SIGN_SIZE, SIGN_SIZE);
        addRenderableWidget(buttonEdit);

        columns = Math.max((width - SIGN_BUTTON_SIZE * 2) / SIGN_BUTTON_SIZE, 1);
        rows = Math.max((height - SIGN_SIZE - SQUARE_SIZE * 4) / SIGN_BUTTON_SIZE, 1);

        final int xOffsetSmall = (width - SIGN_BUTTON_SIZE * columns) / 2;

        totalPages = loopSigns((index, x, y) -> {
            IDrawing.setPositionAndWidth(buttonsSelection[index], xOffsetSmall + x, BUTTON_Y_START + y, SIGN_BUTTON_SIZE);
            buttonsSelection[index].visible = false;
            addRenderableWidget(buttonsSelection[index]);
        }, true);

        final int buttonClearX = (width - PANEL_WIDTH - SQUARE_SIZE * 4) / 2;
        final int buttonY = height - SQUARE_SIZE * 2;

        IDrawing.setPositionAndWidth(buttonClear, buttonClearX, buttonY, PANEL_WIDTH);
        buttonClear.visible = false;
        addRenderableWidget(buttonClear);

        IDrawing.setPositionAndWidth(buttonPrevPage, buttonClearX + PANEL_WIDTH, buttonY, SQUARE_SIZE);
        buttonPrevPage.visible = false;
        addRenderableWidget(buttonPrevPage);
        IDrawing.setPositionAndWidth(buttonNextPage, buttonClearX + PANEL_WIDTH + SQUARE_SIZE * 3, buttonY, SQUARE_SIZE);
        buttonNextPage.visible = false;
        addRenderableWidget(buttonNextPage);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        super.render(guiGraphics, mouseX, mouseY, delta);

        if (signId != null) {
            SignRenderer.drawSign(guiGraphics, signPos, signId, 1, new LongAVLTreeSet(), (width - SIGN_SIZE) / 2F, 0, SIGN_SIZE);
        }

        if (editingIndex >= 0) {
            final int xOffsetSmall = (width - SIGN_BUTTON_SIZE * columns) / 2;

            loopSigns((index, x, y) -> {
                final String selectionId = allSignIds.get(index);
                final SignResource sign = SignRenderer.getSign(selectionId);
                if (sign != null) {
                    final boolean moveRight = sign.hasCustomText && sign.getFlipCustomText();
                    SignRenderer.drawSign(guiGraphics, signPos, selectionId, sign.hasCustomText ? 3 : 1, new LongAVLTreeSet(), xOffsetSmall + x + (moveRight ? SIGN_BUTTON_SIZE * 2 : 0), BUTTON_Y_START + y, SIGN_BUTTON_SIZE);
                }
            }, false);

            guiGraphics.drawCenteredString(Minecraft.getInstance().font, String.format("%s/%s", page + 1, totalPages), (width - PANEL_WIDTH - SQUARE_SIZE * 4) / 2 + PANEL_WIDTH + SQUARE_SIZE * 2, height - SQUARE_SIZE * 2 + TEXT_PADDING, ARGB_WHITE);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        setPage(page + (int) Math.signum(-scrollY));
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onClose() {
        RegistryClient.sendPacketToServer(new PacketUpdateRailwaySignSingleConfig(signPos, index, signId));
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void resize(Minecraft client, int width, int height) {
        super.resize(client, width, height);
        buttonEdit.active = true;
        for (Button button : buttonsSelection) {
            button.visible = false;
        }
        editingIndex = -1;
    }

    protected int loopSigns(LoopSignsCallback loopSignsCallback, boolean ignorePage) {
        int pageCount = rows * columns;
        int columnSmall = 0;
        int rowSmall = 0;
        for (int i = 0; i < allSignIds.size(); i++) {
            final boolean onPage = i / pageCount == page;
            buttonsSelection[i].visible = onPage;
            if (ignorePage || onPage) {
                loopSignsCallback.loopSignsCallback(i, columnSmall * SIGN_BUTTON_SIZE, rowSmall * SIGN_BUTTON_SIZE);
            }

            columnSmall++;
            if (columnSmall >= columns) {
                columnSmall = 0;
                rowSmall++;
                if (rowSmall >= rows) {
                    rowSmall = 0;
                }
            }
        }
        return Math.max((allSignIds.size() + pageCount - 1) / pageCount, 1);
    }

    protected void edit(int editingIndex) {
        this.editingIndex = editingIndex;
        buttonClear.visible = true;
        setPage(page);
        buttonEdit.active = false;
    }

    protected void setNewSignId(@Nullable String newSignId) {
        signId = newSignId;
    }

    protected void setPage(int newPage) {
        page = Mth.clamp(newPage, 0, totalPages - 1);
        buttonPrevPage.visible = editingIndex >= 0 && page > 0;
        buttonNextPage.visible = editingIndex >= 0 && page < totalPages - 1;
    }

    @FunctionalInterface
    protected interface LoopSignsCallback
    {
        void loopSignsCallback(int index, int x, int y);
    }
}
