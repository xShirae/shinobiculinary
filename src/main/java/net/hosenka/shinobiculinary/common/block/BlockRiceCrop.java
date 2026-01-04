package net.hosenka.shinobiculinary.common.block;

import net.hosenka.shinobiculinary.common.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockRiceCrop extends BlockCrops {

    public static final PropertyInteger RICE_AGE = PropertyInteger.create("age", 0, 3);

    public BlockRiceCrop() {
        setUnlocalizedName("rice_crop");
        setTickRandomly(true);
        setDefaultState(this.blockState.getBaseState().withProperty(RICE_AGE, 0));
    }

    // ---- Override Age System ----
    @Override
    public int getMaxAge() {
        return 3;
    }

    @Override
    protected PropertyInteger getAgeProperty() {
        return RICE_AGE;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, RICE_AGE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(RICE_AGE, Math.min(meta, getMaxAge()));
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(RICE_AGE);
    }

    @Override
    public int damageDropped(IBlockState state) {
        return 0;
    }

    // ---- Custom Drops ----
    @Override
    protected Item getSeed() {
        return ModItems.riceSeed;
    }

    @Override
    protected Item getCrop() {
        return ModItems.rice;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : new Random();

        if (isMaxAge(state)) {
            int riceAmount = 1;

            if (fortune > 0) {
                riceAmount += rand.nextInt(fortune + 1);
            }

            drops.add(new ItemStack(getCrop(), riceAmount));
            drops.add(new ItemStack(getSeed(), 1 + rand.nextInt(3))); // 1–3 seeds
        } else {
            drops.add(new ItemStack(getSeed(), 1));
        }
    }

    // ---- Water Dependency / Farm Validation ----
    private boolean isNearWater(World world, BlockPos pos) {
        for (EnumFacing facing : EnumFacing.values()) {
            BlockPos checkPos = pos.offset(facing);
            Block block = world.getBlockState(checkPos).getBlock();
            if (block == Blocks.WATER || block == Blocks.FLOWING_WATER)
                return true;
        }

        // Diagonals
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                    BlockPos diag = pos.add(dx, 0, dz);
                    Block block = world.getBlockState(diag).getBlock();
                    if (block == Blocks.WATER || block == Blocks.FLOWING_WATER)
                        return true;
                }
            }
        }

        return false;
    }

    private boolean hasValidFarmland(World world, BlockPos pos) {
        IBlockState below = world.getBlockState(pos.down());
        return below.getBlock() instanceof BlockFarmland && isNearWater(world, pos.down());
    }

    private void checkAndDrop(World world, BlockPos pos, IBlockState state) {
        if (!hasValidFarmland(world, pos)) {
            world.destroyBlock(pos, true);
        }
    }

    // ---- Environmental Checks ----
    @Override
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        super.neighborChanged(state, world, pos, blockIn, fromPos);
        checkAndDrop(world, pos, state);
    }

    @Override
    public void onBlockAdded(World world, BlockPos pos, IBlockState state) {
        super.onBlockAdded(world, pos, state);
        checkAndDrop(world, pos, state);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        super.updateTick(world, pos, state, rand);
        checkAndDrop(world, pos, state);
    }


    @Override
    public void onNeighborChange(IBlockAccess world, BlockPos pos, BlockPos neighbor) {
        if (world instanceof World) {
            checkAndDrop((World) world, pos, ((World) world).getBlockState(pos));
        }
    }
}
