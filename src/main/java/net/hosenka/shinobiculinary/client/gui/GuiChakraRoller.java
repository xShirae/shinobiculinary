package net.hosenka.shinobiculinary.client.gui;

import net.minecraft.entity.player.InventoryPlayer;
import net.hosenka.shinobiculinary.common.container.ContainerChakraRoller;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraRoller;

public class GuiChakraRoller extends GuiChakraMachineBase {

    public GuiChakraRoller(InventoryPlayer playerInv, TileEntityChakraRoller te) {
        // The localization key should exist: container.chakra_roller=Chakra Roller
        super(playerInv, te, "container.chakra_roller");
        this.inventorySlots = new ContainerChakraRoller(playerInv, te);
    }
}
