package net.hosenka.shinobiculinary.common.compat.jei;

import mezz.jei.api.IGuiHelper;
import net.hosenka.shinobiculinary.ShinobiCulinary;


public class ChakraSteamerCategory extends ChakraMachineCategory {
    public static final String UID = ShinobiCulinary.MODID + ":chakra_steamer";

    public ChakraSteamerCategory(IGuiHelper gui) {
        super(gui, "container.chakra_steamer", true);
    }

    @Override public String getUid() { return UID; }
}


