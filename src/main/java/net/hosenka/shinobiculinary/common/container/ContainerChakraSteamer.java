package net.hosenka.shinobiculinary.common.container;

import net.hosenka.shinobiculinary.client.gui.ChakraMillLayout;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraSteamer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerChakraSteamer extends Container {
    private final TileEntityChakraSteamer tileEntity;

    public ContainerChakraSteamer(InventoryPlayer playerInventory, TileEntityChakraSteamer te) {
        this.tileEntity = te;

        // --- Machine slots ---
        this.addSlotToContainer(new Slot(te, 0, ChakraMillLayout.INPUT_X, ChakraMillLayout.INPUT_Y));   // input
        this.addSlotToContainer(new Slot(te, 1, ChakraMillLayout.OUTPUT_X, ChakraMillLayout.OUTPUT_Y)); // output

        // --- Player inventory ---
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlotToContainer(new Slot(
                        playerInventory,
                        col + row * 9 + 9,
                        ChakraMillLayout.INV_X + col * 18,
                        ChakraMillLayout.INV_Y + row * 18
                ));
            }
        }

        // --- Hotbar ---
        for (int col = 0; col < 9; ++col) {
            this.addSlotToContainer(new Slot(
                    playerInventory,
                    col,
                    ChakraMillLayout.INV_X + col * 18,
                    ChakraMillLayout.HOTBAR_Y
            ));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return tileEntity.isUsableByPlayer(playerIn);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = inventorySlots.get(index);

        if (slot != null && slot.getHasStack()) {
            ItemStack itemstack1 = slot.getStack();
            itemstack = itemstack1.copy();
            int machineSlots = 2;

            if (index < machineSlots) {
                if (!this.mergeItemStack(itemstack1, machineSlots, inventorySlots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.mergeItemStack(itemstack1, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (itemstack1.isEmpty()) {
                slot.putStack(ItemStack.EMPTY);
            } else {
                slot.onSlotChanged();
            }
        }
        return itemstack;
    }
}
