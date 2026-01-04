package net.hosenka.shinobiculinary.common.compat.jei;

import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMachine;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ChakraBoilerRecipeMaker {

    public static List<ChakraMachineRecipeWrapper> getRecipes() {

        Map<String, Map<Item, TileEntityChakraMachine.RecipeData>> all = TileEntityChakraMachine.getAllRecipes();
        Map<Item, TileEntityChakraMachine.RecipeData> boilerRecipes = all.get("chakra_boiler");

        List<ChakraMachineRecipeWrapper> list = new ArrayList<>();
        if (boilerRecipes == null) return list;

        for (Map.Entry<Item, TileEntityChakraMachine.RecipeData> e : boilerRecipes.entrySet()) {
            ItemStack input = new ItemStack(e.getKey());
            TileEntityChakraMachine.RecipeData data = e.getValue();

            list.add(new ChakraMachineRecipeWrapper(input, data));
        }

        return list;
    }
}
