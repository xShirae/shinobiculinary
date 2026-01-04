package net.hosenka.shinobiculinary.common.tileentity;

import net.hosenka.shinobiculinary.common.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;

public class TileEntityChakraSteamer extends TileEntityChakraMachine {

    static {
        registerRecipe("chakra_steamer", ModItems.rice,
                new RecipeData(new ItemStack(ModItems.cookedRice, 1),
                        1.5, 300.0, 120.0, 2, 1));

        registerRecipe("chakra_steamer", ModItems.soybean,
                new RecipeData(new ItemStack(ModItems.cookedSoybean, 1),
                        2.0, 400.0, 160.0, 2, 1));
    }

    @Override protected String getMachineName() { return "chakra_steamer"; }
    @Override public boolean requiresWater() { return true; }

    @Override
    protected ItemStack getResultForInput(ItemStack input) {
        currentRecipe = getRecipeFor(input);
        return currentRecipe != null ? currentRecipe.result.copy() : ItemStack.EMPTY;
    }

    @Override
    protected double getChakraCostPerTick() {
        return currentRecipe != null ? currentRecipe.chakraCost : DEFAULT_CHAKRA_COST;
    }

    @Override
    protected double getWaterUsagePerCraft() {
        return currentRecipe != null ? currentRecipe.waterCost : 300.0;
    }

    @Override
    protected double getActiveCookTime() {
        return currentRecipe != null ? currentRecipe.cookTime : DEFAULT_COOK_TIME;
    }

    @Override
    protected SoundEvent getActiveSound() { return SoundEvents.BLOCK_LAVA_EXTINGUISH; }
}
