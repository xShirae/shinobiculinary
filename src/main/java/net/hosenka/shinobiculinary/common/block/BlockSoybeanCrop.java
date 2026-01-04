package net.hosenka.shinobiculinary.common.block;

import net.hosenka.shinobiculinary.common.ModItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.BlockFarmland;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

public class BlockSoybeanCrop extends BlockCrops {

    public BlockSoybeanCrop() {
        setUnlocalizedName("soybean_crop");
        setTickRandomly(true);
    }

    @Override
    protected Item getSeed() {
        return ModItems.soybeanSeed;
    }

    @Override
    protected Item getCrop() {
        return ModItems.soybean;
    }

    @Override
    public int getMaxAge() {
        return 5; // 6 growth stages (0–5)
    }


    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos,
                         IBlockState state, int fortune) {
        Random rand = world instanceof World ? ((World) world).rand : new Random();

        if (isMaxAge(state)) {
            // Base soybean amount
            int cropAmount = 1 + rand.nextInt(3); // 1–3 soybeans

            // Fortune increases soybeans (not seeds)
            if (fortune > 0) {
                cropAmount += rand.nextInt(fortune + 1); // up to +fortune soybeans
            }

            drops.add(new ItemStack(getCrop(), cropAmount));

            // Seeds always 1–3, NOT affected by fortune
            int seedAmount = 1 + rand.nextInt(3); // 1–3 seeds
            drops.add(new ItemStack(getSeed(), seedAmount));

        } else {
            // Unripe crop = always 1 seed
            drops.add(new ItemStack(getSeed(), 1));
        }
    }


    // --- FIX: ensure crop breaks when farmland disappears ---

    private boolean hasValidFarmland(World world, BlockPos pos) {
        IBlockState below = world.getBlockState(pos.down());
        Block blockBelow = below.getBlock();
        return blockBelow instanceof BlockFarmland;
    }

    private void checkAndDrop(World world, BlockPos pos, IBlockState state) {
        if (!hasValidFarmland(world, pos)) {
            world.destroyBlock(pos, true);
        }
    }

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
