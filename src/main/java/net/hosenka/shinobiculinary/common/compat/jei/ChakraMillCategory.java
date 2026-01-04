package net.hosenka.shinobiculinary.common.compat.jei;

import mezz.jei.api.IGuiHelper;
import net.hosenka.shinobiculinary.ShinobiCulinary;


public class ChakraMillCategory extends ChakraMachineCategory {
    public static final String UID = ShinobiCulinary.MODID + ":chakra_mill";

    public ChakraMillCategory(IGuiHelper gui) {
        super(gui, "container.chakra_mill", false);
    }

    @Override public String getUid() { return UID; }
}


