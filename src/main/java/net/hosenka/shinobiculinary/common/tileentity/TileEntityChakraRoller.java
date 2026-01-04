package net.hosenka.shinobiculinary.common.tileentity;

import net.hosenka.shinobiculinary.common.ModItems;
import net.minecraft.item.ItemStack;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;

public class TileEntityChakraRoller extends TileEntityChakraMachine {

    static {
        registerRecipe("chakra_roller", ModItems.wheatFlour,
                new RecipeData(new ItemStack(ModItems.noodles, 1),
                        2.5, 0.0, 140.0, 6, 1));

        registerRecipe("chakra_roller", ModItems.cookedSoybean,
                new RecipeData(new ItemStack(ModItems.tofu, 1),
                        3.5, 0.0, 200.0, 8, 1));

        registerRecipe("chakra_roller", ModItems.moromi,
                new RecipeData(new ItemStack(ModItems.soySauce, 1),
                        4.0, 0.0, 240.0, 2, 1));

        registerRecipe("chakra_roller", ModItems.cookedRice,
                new RecipeData(new ItemStack(ModItems.mochi, 1),
                        3.0, 0.0, 180.0, 3, 1));
    }

    @Override protected String getMachineName() { return "chakra_roller"; }
    @Override public boolean requiresWater() { return false; }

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
    protected double getActiveCookTime() {
        return currentRecipe != null ? currentRecipe.cookTime : DEFAULT_COOK_TIME;
    }

    @Override
    protected SoundEvent getActiveSound() { return SoundEvents.BLOCK_PISTON_CONTRACT; }
}
