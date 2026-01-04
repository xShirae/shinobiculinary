package net.hosenka.shinobiculinary.common.tileentity;

import net.hosenka.shinobiculinary.common.ModBlocks;
import net.hosenka.shinobiculinary.common.ModItems;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class TileEntityChakraMill extends TileEntityChakraMachine {

    static {
        registerRecipe("chakra_mill", Items.WHEAT,
                new RecipeData(new ItemStack(ModItems.wheatFlour, 2),
                        2.0, 0.0, 150.0, 2, 1));

        registerRecipe("chakra_mill", ModItems.rice,
                new RecipeData(new ItemStack(ModItems.riceFlour, 1),
                        2.5, 0.0, 180.0, 2, 1));

        // Correct handling for kelp block input
        Item kelpItem = Item.getItemFromBlock(ModBlocks.kelp);
        if (kelpItem != null) {
            registerRecipe("chakra_mill", kelpItem,
                    new RecipeData(new ItemStack(ModItems.groundKelp, 1),
                            1.5, 0, 180.0, 2, 1));
        } else {
            System.err.println("[ShinobiCulinary] Warning: kelp item is null, skipping chakra_boiler recipe for kelp.");
        }
    }

    @Override protected String getMachineName() { return "chakra_mill"; }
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
    protected double getWaterUsagePerCraft() {
        return currentRecipe != null ? currentRecipe.waterCost : 0.0;
    }

    @Override
    protected double getActiveCookTime() {
        return currentRecipe != null ? currentRecipe.cookTime : DEFAULT_COOK_TIME;
    }
}
