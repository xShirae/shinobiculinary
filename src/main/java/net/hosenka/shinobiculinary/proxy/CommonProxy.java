package net.hosenka.shinobiculinary.proxy;

import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.hosenka.shinobiculinary.common.ModBlocks;
import net.hosenka.shinobiculinary.common.ModItems;
import net.hosenka.shinobiculinary.common.ModPotions;
import net.hosenka.shinobiculinary.common.container.*;
import net.hosenka.shinobiculinary.common.tileentity.*;
import net.hosenka.shinobiculinary.client.gui.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class CommonProxy implements IGuiHandler {

    public void preInit(FMLPreInitializationEvent event) {
        ModBlocks.init();

    }

    public void init(FMLInitializationEvent event) {

    }

    public void postInit(FMLPostInitializationEvent event) {}

    public void serverStarting(FMLServerStartingEvent event) {}

    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));

        switch (ID) {
            case 0:
                if (te instanceof TileEntityChakraBoiler)
                    return new ContainerChakraBoiler(player.inventory, (TileEntityChakraBoiler) te);
                break;
            case 1:
                if (te instanceof TileEntityChakraSteamer)
                    return new ContainerChakraSteamer(player.inventory, (TileEntityChakraSteamer) te);
                break;
            case 2:
                if (te instanceof TileEntityChakraRoller)
                    return new ContainerChakraRoller(player.inventory, (TileEntityChakraRoller) te);
                break;
            case 3:
                if (te instanceof TileEntityChakraMill)
                    return new ContainerChakraMill(player.inventory, (TileEntityChakraMill) te);
                break;
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));

        switch (ID) {
            case 0:
                if (te instanceof TileEntityChakraBoiler)
                    return new GuiChakraBoiler(player.inventory, (TileEntityChakraBoiler) te);
                break;
            case 1:
                if (te instanceof TileEntityChakraSteamer)
                    return new GuiChakraSteamer(player.inventory, (TileEntityChakraSteamer) te);
                break;
            case 2:
                if (te instanceof TileEntityChakraRoller)
                    return new GuiChakraRoller(player.inventory, (TileEntityChakraRoller) te);
                break;
            case 3:
                if (te instanceof TileEntityChakraMill)
                    return new GuiChakraMill(player.inventory, (TileEntityChakraMill) te);
                break;
        }
        return null;
    }

    // Keep this INSIDE the class, but OUTSIDE other methods
    public void registerItemRenderer(Item item, int meta, String id) {}
}
