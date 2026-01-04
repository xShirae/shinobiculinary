package net.hosenka.shinobiculinary.common.compat.jei;

import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMachine;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ChakraSteamerRecipeMaker {

    public static List<ChakraMachineRecipeWrapper> getRecipes() {
        Map<String, Map<Item, TileEntityChakraMachine.RecipeData>> all = TileEntityChakraMachine.getAllRecipes();
        Map<Item, TileEntityChakraMachine.RecipeData> steamerRecipes = all.get("chakra_steamer");

        List<ChakraMachineRecipeWrapper> list = new ArrayList<>();
        if (steamerRecipes == null) return list;

        for (Map.Entry<Item, TileEntityChakraMachine.RecipeData> e : steamerRecipes.entrySet()) {
            list.add(new ChakraMachineRecipeWrapper(new ItemStack(e.getKey()), e.getValue()));
        }

        return list;
    }
}
