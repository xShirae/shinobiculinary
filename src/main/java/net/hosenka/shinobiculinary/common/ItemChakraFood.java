package net.hosenka.shinobiculinary.common;

import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.hosenka.shinobiculinary.common.interfaces.IModel;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.List;

/**
 * Food with configurable eat duration + effect entries resolved *at eat time*.
 */
public class ItemChakraFood extends ItemFood implements IModel {

    /** Stored BEFORE potions exist — resolved later in onFoodEaten */
    public static class EffectEntry {
        public final String id;      // "chakra_regen" OR "minecraft:absorption"
        public final int duration;   // ticks
        public final int amplifier;  // 0 = I, 1 = II ...

        public EffectEntry(String id, int duration, int amplifier) {
            this.id = id;
            this.duration = duration;
            this.amplifier = amplifier;
        }
    }

    private final int eatDurationTicks;
    private final List<EffectEntry> effects;
    private boolean alwaysEdible = false;

    public ItemChakraFood(int hunger, float saturation, boolean isWolfFood,
                          int eatDurationTicks, List<EffectEntry> effects) {
        super(hunger, saturation, isWolfFood);
        this.eatDurationTicks = Math.max(1, eatDurationTicks);
        this.effects = effects != null ? effects : Collections.emptyList();
    }

    public ItemChakraFood setAlwaysEdible() {
        this.alwaysEdible = true;
        return this;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return this.eatDurationTicks;
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onFoodEaten(stack, world, player);
        if (world.isRemote) return;

        for (EffectEntry e : effects) {
            if (e == null) continue;

            // If id does not contain namespace — assume our mod's potion
            String fullId = e.id.contains(":") ? e.id : ShinobiCulinary.MODID + ":" + e.id;
            Potion pot = Potion.getPotionFromResourceLocation(fullId);

            if (pot == null) {
                System.out.println("[ChakraFood] WARNING: Potion not found: " + fullId);
                continue;
            }

            player.addPotionEffect(new PotionEffect(pot, e.duration, e.amplifier));
        }
    }

    // ---------------- Tooltip ----------------
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {

        // --- SHOW DESCRIPTION FIRST (from lang file) ---
        String key = "item." + stack.getItem().getRegistryName().getResourcePath() + ".desc";
        if (net.minecraft.client.resources.I18n.hasKey(key)) {
            String[] lines = net.minecraft.client.resources.I18n.format(key).split("\\\\n");
            for (String line : lines) {
                tooltip.add(line); // The lang file already contains color codes
            }
            tooltip.add(""); // spacing
        }

        // --- SHOW EFFECTS BELOW ---
        if (effects.isEmpty()) return;

        tooltip.add("§7Grants:");
        for (EffectEntry e : effects) {
            if (e == null) continue;

            // Resolve namespace
            String fullId = e.id.contains(":") ? e.id : ShinobiCulinary.MODID + ":" + e.id;
            Potion pot = Potion.getPotionFromResourceLocation(fullId);
            if (pot == null) continue;

            // Duration + level
            int secs = e.duration / 20;
            int amp = e.amplifier + 1;

            //  **Localized** effect name (fixes effect.damageBoost → Strength)
            String localized = net.minecraft.client.resources.I18n.format(pot.getName());

            tooltip.add(String.format("§8 - %s §7%s§8 (%ds)", localized, roman(amp), secs));
        }
    }



    private static String roman(int n) {
        String[] r = {"","I","II","III","IV","V","VI","VII","VIII","IX","X"};
        return n >= 0 && n < r.length ? r[n] : String.valueOf(n);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (player.canEat(false) || this.alwaysEdible) {
            player.setActiveHand(hand);
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        return new ActionResult<>(EnumActionResult.FAIL, stack);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.EAT;
    }

    @Override
    public void registerModels() {
        ShinobiCulinary.PROXY.registerItemRenderer(this, 0, "inventory");
    }
}
