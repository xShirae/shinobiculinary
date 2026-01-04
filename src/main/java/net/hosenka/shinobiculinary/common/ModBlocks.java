package net.hosenka.shinobiculinary.common;

import net.hosenka.shinobiculinary.common.block.*;
import net.hosenka.shinobiculinary.common.interfaces.IModel;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraBoiler;
import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.minecraftforge.fml.common.registry.GameRegistry;


public class ModBlocks {

    public static Block chakraMill;
    public static Block chakraSteamer;
    public static Block riceCrop;
    public static Block soybeanCrop;
    public static Block redbeanCrop;
    public static Block chakraRoller;
    public static Block chakraBoiler;
    public static Block kelp;


    public static void init() {


        // Chakra Mill
        chakraMill = new BlockChakraMill()
                .setUnlocalizedName("chakra_mill")
                .setRegistryName(ShinobiCulinary.MODID, "chakra_mill")
                .setCreativeTab(ShinobiCulinary.TAB);
        ForgeRegistries.BLOCKS.register(chakraMill);

        ItemBlock itemMill = new ItemBlock(chakraMill);
        itemMill.setRegistryName(chakraMill.getRegistryName());
        ForgeRegistries.ITEMS.register(itemMill);

        // Chakra Steamer
        chakraSteamer = new BlockChakraSteamer()
                .setUnlocalizedName("chakra_steamer")
                .setRegistryName(ShinobiCulinary.MODID, "chakra_steamer")
                .setCreativeTab(ShinobiCulinary.TAB);
        ForgeRegistries.BLOCKS.register(chakraSteamer);

        ItemBlock itemSteamer = new ItemBlock(chakraSteamer);
        itemSteamer.setRegistryName(chakraSteamer.getRegistryName());
        ForgeRegistries.ITEMS.register(itemSteamer);

        riceCrop = new BlockRiceCrop()
                .setUnlocalizedName("rice_crop")
                .setRegistryName(ShinobiCulinary.MODID, "rice_crop");
        ForgeRegistries.BLOCKS.register(riceCrop);

        soybeanCrop = new BlockSoybeanCrop()
                .setUnlocalizedName("soybean_crop")
                .setRegistryName(ShinobiCulinary.MODID, "soybean_crop");
        ForgeRegistries.BLOCKS.register(soybeanCrop);

        redbeanCrop = new BlockRedbeanCrop()
                .setUnlocalizedName("redbean_crop")
                .setRegistryName(ShinobiCulinary.MODID, "redbean_crop");
        ForgeRegistries.BLOCKS.register(redbeanCrop);

        kelp = new BlockKelp()
                .setUnlocalizedName("kelp")
                .setRegistryName(ShinobiCulinary.MODID, "kelp")
                .setCreativeTab(ShinobiCulinary.TAB); // this ensures it shows in the inventory
        ForgeRegistries.BLOCKS.register(kelp);

// Item form
        ItemBlock itemKelp = new ItemBlock(kelp);
        itemKelp.setRegistryName(kelp.getRegistryName());
        ForgeRegistries.ITEMS.register(itemKelp);



        chakraRoller = new BlockChakraRoller()
                .setUnlocalizedName("chakra_roller")
                .setRegistryName(ShinobiCulinary.MODID, "chakra_roller")
                .setCreativeTab(ShinobiCulinary.TAB);
        ForgeRegistries.BLOCKS.register(chakraRoller);

        ItemBlock itemRoller = new ItemBlock(chakraRoller);
        itemRoller.setRegistryName(chakraRoller.getRegistryName());
        ForgeRegistries.ITEMS.register(itemRoller);

        chakraBoiler = new BlockChakraBoiler()
                .setUnlocalizedName("chakra_boiler")
                .setRegistryName(ShinobiCulinary.MODID, "chakra_boiler")
                .setCreativeTab(ShinobiCulinary.TAB);
        ForgeRegistries.BLOCKS.register(chakraBoiler);

        ItemBlock itemBoiler = new ItemBlock(chakraBoiler);
        itemBoiler.setRegistryName(chakraBoiler.getRegistryName());
        ForgeRegistries.ITEMS.register(itemBoiler);
        GameRegistry.registerTileEntity(TileEntityChakraBoiler.class, ShinobiCulinary.MODID + ":chakra_boiler");

    }

    @SubscribeEvent
    public static void onModelRegister(ModelRegistryEvent event) {

        ((IModel)kelp).registerModels();
        ((IModel)chakraBoiler).registerModels();
        ((IModel)chakraSteamer).registerModels();
        ((IModel)chakraMill).registerModels();
        ((IModel)chakraRoller).registerModels();
        ((IModel)riceCrop).registerModels();

    }
}
