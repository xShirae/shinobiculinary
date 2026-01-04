package net.hosenka.shinobiculinary.common.compat.jei;

import mezz.jei.api.IGuiHelper;
import net.hosenka.shinobiculinary.ShinobiCulinary;

public class ChakraBoilerCategory extends ChakraMachineCategory {
    public static final String UID = ShinobiCulinary.MODID + ":chakra_boiler";

    public ChakraBoilerCategory(IGuiHelper gui) {
        super(gui, "container.chakra_boiler", true);
    }

    @Override public String getUid() { return UID; }
}


