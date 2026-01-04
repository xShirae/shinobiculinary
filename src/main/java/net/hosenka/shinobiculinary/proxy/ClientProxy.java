package net.hosenka.shinobiculinary.proxy;

import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.hosenka.shinobiculinary.client.TooltipHandler;
import net.hosenka.shinobiculinary.client.gui.*;
import net.hosenka.shinobiculinary.common.ModBlocks;
import net.hosenka.shinobiculinary.common.tileentity.*;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);

        // Chakra Steamer
        ModelLoader.setCustomModelResourceLocation(
                Item.getItemFromBlock(ModBlocks.chakraSteamer),
                0,
                new ModelResourceLocation(ShinobiCulinary.MODID + ":chakra_steamer", "inventory")
        );

        // Chakra Boiler
        ModelLoader.setCustomModelResourceLocation(
                Item.getItemFromBlock(ModBlocks.chakraBoiler),
                0,
                new ModelResourceLocation(ShinobiCulinary.MODID + ":chakra_boiler", "inventory")
        );

        // Chakra Roller
        ModelLoader.setCustomModelResourceLocation(
                Item.getItemFromBlock(ModBlocks.chakraRoller),
                0,
                new ModelResourceLocation(ShinobiCulinary.MODID + ":chakra_roller", "inventory")
        );

        // Chakra Mill
        ModelLoader.setCustomModelResourceLocation(
                Item.getItemFromBlock(ModBlocks.chakraMill),
                0,
                new ModelResourceLocation(ShinobiCulinary.MODID + ":chakra_mill", "inventory")
        );

        ModelLoader.setCustomModelResourceLocation(
                Item.getItemFromBlock(ModBlocks.kelp),
                0,
                new ModelResourceLocation(ShinobiCulinary.MODID + ":kelp", "inventory")
        );


    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        MinecraftForge.EVENT_BUS.register(new TooltipHandler());
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
    }

    @Override
    public void registerItemRenderer(Item item, int meta, String id) {
        ModelLoader.setCustomModelResourceLocation(item, meta, new ModelResourceLocation(item.getRegistryName(), id));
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
}
