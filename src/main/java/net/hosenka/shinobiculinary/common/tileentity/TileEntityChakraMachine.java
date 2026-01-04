package net.hosenka.shinobiculinary.common.tileentity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentString;
import net.narutomod.Chakra;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public abstract class TileEntityChakraMachine extends TileEntity implements ITickable, IInventory {

    // --- Inventory ---
    protected final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY); // 0=input, 1=output

    // --- Energy & Water Storage ---
    protected double chakraStored = 0.0;
    protected double maxChakra = 5000.0; // upgradeable
    protected double cookProgress = 0.0;
    protected double waterStored = 0.0; // mB

    // --- Constants (not upgradeable values) ---
    public static final double DEFAULT_CHAKRA_COST = 1.0;
    public static final double DEFAULT_COOK_TIME = 200.0;
    public static final double MAX_WATER_MB = 20000.0; // 20 buckets


    // --- Networked cook-time for correct client-side scaling ---
    protected double syncedCookTime = DEFAULT_COOK_TIME;

    // ───────────────────────────────
// Universal Recipe System
// ───────────────────────────────
    public static class RecipeData {
        public final ItemStack result;
        public final double chakraCost;
        public final double waterCost;
        public final double cookTime;
        public final int inputCount;
        public final int outputCount;

        public RecipeData(ItemStack result, double chakraCost, double waterCost, double cookTime,
                          int inputCount, int outputCount) {
            this.result = result;
            this.chakraCost = chakraCost;
            this.waterCost = waterCost;
            this.cookTime = cookTime;
            this.inputCount = inputCount;
            this.outputCount = outputCount;
        }
    }


    // machineName → (item → recipe)
    private static final Map<String, Map<Item, RecipeData>> GLOBAL_RECIPES = new HashMap<>();

    public static Map<String, Map<Item, RecipeData>> getAllRecipes() {
        return java.util.Collections.unmodifiableMap(GLOBAL_RECIPES);
    }


    protected RecipeData currentRecipe = null;

    /** Called by subclasses to register their recipes */
    protected static void registerRecipe(String machineName, Item input, RecipeData data) {
        GLOBAL_RECIPES.computeIfAbsent(machineName, k -> new HashMap<>()).put(input, data);
    }

    /** Lookup helper */
    @Nullable
    protected RecipeData getRecipeFor(ItemStack input) {
        if (input.isEmpty()) return null;
        Map<Item, RecipeData> map = GLOBAL_RECIPES.get(getMachineName());
        return map != null ? map.get(input.getItem()) : null;
    }


    // --- Abstracts ---
    protected abstract ItemStack getResultForInput(ItemStack input);
    protected abstract String getMachineName();

    // --- Hooks for subclasses ---
    public boolean requiresWater() { return true; }
    protected double getChakraCostPerTick() { return DEFAULT_CHAKRA_COST; }
    protected double getWaterUsagePerCraft() { return 100.0; } // default: 100 mB per craft
    protected SoundEvent getActiveSound() { return SoundEvents.BLOCK_FURNACE_FIRE_CRACKLE; }

    /**
     * Returns the total cook time for the current craft.
     * Subclasses should override to return per-recipe times.
     */
    protected double getActiveCookTime() { return DEFAULT_COOK_TIME; }

    // --- Accessors (Safe to use from GUI/Blocks) ---
    public double getChakraStored() { return chakraStored; }
    public double getChakraCapacity() { return maxChakra; }
    public double getWaterStored() { return waterStored; }
    public double getWaterCapacity() { return MAX_WATER_MB; }
    public double getCookProgress() { return cookProgress; }

    // --- Add water (1000 = 1 bucket) ---
    public boolean addWater(int amountMB, @Nullable EntityPlayer player) {
        if (!requiresWater()) return false;

        if (waterStored >= MAX_WATER_MB) {
            if (player != null)
                player.sendMessage(new TextComponentString("§eThe " + getMachineName().replace('_', ' ') + " is already full of water."));
            return false;
        }

        double before = waterStored;
        waterStored = Math.min(waterStored + amountMB, MAX_WATER_MB);
        double added = waterStored - before;

        if (added > 0 && player != null) {
            double percent = (waterStored / MAX_WATER_MB) * 100.0;
            player.sendMessage(new TextComponentString(
                    String.format("§bYou pour %.0f mB of water into the %s. (%.0f / %.0f mB, %.1f%% full)",
                            added,
                            getMachineName().replace('_', ' '),
                            waterStored,
                            MAX_WATER_MB,
                            percent)
            ));
        }

        markDirty();
        syncToClient();
        return added > 0;
    }

    // --- Infuse chakra from player ---
    public void chargeFromPlayer(EntityPlayer player) {
        Chakra.PathwayPlayer cp = Chakra.pathway(player);
        if (cp == null) {
            player.sendMessage(new TextComponentString("§eYou do not possess chakra to infuse into the " + getMachineName().replace('_', ' ') + "."));
            return;
        }

        if (chakraStored >= maxChakra) {
            player.sendMessage(new TextComponentString("§eThe " + getMachineName().replace('_', ' ') + " is already fully charged."));
            return;
        }

        double drained = 0;
        while (cp.consume(2.0) && drained < 200.0 && chakraStored < maxChakra) {
            drained += 2.0;
            chakraStored = Math.min(chakraStored + 2.0, maxChakra);
        }

        if (drained > 0) {
            player.sendMessage(new TextComponentString(String.format(
                    "§bYou infuse %d chakra into the %s. Stored: %d / %d%s",
                    (int) drained,
                    getMachineName().replace('_', ' '),
                    (int) chakraStored,
                    (int) maxChakra,
                    requiresWater() ? (" | Water: " + (int) waterStored + " mB") : ""
            )));
        } else {
            player.sendMessage(new TextComponentString("§eYou don’t have enough chakra to charge the " + getMachineName().replace('_', ' ') + "."));
        }

        markDirty();
        syncToClient();
    }


    // --- Tick update ---
    @Override
    public void update() {
        if (world.isRemote) return;

        ItemStack input = items.get(0);
        ItemStack output = items.get(1);

        // Ask subclass to resolve current recipe & preview result
        ItemStack result = getResultForInput(input); // should set currentRecipe
        if (input.isEmpty() || result.isEmpty() || currentRecipe == null) {
            cookProgress = 0.0;
            syncedCookTime = getActiveCookTime();
            markDirty();
            syncToClient();
            return;
        }

        // Use true per-recipe time for progress
        double totalTime = getActiveCookTime();
        if (totalTime <= 0.0) totalTime = DEFAULT_COOK_TIME;

        // --- Check all operation conditions, including output validity ---
        boolean canOperate = false;
        if (!input.isEmpty() && currentRecipe != null) {
            boolean hasEnoughInput = input.getCount() >= currentRecipe.inputCount;
            boolean hasEnoughChakra = chakraStored >= getChakraCostPerTick();
            boolean hasEnoughWater = !requiresWater() || waterStored >= getWaterUsagePerCraft();

            // Verify output slot compatibility
            ItemStack resultStack = currentRecipe.result.copy();
            boolean outputValid =
                    output.isEmpty() ||
                            (ItemStack.areItemsEqual(output, resultStack)
                                    && ItemStack.areItemStackTagsEqual(output, resultStack)
                                    && output.getCount() + currentRecipe.outputCount <= output.getMaxStackSize());

            canOperate = hasEnoughInput && hasEnoughChakra && hasEnoughWater && outputValid;
        }

        if (canOperate) {
            // spend chakra per tick, advance progress
            chakraStored -= getChakraCostPerTick();
            cookProgress++;

            // keep client-side scaling smooth
            if (world.getTotalWorldTime() % 5 == 0) {
                syncedCookTime = totalTime;
                markDirty();
                syncToClient();
            }

            // ambience
            if (world.getWorldTime() % 40 == 0) {
                world.playSound(null, pos, getActiveSound(), SoundCategory.BLOCKS, 0.3F, 1.2F);
            }

            // craft complete?
            if (cookProgress >= totalTime) {
                cookProgress = 0.0;

                // consume inputs (per recipe)
                input.shrink(currentRecipe.inputCount);

                // spend water (per recipe)
                if (requiresWater()) {
                    waterStored = Math.max(0.0, waterStored - getWaterUsagePerCraft());
                }

                // build the output stack (respect per-recipe outputCount)
                ItemStack resultStack = currentRecipe.result.copy();
                resultStack.setCount(currentRecipe.outputCount);

                // place/grow in output slot
                if (output.isEmpty()) {
                    items.set(1, resultStack);
                } else if (ItemStack.areItemsEqual(output, resultStack)
                        && ItemStack.areItemStackTagsEqual(output, resultStack)) {
                    output.grow(currentRecipe.outputCount);
                }

                world.playSound(null, pos, SoundEvents.BLOCK_LAVA_EXTINGUISH,
                        SoundCategory.BLOCKS, 0.6F, 1.0F);
                syncedCookTime = totalTime;
                markDirty();
                syncToClient();
            }
        } else {
            // cooling/paused
            if (cookProgress > 0) {
                cookProgress = Math.max(0, cookProgress - 0.5);
                if (world.getTotalWorldTime() % 10 == 0) {
                    syncedCookTime = totalTime;
                    syncToClient();
                }
            }
        }
    }



    // --- Inventory management ---
    @Override public int getSizeInventory() { return items.size(); }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getStackInSlot(int index) { return items.get(index); }

    @Override
    public ItemStack decrStackSize(int index, int count) {
        ItemStack ret = ItemStackHelper.getAndSplit(items, index, count);
        if (!ret.isEmpty()) { markDirty(); syncToClient(); }
        return ret;
    }

    @Override
    public ItemStack removeStackFromSlot(int index) {
        ItemStack ret = ItemStackHelper.getAndRemove(items, index);
        if (!ret.isEmpty()) { markDirty(); syncToClient(); }
        return ret;
    }

    public void increaseMaxChakra(double amount) {
        this.maxChakra += amount;
        if (this.chakraStored > this.maxChakra) {
            this.chakraStored = this.maxChakra;
        }
        markDirty();

        if (world != null && !world.isRemote) {
            world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
        }
    }



    @Override
    public void setInventorySlotContents(int index, ItemStack stack) {
        items.set(index, stack);
        if (!stack.isEmpty() && stack.getCount() > getInventoryStackLimit()) {
            stack.setCount(getInventoryStackLimit());
        }
        markDirty();
        syncToClient();
    }

    @Override public int getInventoryStackLimit() { return 64; }
    @Override public boolean isUsableByPlayer(EntityPlayer player) {
        return !isInvalid() && player.getDistanceSq(pos.add(0.5, 0.5, 0.5)) <= 64;
    }

    @Override public void openInventory(EntityPlayer player) {}
    @Override public void closeInventory(EntityPlayer player) {}
    @Override public void clear() { items.clear(); markDirty(); syncToClient(); }

    @Override public String getName() { return "container." + getMachineName(); }
    @Override public boolean hasCustomName() { return false; }
    @Override public int getField(int id) { return 0; }
    @Override public void setField(int id, int value) {}
    @Override public int getFieldCount() { return 0; }

    // --- NBT Save / Load ---
    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        ItemStackHelper.saveAllItems(compound, items);
        compound.setDouble("ChakraStored", chakraStored);
        compound.setDouble("CookProgress", cookProgress);
        compound.setDouble("WaterStored", waterStored);
        compound.setDouble("SyncedCookTime", syncedCookTime);
        compound.setDouble("MaxChakra", maxChakra);

        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        ItemStackHelper.loadAllItems(compound, items);
        chakraStored = compound.getDouble("ChakraStored");
        cookProgress = compound.getDouble("CookProgress");
        waterStored = compound.getDouble("WaterStored");
        if (compound.hasKey("SyncedCookTime")) {
            syncedCookTime = compound.getDouble("SyncedCookTime");
        } else {
            syncedCookTime = DEFAULT_COOK_TIME;
        }
        if (compound.hasKey("MaxChakra")) {
            maxChakra = compound.getDouble("MaxChakra");
        } else {
            maxChakra = 5000.0; // default
        }

    }

    // --- Network Sync ---
    protected void syncToClient() {
        if (world != null && !world.isRemote) {
            world.notifyBlockUpdate(pos, world.getBlockState(pos), world.getBlockState(pos), 3);
            markDirty();
        }
    }

    @Override public NBTTagCompound getUpdateTag() { return writeToNBT(new NBTTagCompound()); }
    @Override public void handleUpdateTag(NBTTagCompound tag) { readFromNBT(tag); }
    @Override public SPacketUpdateTileEntity getUpdatePacket() { return new SPacketUpdateTileEntity(pos, 0, writeToNBT(new NBTTagCompound())); }
    @Override public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) { readFromNBT(pkt.getNbtCompound()); }

    // --- Slots ---
    @Override public boolean isItemValidForSlot(int index, ItemStack stack) { return index == 0; }

    // --- GUI helper ---
    public int getCookProgressScaled(int pixels) {
        // client scales against the last server-synced total time;
        // server uses the live active time
        double totalTime = (world != null && world.isRemote) ? syncedCookTime : getActiveCookTime();
        if (totalTime <= 0) totalTime = DEFAULT_COOK_TIME;

        double ratio = cookProgress / totalTime;
        if (ratio > 1.0) ratio = 1.0;
        if (ratio < 0.0) ratio = 0.0;

        return (int)(ratio * pixels);
    }
}
