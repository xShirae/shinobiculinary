package net.hosenka.shinobiculinary.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.hosenka.shinobiculinary.common.container.ContainerChakraSteamer;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraSteamer;

public class GuiChakraSteamer extends GuiChakraMachineBase {

    public GuiChakraSteamer(InventoryPlayer playerInv, TileEntityChakraSteamer te) {
        // Use localization key below:
        // container.chakra_steamer=Chakra Steamer
        super(playerInv, te, "container.chakra_steamer");
        this.inventorySlots = new ContainerChakraSteamer(playerInv, te);
    }
}
