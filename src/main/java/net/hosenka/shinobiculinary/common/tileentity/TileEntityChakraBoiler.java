package net.hosenka.shinobiculinary.common.tileentity;

import net.hosenka.shinobiculinary.common.ModBlocks;
import net.hosenka.shinobiculinary.common.ModItems;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;

public class TileEntityChakraBoiler extends TileEntityChakraMachine {

    static {
        // Cooked soybean → soy milk (works fine)
        registerRecipe("chakra_boiler", ModItems.cookedSoybean,
                new RecipeData(new ItemStack(ModItems.soyMilk, 1),
                        3.0, 500.0, 300.0, 16, 1));


        registerRecipe("chakra_boiler", Items.EGG,
                new RecipeData(new ItemStack(ModItems.ramenEgg, 1),
                        5.0, 500.0, 300.0, 1, 1));

        registerRecipe("chakra_boiler", Items.POTATO,
                new RecipeData(new ItemStack(Items.BAKED_POTATO, 1),
                        3.0, 500.0, 300.0, 1, 1));

        // Correct handling for kelp block input
        Item kelpItem = Item.getItemFromBlock(ModBlocks.kelp);
        if (kelpItem != null) {
            registerRecipe("chakra_boiler", kelpItem,
                    new RecipeData(new ItemStack(ModItems.boiledKelp, 1),
                            1.5, 250.0, 180.0, 2, 1));
        } else {
            System.err.println("[ShinobiCulinary] Warning: kelp item is null, skipping chakra_boiler recipe for kelp.");
        }
    }

    @Override
    protected String getMachineName() { return "chakra_boiler"; }

    @Override
    public boolean requiresWater() { return true; }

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
    protected SoundEvent getActiveSound() { return SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE; }
}
