package net.hosenka.shinobiculinary.common;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Makes grass drop modded seeds (rice, soybean, redbean) occasionally.
 * Works in all biomes.
 */
public class GrassSeedDropHandler {

    // --- Tweakable drop chances (1 in X)
    private static final int RICE_CHANCE = 10;     // 1 in 10
    private static final int SOYBEAN_CHANCE = 16;  // 1 in 14
    private static final int REDBEAN_CHANCE = 14;  // 1 in 16

    @SubscribeEvent
    public void onGrassBroken(BlockEvent.HarvestDropsEvent event) {
        if (event.getState().getBlock() != Blocks.TALLGRASS)
            return;

        World world = event.getWorld();
        Random rand = world.rand;

        // Rice
        if (ModItems.riceSeed != null && rand.nextInt(RICE_CHANCE) == 0) {
            event.getDrops().add(new ItemStack(ModItems.riceSeed));
        }

        // Soybean
        if (ModItems.soybeanSeed != null && rand.nextInt(SOYBEAN_CHANCE) == 0) {
            event.getDrops().add(new ItemStack(ModItems.soybeanSeed));
        }

        // Redbean
        if (ModItems.redbeanSeed != null && rand.nextInt(REDBEAN_CHANCE) == 0) {
            event.getDrops().add(new ItemStack(ModItems.redbeanSeed));
        }
    }
}
