package net.hosenka.shinobiculinary.common.block;

import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.hosenka.shinobiculinary.common.tileentity.TileEntityChakraBoiler;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

import javax.annotation.Nullable;
import java.util.List;

public class BlockChakraBoiler extends Block {

    public static final PropertyDirection FACING = PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);

    public BlockChakraBoiler() {
        super(Material.IRON);
        setHardness(3.0F);
        setSoundType(SoundType.METAL);
        setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileEntityChakraBoiler();
    }

    // --- Placement and rotation like a furnace ---
    @Override
    public IBlockState getStateForPlacement(World worldIn, BlockPos pos, EnumFacing facing,
                                            float hitX, float hitY, float hitZ,
                                            int meta, EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override
    public void onBlockPlacedBy(World worldIn, BlockPos pos, IBlockState state,
                                EntityLivingBase placer, ItemStack stack) {
        worldIn.setBlockState(pos, state.withProperty(FACING, placer.getHorizontalFacing().getOpposite()), 2);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex();
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING);
    }

    // --- Visual properties ---
    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }
    @Override public boolean doesSideBlockRendering(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing face) { return false; }
    @Override @SideOnly(Side.CLIENT) public BlockRenderLayer getBlockLayer() { return BlockRenderLayer.CUTOUT; }

    // --- Player interactions ---
    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state,
                                    EntityPlayer playerIn, EnumHand hand, EnumFacing facing,
                                    float hitX, float hitY, float hitZ) {
        if (worldIn.isRemote) return true;

        TileEntity te = worldIn.getTileEntity(pos);
        if (!(te instanceof TileEntityChakraBoiler)) return false;
        TileEntityChakraBoiler boiler = (TileEntityChakraBoiler) te;
        ItemStack held = playerIn.getHeldItem(hand);

        // --- Sneak + Water Bucket → fill water ---
        if (playerIn.isSneaking() && held.getItem() == Items.WATER_BUCKET) {
            if (boiler.addWater(1000, playerIn)) {
                if (!playerIn.capabilities.isCreativeMode) {
                    playerIn.setHeldItem(hand, new ItemStack(Items.BUCKET));
                }
            }
            return true;
        }

        // --- Sneak + Empty Hand → infuse chakra ---
        if (playerIn.isSneaking() && held.isEmpty()) {
            boiler.chargeFromPlayer(playerIn);
            return true;
        }

        // --- Normal Right-click → open GUI ---
        playerIn.openGui(
                ShinobiCulinary.INSTANCE,
                0, // GUI ID for Chakra Boiler
                worldIn,
                pos.getX(), pos.getY(), pos.getZ()
        );
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
        if (net.minecraft.client.gui.GuiScreen.isShiftKeyDown()) {
            tooltip.add("§bUses chakra and heat to boil ingredients rapidly.");
            tooltip.add("");
            tooltip.add("§f• §bMax Chakra: §f5000");
            tooltip.add("§f• §bWater Capacity: §f20,000 mB");
            tooltip.add("§f• §bCook Time: §fVaries per recipe");

            String key = this.getUnlocalizedName() + ".tooltip";
            if (net.minecraft.util.text.translation.I18n.canTranslate(key)) {
                tooltip.add("");
                tooltip.add("§7" + net.minecraft.util.text.translation.I18n.translateToLocal(key));
            }
        } else {
            tooltip.add("§bUses chakra and heat to boil ingredients rapidly.");
            tooltip.add("");
            tooltip.add("§8§o(Hold §eShift§8§o for details)");
        }
    }



}
