package net.hosenka.shinobiculinary.common.item;

import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.narutomod.PlayerTracker;

import javax.annotation.Nullable;
import java.util.List;

public class ItemNinjaXpPotion extends ItemFood {

    private static final String TAG_XP = "XP";
    private static final double DEFAULT_XP = 100.0;

    public ItemNinjaXpPotion() {
        super(0, 0f, false);
        this.setAlwaysEdible();
        this.setCreativeTab(ShinobiCulinary.TAB);
    }

    private double getXp(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setDouble(TAG_XP, DEFAULT_XP);
            stack.setTagCompound(tag);
            return DEFAULT_XP;
        }

        if (!stack.getTagCompound().hasKey(TAG_XP)) {
            stack.getTagCompound().setDouble(TAG_XP, DEFAULT_XP);
            return DEFAULT_XP;
        }

        return stack.getTagCompound().getDouble(TAG_XP);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add(net.minecraft.client.resources.I18n.format("item.ninja_xp_potion.tooltip"));

        double xp = getXp(stack);
        tooltip.add("§b+" + (xp == Math.floor(xp) ? (int)xp : xp) + " Ninja XP");
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return true; // always glow
    }


    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.DRINK;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);

        if (!PlayerTracker.isNinja(player) || PlayerTracker.getBattleXp(player) < 1.0D) {
            if (!world.isRemote) {
                player.sendMessage(new TextComponentString("§cYou must already have Ninja XP to use this."));
            }
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }

        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return;

        double xp = getXp(stack);
        PlayerTracker.addBattleXp(player, xp);
    }

    public ItemStack withXp(double xp) {
        ItemStack s = new ItemStack(this);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setDouble(TAG_XP, xp);
        s.setTagCompound(tag);
        return s;
    }
}
