package net.hosenka.shinobiculinary.common.compat.jei;

import mezz.jei.api.IGuiHelper;
import net.hosenka.shinobiculinary.ShinobiCulinary;


public class ChakraRollerCategory extends ChakraMachineCategory {
    public static final String UID = ShinobiCulinary.MODID + ":chakra_roller";

    public ChakraRollerCategory(IGuiHelper gui) {
        super(gui, "container.chakra_roller", false);
    }

    @Override public String getUid() { return UID; }
}


