package net.hosenka.shinobiculinary.client.gui;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMachine;

public abstract class GuiChakraMachineBase extends GuiContainer {
    private static final ResourceLocation GUI_TEXTURE =
            new ResourceLocation(ShinobiCulinary.MODID, "textures/gui/chakramachine.png");
    private static final ResourceLocation ARROW_TEXTURE =
            new ResourceLocation(ShinobiCulinary.MODID, "textures/gui/chakramachine_arrow.png");

    protected final InventoryPlayer playerInventory;
    protected final TileEntityChakraMachine tileEntity;
    private final String containerKey;

    public GuiChakraMachineBase(InventoryPlayer playerInv, TileEntityChakraMachine te, String containerKey) {
        super(null); // container will be provided by subclass
        this.playerInventory = playerInv;
        this.tileEntity = te;
        this.containerKey = containerKey;
        this.xSize = ChakraMillLayout.X_SIZE;
        this.ySize = ChakraMillLayout.Y_SIZE;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String name = I18n.format(containerKey);
        fontRenderer.drawString(name, (xSize / 2 - fontRenderer.getStringWidth(name) / 2), 6, 4210752);
        fontRenderer.drawString(playerInventory.getDisplayName().getUnformattedText(), 8, ySize - 96 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(GUI_TEXTURE);
        int x = (width - xSize) / 2;
        int y = (height - ySize) / 2;

        drawTexturedModalRect(x, y, 0, 0, xSize, ySize);

        // draw arrow progress
        int progress = tileEntity.getCookProgressScaled(41);
        if (progress > 0) {
            mc.getTextureManager().bindTexture(ARROW_TEXTURE);
            drawModalRectWithCustomSizedTexture(x + 68, y + 28, 0, 0, progress, 28, 41, 28);
        }
    }
}
