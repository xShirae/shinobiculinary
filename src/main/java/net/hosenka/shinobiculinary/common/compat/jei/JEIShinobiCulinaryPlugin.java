package net.hosenka.shinobiculinary.common.compat.jei;

import mezz.jei.api.*;
import mezz.jei.api.ingredients.IIngredientRegistry;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMachine;
import net.hosenka.shinobiculinary.common.ModBlocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;


import java.util.ArrayList;
import java.util.List;

@JEIPlugin
public class JEIShinobiCulinaryPlugin implements IModPlugin {

    @Override
    public void registerCategories(IRecipeCategoryRegistration registry) {
        IGuiHelper gui = registry.getJeiHelpers().getGuiHelper();
        registry.addRecipeCategories(
                new ChakraBoilerCategory(gui),
                new ChakraSteamerCategory(gui),
                new ChakraRollerCategory(gui),
                new ChakraMillCategory(gui)
        );
    }

    @Override
    public void register(IModRegistry registry) {

        // Force class loading so static recipe blocks run
        try {
            Class.forName("net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraBoiler");
            Class.forName("net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraSteamer");
            Class.forName("net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraRoller");
            Class.forName("net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMill");
        } catch (Throwable ignored) {}

        // Now recipes exist → now register with JEI
        registry.addRecipes(ChakraBoilerRecipeMaker.getRecipes(), ChakraBoilerCategory.UID);
        registry.addRecipeCatalyst(new ItemStack(ModBlocks.chakraBoiler), ChakraBoilerCategory.UID);

        registry.addRecipes(ChakraSteamerRecipeMaker.getRecipes(), ChakraSteamerCategory.UID);
        registry.addRecipeCatalyst(new ItemStack(ModBlocks.chakraSteamer), ChakraSteamerCategory.UID);

        registry.addRecipes(ChakraRollerRecipeMaker.getRecipes(), ChakraRollerCategory.UID);
        registry.addRecipeCatalyst(new ItemStack(ModBlocks.chakraRoller), ChakraRollerCategory.UID);

        registry.addRecipes(ChakraMillRecipeMaker.getRecipes(), ChakraMillCategory.UID);
        registry.addRecipeCatalyst(new ItemStack(ModBlocks.chakraMill), ChakraMillCategory.UID);
    }

}

