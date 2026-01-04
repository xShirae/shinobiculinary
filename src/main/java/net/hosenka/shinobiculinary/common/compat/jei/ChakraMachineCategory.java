package net.hosenka.shinobiculinary.common.compat.jei;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IDrawableStatic;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.hosenka.shinobiculinary.ShinobiCulinary;

public abstract class ChakraMachineCategory implements IRecipeCategory<ChakraMachineRecipeWrapper> {

    protected final IDrawable background;
    protected final IDrawableStatic arrow;
    protected final boolean showWater;
    protected final String title;

    public ChakraMachineCategory(IGuiHelper guiHelper, String containerKey, boolean showWater) {
        this.background = guiHelper.createBlankDrawable(90, 40);
        this.arrow = guiHelper.createDrawable(new ResourceLocation("minecraft", "textures/gui/container/furnace.png"), 176, 14, 24, 17);
        this.showWater = showWater;
        this.title = net.minecraft.client.resources.I18n.format(containerKey);
    }

    @Override public String getTitle() { return title; }
    @Override public String getModName() { return ShinobiCulinary.NAME; }
    @Override public IDrawable getBackground() { return background; }

    @Override
    public void drawExtras(Minecraft mc) {
        int x = (background.getWidth() / 2) - (arrow.getWidth() / 2);
        int y = (background.getHeight() / 2) - (arrow.getHeight() / 2);
        arrow.draw(mc, x, y);
    }

    @Override
    public void setRecipe(IRecipeLayout layout, ChakraMachineRecipeWrapper wrapper, IIngredients ingredients) {
        IGuiItemStackGroup stacks = layout.getItemStacks();
        int cx = background.getWidth() / 2;
        int y = (background.getHeight() / 2) - 8;

        stacks.init(0, true, cx - 32, y);
        stacks.init(1, false, cx + 16, y);
        stacks.set(ingredients);

        layout.getItemStacks().addTooltipCallback((slot, isInput, ingredient, tooltip) -> {
            if (slot == 0) {
                tooltip.add("§bChakra: §f" + wrapper.data.chakraCost);
                if (showWater) tooltip.add("§bWater: §f" + (int)wrapper.data.waterCost + " mB");
                tooltip.add("§bTime: §f" + (int)(wrapper.data.cookTime / 20) + "s");
            }
        });
    }
}
