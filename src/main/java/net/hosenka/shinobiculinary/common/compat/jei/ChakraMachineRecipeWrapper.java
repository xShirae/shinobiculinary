package net.hosenka.shinobiculinary.common.compat.jei;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeWrapper;
import mezz.jei.api.ingredients.VanillaTypes;
import net.minecraft.item.ItemStack;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMachine;

import java.util.Collections;

public class ChakraMachineRecipeWrapper implements IRecipeWrapper {

    private final ItemStack input;
    private final ItemStack output;
    public final TileEntityChakraMachine.RecipeData data;

    public ChakraMachineRecipeWrapper(ItemStack input, TileEntityChakraMachine.RecipeData data) {
        this.data = data; // store recipe stats

        // Apply correct counts
        this.input = input.copy();
        this.input.setCount(data.inputCount);

        this.output = data.result.copy();
        this.output.setCount(data.outputCount);
    }

    public ItemStack getInput() {
        return input;
    }

    public ItemStack getOutput() {
        return output;
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        ingredients.setInputs(VanillaTypes.ITEM, Collections.singletonList(input));
        ingredients.setOutput(VanillaTypes.ITEM, output);
    }
}
