package net.hosenka.shinobiculinary.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.hosenka.shinobiculinary.common.container.ContainerChakraMill;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMill;

public class GuiChakraMill extends GuiChakraMachineBase {

    public GuiChakraMill(InventoryPlayer playerInv, TileEntityChakraMill te) {
        // Localization key for GUI title:
        // container.chakra_mill=Chakra Mill
        super(playerInv, te, "container.chakra_mill");
        this.inventorySlots = new ContainerChakraMill(playerInv, te);
    }
}
