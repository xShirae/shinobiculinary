package net.hosenka.shinobiculinary.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.hosenka.shinobiculinary.common.container.ContainerChakraBoiler;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraBoiler;

public class GuiChakraBoiler extends GuiChakraMachineBase {

    public GuiChakraBoiler(InventoryPlayer playerInv, TileEntityChakraBoiler te) {
        // The key matches your localization string in en_us.lang:
        // container.chakra_boiler=Chakra Boiler
        super(playerInv, te, "container.chakra_boiler");
        this.inventorySlots = new ContainerChakraBoiler(playerInv, te);
    }
}
