package net.hosenka.shinobiculinary.common;

import net.hosenka.shinobiculinary.common.interfaces.IModel;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.World;
import net.minecraft.entity.player.EntityPlayer;
import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.minecraft.block.BlockFarmland;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;

public class ItemSoybeanSeed extends ItemSeeds {

    public ItemSoybeanSeed(Block crops, Block soil) {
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

            // Check if the space above is empty
            if (world.isAirBlock(plantPos)) {
                if (!world.isRemote) {
                    world.setBlockState(plantPos, ModBlocks.soybeanCrop.getDefaultState());
                    stack.shrink(1);
                }
                return EnumActionResult.SUCCESS;
            } else {
                if (!world.isRemote) {
                    player.sendStatusMessage(
                            new net.minecraft.util.text.TextComponentString("§7There's not enough space to plant soybeans."),
                            true
                    );
                }
            }
        }

        return EnumActionResult.FAIL;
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
