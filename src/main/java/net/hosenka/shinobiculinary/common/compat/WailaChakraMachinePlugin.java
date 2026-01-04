package net.hosenka.shinobiculinary.common.compat;

import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMachine;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraft.util.text.TextFormatting;

/**
 * Optional Hwyla/Waila compatibility that registers dynamically if Hwyla is present.
 */
public class WailaChakraMachinePlugin {

    public static void init(FMLInitializationEvent event) {
        if (!Loader.isModLoaded("waila")) return;

        try {
            Class<?> registrarClass = Class.forName("mcp.mobius.waila.api.impl.ModuleRegistrar");
            Object registrarInstance = registrarClass.getMethod("instance").invoke(null);

            Class<?> dataProviderInterface = Class.forName("mcp.mobius.waila.api.IWailaDataProvider");
            Object providerInstance = java.lang.reflect.Proxy.newProxyInstance(
                    WailaChakraMachinePlugin.class.getClassLoader(),
                    new Class[]{dataProviderInterface},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("getWailaBody".equals(name)) {
                            Object accessor = args[2];
                            Class<?> accessorClass = accessor.getClass();

                            Object tileEntity = accessorClass.getMethod("getTileEntity").invoke(accessor);
                            if (tileEntity instanceof TileEntityChakraMachine) {
                                TileEntityChakraMachine machine = (TileEntityChakraMachine) tileEntity;

                                @SuppressWarnings("unchecked")
                                java.util.List<String> tooltip = (java.util.List<String>) args[1];

                                tooltip.add(TextFormatting.AQUA + String.format(
                                        "Chakra: %.0f / %.0f",
                                        machine.getChakraStored(),
                                        machine.getChakraCapacity()
                                ));

                                if (machine.requiresWater()) {
                                    tooltip.add(TextFormatting.BLUE + String.format(
                                            "Water: %.0f / %.0f mB",
                                            machine.getWaterStored(), machine.getWaterCapacity()));
                                }
                            }
                        }
                        return args[1];
                    }
            );

            registrarClass
                    .getMethod("registerBodyProvider", dataProviderInterface, Class.class)
                    .invoke(registrarInstance, providerInstance, TileEntityChakraMachine.class);

            System.out.println("[ShinobiCulinary] Hwyla integration registered successfully!");
        } catch (Throwable e) {
            System.err.println("[ShinobiCulinary] Failed to register Hwyla integration:");
            e.printStackTrace();
        }
    }
}
