package net.hosenka.shinobiculinary.client;

import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import java.util.List;

public class TooltipHandler {

    @SideOnly(Side.CLIENT)
    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        // Skip items that already generate their own tooltips
        if (stack.getItem() instanceof net.hosenka.shinobiculinary.common.ItemChakraFood) return;
        if (stack.getItem() instanceof net.hosenka.shinobiculinary.common.item.ItemNinjaXpPotion) return;
        if (stack.getItem() instanceof net.hosenka.shinobiculinary.common.pill.ItemChakraPill) return; // <-- This fixes the double tooltip

        List<String> tooltip = event.getToolTip();
        String key = "item." + stack.getItem().getRegistryName().getResourcePath() + ".desc";

        if (net.minecraft.client.resources.I18n.hasKey(key)) {
            String[] lines = net.minecraft.client.resources.I18n.format(key).split("\n");
            for (String line : lines) {
                tooltip.add("§7" + line);
            }
        }
    }
}
