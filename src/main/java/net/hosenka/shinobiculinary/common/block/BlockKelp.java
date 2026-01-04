package net.hosenka.shinobiculinary.common.block;

import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.hosenka.shinobiculinary.common.interfaces.IModel;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Random;

public class BlockKelp extends BlockBush implements IModel {

    private static final int SPREAD_CHANCE = 6;
    private static final int MAX_LOCAL_KELP = 20;
    private static final int SPREAD_RADIUS = 3;

    private static final AxisAlignedBB KELP_AABB =
            new AxisAlignedBB(0.0D, 0.0D, 0.0D, 1.0D, 0.125D, 1.0D);

    public static final PropertyDirection FACING =
            PropertyDirection.create("facing", EnumFacing.Plane.HORIZONTAL);

    public BlockKelp() {
        super(Material.PLANTS);
        setTickRandomly(true);
        setHardness(0.0F);
        setLightOpacity(0);
        setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH));
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return KELP_AABB;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        return NULL_AABB;
    }

    @Override
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }

    @SideOnly(Side.CLIENT)
    @Override
    public BlockRenderLayer getBlockLayer() { return BlockRenderLayer.CUTOUT; }

    // ─────────────────────────────────────────────
    // Placement & Facing
    // ─────────────────────────────────────────────
    @Override
    public IBlockState getStateForPlacement(
            World world, BlockPos pos, EnumFacing facing,
            float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        EnumFacing dir = placer.getHorizontalFacing().getOpposite();
        return getDefaultState().withProperty(FACING, dir);
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(meta));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex();
    }

    // ─────────────────────────────────────────────
    // Placement & Survival Conditions
    // ─────────────────────────────────────────────
    @Override
    public boolean canPlaceBlockAt(World world, BlockPos pos) {
        IBlockState below = world.getBlockState(pos.down());
        return isSand(below) && hasNearbyWater(world, pos);
    }

    @Override
    public boolean canBlockStay(World world, BlockPos pos, IBlockState state) {
        IBlockState below = world.getBlockState(pos.down());
        return isSand(below) && hasNearbyWater(world, pos);
    }

    @Override
    protected boolean canSustainBush(IBlockState state) {
        return isSand(state);
    }

    private boolean isSand(IBlockState state) {
        return state.getBlock() == Blocks.SAND;
    }

    private boolean hasNearbyWater(World world, BlockPos pos) {
        for (BlockPos check : BlockPos.getAllInBox(pos.add(-1, -1, -1), pos.add(1, 1, 1))) {
            if (world.getBlockState(check).getMaterial() == Material.WATER) return true;
        }
        return false;
    }

    // ─────────────────────────────────────────────
    // Updates & Spread
    // ─────────────────────────────────────────────
    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos,
                                Block blockIn, BlockPos fromPos) {
        if (!canBlockStay(world, pos, state)) world.destroyBlock(pos, true);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        if (!canBlockStay(world, pos, state)) {
            world.destroyBlock(pos, true);
            return;
        }

        // Count nearby kelp
        int localCount = 0;
        for (BlockPos check : BlockPos.getAllInBox(pos.add(-4, -2, -4), pos.add(4, 2, 4))) {
            if (world.getBlockState(check).getBlock() == this) {
                localCount++;
            }
        }

        // Smooth scaling: more kelp = slower spread, but not too slow
        int effectiveChance = 6 + (localCount / 3); // base growth + gentle slowdown
        effectiveChance = Math.max(2, Math.min(effectiveChance, 10)); // clamp between 1/2 and 1/10 chance

        if (rand.nextInt(effectiveChance) == 0) {
            attemptSpread(world, pos, state, rand);
        }
    }



    private void attemptSpread(World world, BlockPos origin, IBlockState sourceState, Random rand) {
        int count = 0;
        for (BlockPos check : BlockPos.getAllInBox(origin.add(-4, -2, -4), origin.add(4, 2, 4))) {
            if (world.getBlockState(check).getBlock() == this) {
                if (++count >= MAX_LOCAL_KELP) return;
            }
        }

        BlockPos target = origin.add(
                rand.nextInt(SPREAD_RADIUS * 2 + 1) - SPREAD_RADIUS, 0,
                rand.nextInt(SPREAD_RADIUS * 2 + 1) - SPREAD_RADIUS
        );
        BlockPos below = target.down();

        if (world.isAirBlock(target)
                && isSand(world.getBlockState(below))
                && hasNearbyWater(world, target)) {
            EnumFacing randomFacing = EnumFacing.Plane.HORIZONTAL.random(rand);
            world.setBlockState(target, getDefaultState().withProperty(FACING, randomFacing), 2);
        }
    }

    @Override
    public void registerModels() {
        ShinobiCulinary.PROXY.registerItemRenderer(
                Item.getItemFromBlock(this),
                0,
                "inventory"
        );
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
