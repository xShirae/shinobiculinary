package net.hosenka.shinobiculinary.common.pill;

import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.hosenka.shinobiculinary.common.ModPotions;
import net.hosenka.shinobiculinary.common.ModItems;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.narutomod.Chakra;
import net.narutomod.PlayerTracker;

import javax.annotation.Nullable;
import java.util.List;

public class ItemChakraPill extends ItemFood {

    // Different cooldown per pill
    public final int cooldownTicks;

    private final double flatChakra;
    private final int regenDuration, regenAmplifier;
    private final int drainDelay, drainDuration, drainAmplifier;

    private static final String TAG_ROOT = "SC_PillDelay";
    private static final String TAG_WHEN = "when";
    private static final String TAG_DUR  = "dur";
    private static final String TAG_AMP  = "amp";

    public ItemChakraPill(double flatChakra,
                          int regenDuration, int regenAmplifier,
                          int drainDelay, int drainDuration, int drainAmplifier,
                          int cooldownTicks) {

        super(0, 0f, false);
        this.setAlwaysEdible();
        this.setCreativeTab(ShinobiCulinary.TAB);

        this.flatChakra = flatChakra;
        this.regenDuration = regenDuration;
        this.regenAmplifier = regenAmplifier;
        this.drainDelay = drainDelay;
        this.drainDuration = drainDuration;
        this.drainAmplifier = drainAmplifier;
        this.cooldownTicks = cooldownTicks;

        MinecraftForge.EVENT_BUS.register(DelayedDrainApplier.INSTANCE);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.EAT; }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);

        if (player.getCooldownTracker().hasCooldown(this)) {
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }

        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return;

        // --- Instant Chakra Boost ---
        if (PlayerTracker.isNinja(player)) {
            Chakra.PathwayPlayer cp = Chakra.pathway(player);
            if (cp != null) cp.consume(-flatChakra);
        }

        // --- Regen Effect ---
        if (ModPotions.CHAKRA_REGEN != null && regenDuration > 0) {
            player.addPotionEffect(new PotionEffect(ModPotions.CHAKRA_REGEN, regenDuration, regenAmplifier, false, true));
        }

        // --- Schedule Delayed Drain ---
        if (ModPotions.CHAKRA_DRAIN != null && drainDelay > 0 && drainDuration > 0) {
            NBTTagCompound root = player.getEntityData();
            NBTTagCompound tag = new NBTTagCompound();

            tag.setLong(TAG_WHEN, world.getTotalWorldTime() + drainDelay);
            tag.setInteger(TAG_DUR, drainDuration);
            tag.setInteger(TAG_AMP, drainAmplifier);

            root.setTag(TAG_ROOT, tag);
        }

        // --- Shared Cooldown Among All Pills ---
        if (ModItems.ALL_CHAKRA_PILLS != null) {
            for (ItemChakraPill pill : ModItems.ALL_CHAKRA_PILLS) {
                if (pill != null) {
                    player.getCooldownTracker().setCooldown(pill, this.cooldownTicks);
                }
            }
        }
    }

    // --- Applies delayed drain ---
    private static class DelayedDrainApplier {
        private static final DelayedDrainApplier INSTANCE = new DelayedDrainApplier();

        @SubscribeEvent
        public void onPlayerTick(TickEvent.PlayerTickEvent e) {
            if (e.phase != TickEvent.Phase.END || e.player.world.isRemote) return;

            NBTTagCompound root = e.player.getEntityData();
            if (!root.hasKey(TAG_ROOT)) return;

            NBTTagCompound tag = root.getCompoundTag(TAG_ROOT);
            if (e.player.world.getTotalWorldTime() < tag.getLong(TAG_WHEN)) return;

            root.removeTag(TAG_ROOT);

            if (ModPotions.CHAKRA_DRAIN != null) {
                e.player.addPotionEffect(new PotionEffect(ModPotions.CHAKRA_DRAIN,
                        tag.getInteger(TAG_DUR),
                        tag.getInteger(TAG_AMP),
                        false, true));
            }
        }
    }
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {

        // --- Description flavor text from lang file ---
        String key = "item." + stack.getItem().getRegistryName().getResourcePath() + ".desc";
        if (net.minecraft.client.resources.I18n.hasKey(key)) {
            String[] lines = net.minecraft.client.resources.I18n.format(key).split("\n");
            for (String line : lines) {
                tooltip.add(line); // color codes handled directly
            }
            tooltip.add(""); // spacing before effects
        }

        // --- Show effect breakdown (like ChakraFood) ---
        if (regenDuration > 0) {
            tooltip.add("§7Grants:");
            tooltip.add(String.format("§8 - Chakra Regeneration §7%s§8 (%ds)",
                    roman(regenAmplifier + 1), regenDuration / 20));
        }

        if (drainDuration > 0) {
            tooltip.add(String.format("§8 - §cSevere Chakra Drain §7%s§8 (%ds)",
                    roman(drainAmplifier + 1), drainDuration / 20));
        }
    }

    private static String roman(int n) {
        String[] r = {"","I","II","III","IV","V","VI","VII","VIII","IX","X"};
        return n >= 0 && n < r.length ? r[n] : String.valueOf(n);
    }


}
