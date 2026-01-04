package net.hosenka.shinobiculinary.common;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.hosenka.shinobiculinary.common.ModItems;

public class CreativeTabShinobiCulinary extends CreativeTabs {

    public CreativeTabShinobiCulinary() {
        super("shinobi_culinary_tab"); // Internal name for registry
    }

    @Override
    public ItemStack getTabIconItem() {
        // Icon that represents the tab
        return new ItemStack(ModItems.daifukuMochi);
    }
}
