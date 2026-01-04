package net.hosenka.shinobiculinary.common.item;

import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraMachine;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemChakraShard extends Item {

    private static final String TAG_VALUE = "ChakraUpgrade";
    private final double defaultValue;

    public ItemChakraShard(double defaultValue) {
        this.defaultValue = defaultValue;
        this.setMaxStackSize(16);
    }

    // --- NBT helper ---
    public double getValue(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.setDouble(TAG_VALUE, defaultValue);
            stack.setTagCompound(tag);
            return defaultValue;
        }
        return stack.getTagCompound().getDouble(TAG_VALUE);
    }

    public ItemStack withValue(double value) {
        ItemStack s = new ItemStack(this);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setDouble(TAG_VALUE, value);
        s.setTagCompound(tag);
        return s;
    }

    // --- Tooltip ---
    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
        tooltip.add("§bIncreases machine chakra capacity.");
        tooltip.add("§7+ " + (int)getValue(stack) + " max chakra");
    }

    // --- Right click on machine ---
    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {

        if (world.isRemote) return EnumActionResult.SUCCESS;

        if (!(world.getTileEntity(pos) instanceof TileEntityChakraMachine))
            return EnumActionResult.PASS;

        TileEntityChakraMachine machine = (TileEntityChakraMachine) world.getTileEntity(pos);

        double add = getValue(player.getHeldItem(hand));
        machine.increaseMaxChakra(add); // <- this we added earlier

        player.sendMessage(new TextComponentString("§bMax Chakra increased by " + (int)add + ". New cap: " + (int)machine.getChakraCapacity()));

        if (!player.capabilities.isCreativeMode)
            player.getHeldItem(hand).shrink(1);

        return EnumActionResult.SUCCESS;
    }
}
