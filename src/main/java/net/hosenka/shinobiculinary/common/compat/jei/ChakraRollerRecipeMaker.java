package net.hosenka.shinobiculinary.common.compat.jei;

import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMachine;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ChakraRollerRecipeMaker {

    public static List<ChakraMachineRecipeWrapper> getRecipes() {
        Map<String, Map<Item, TileEntityChakraMachine.RecipeData>> all = TileEntityChakraMachine.getAllRecipes();
        Map<Item, TileEntityChakraMachine.RecipeData> rollerRecipes = all.get("chakra_roller");

        List<ChakraMachineRecipeWrapper> list = new ArrayList<>();
        if (rollerRecipes == null) return list;

        for (Map.Entry<Item, TileEntityChakraMachine.RecipeData> e : rollerRecipes.entrySet()) {
            list.add(new ChakraMachineRecipeWrapper(new ItemStack(e.getKey()), e.getValue()));
        }

        return list;
    }
}
