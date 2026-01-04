package net.hosenka.shinobiculinary;

import net.hosenka.shinobiculinary.common.CreativeTabShinobiCulinary;
import net.hosenka.shinobiculinary.common.GrassSeedDropHandler;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMill;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraRoller;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraSteamer;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraBoiler;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import net.hosenka.shinobiculinary.network.interfaces.IServer;
import net.hosenka.shinobiculinary.network.interfaces.ISide;
import net.hosenka.shinobiculinary.proxy.CommonProxy;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(
        modid = ShinobiCulinary.MODID,
        name = ShinobiCulinary.NAME,
        version = ShinobiCulinary.VERSION,
        dependencies = ShinobiCulinary.DEPENDENCIES
)
public class ShinobiCulinary {
    public static final String MODID = "shinobiculinary";
    public static final String NAME = "Shinobi Culinary";
    public static final String VERSION = "1.2.0";
    public static final String DEPENDENCIES = "";
    public static final String CLIENT = "net.hosenka." + MODID + ".proxy.ClientProxy";
    public static final String COMMON = "net.hosenka." + MODID + ".proxy.CommonProxy";

    public static final SimpleNetworkWrapper PACKET_HANDLER = NetworkRegistry.INSTANCE.newSimpleChannel(MODID + ":a");

    @Mod.Instance
    public static ShinobiCulinary INSTANCE;

    @SidedProxy(clientSide = CLIENT, serverSide = COMMON)
    public static CommonProxy PROXY;

    public static ISide SIDE;
    public static IServer SERVER;

    private static boolean IS_DEDICATED_SERVER = false;
    public static boolean isDedicatedServer() {
        return IS_DEDICATED_SERVER;
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (event.getSide() == Side.SERVER) {
            IS_DEDICATED_SERVER = true;
        }

        Class<?> ignore = net.hosenka.shinobiculinary.common.ModPotions.class;

        // --- Tile Entity registration ---
        GameRegistry.registerTileEntity(TileEntityChakraSteamer.class, MODID + ":chakra_steamer");
        GameRegistry.registerTileEntity(TileEntityChakraBoiler.class, MODID + ":chakra_boiler");
        GameRegistry.registerTileEntity(TileEntityChakraRoller.class, MODID + ":chakra_roller");
        GameRegistry.registerTileEntity(TileEntityChakraMill.class, MODID + ":chakra_mill");

        //adding seeds to grass loot table
        MinecraftForge.EVENT_BUS.register(new GrassSeedDropHandler());

        PROXY.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(ShinobiCulinary.INSTANCE, ShinobiCulinary.PROXY);
        PROXY.init(event);
        net.hosenka.shinobiculinary.common.compat.WailaChakraMachinePlugin.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        PROXY.postInit(event);
    }

    /* Dedicated Server Methods */
    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        PROXY.serverStarting(event);
        if (SERVER == null) { return; }
        SERVER.serverStarting(event);
    }

    @Mod.EventHandler
    public void serverStarted(FMLServerStartedEvent event) {
        if (SERVER == null) { return; }
        SERVER.serverStarted(event);
    }

    @Mod.EventHandler
    public void serverStopping(FMLServerStoppingEvent event) {
        if (SERVER == null) { return; }
        SERVER.serverStopping(event);
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        if (SERVER == null) { return; }
        SERVER.serverStopped(event);
    }

    public static final CreativeTabs TAB = new CreativeTabShinobiCulinary();
}
