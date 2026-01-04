package net.hosenka.shinobiculinary.common;

import net.hosenka.shinobiculinary.common.interfaces.IModel;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.block.BlockFarmland;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemRiceSeed extends ItemSeeds {
    public ItemRiceSeed(Block crops, Block soil) {
        super(crops, soil);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                                      EnumFacing facing, float hitX, float hitY, float hitZ) {

        ItemStack stack = player.getHeldItem(hand);
        IBlockState state = world.getBlockState(pos);

        // Must right-click on farmland, facing up
        if (state.getBlock() == Blocks.FARMLAND && facing == EnumFacing.UP) {
            BlockPos plantPos = pos.up();

            // Only allow planting if the farmland is adjacent to water
            if (isAdjacentToWater(world, pos)) {
                if (world.isAirBlock(plantPos)) {
                    if (!world.isRemote) {
                        world.setBlockState(plantPos, ModBlocks.riceCrop.getDefaultState());
                        stack.shrink(1);
                    }
                    return EnumActionResult.SUCCESS;
                }
            } else {
                if (!world.isRemote) {
                    player.sendStatusMessage(
                            new TextComponentString("§7Rice must be planted next to water."),
                            true
                    );
                }
                return EnumActionResult.FAIL;
            }
        }

        return EnumActionResult.FAIL;
    }

    private boolean isAdjacentToWater(World world, BlockPos pos) {
        // Check all four horizontal directions for water
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            BlockPos checkPos = pos.offset(facing);
            Block block = world.getBlockState(checkPos).getBlock();
            if (block == Blocks.WATER || block == Blocks.FLOWING_WATER) {
                return true;
            }
        }
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        String key = this.getUnlocalizedName() + ".tooltip";
        if (I18n.canTranslate(key)) {
            tooltip.add("§7" + I18n.translateToLocal(key));
        }
    }

}
