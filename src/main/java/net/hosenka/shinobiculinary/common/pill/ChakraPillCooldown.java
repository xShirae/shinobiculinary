// net.hosenka.shinobiculinary.common.ChakraPillCooldown.java
package net.hosenka.shinobiculinary.common.pill;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

public class ChakraPillCooldown {
    private static final String TAG = "ShinobiCulinaryChakraPillCooldown";

    public static boolean canUse(EntityPlayer player) {
        long now = player.world.getTotalWorldTime();
        long cd = get(player);
        return now >= cd;
    }

    public static void setCooldown(EntityPlayer player, int ticks) {
        long now = player.world.getTotalWorldTime();
        set(player, now + ticks);
    }

    private static long get(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        return data.hasKey(TAG) ? data.getLong(TAG) : 0L;
    }

    private static void set(EntityPlayer player, long value) {
        NBTTagCompound data = player.getEntityData();
        data.setLong(TAG, value);
    }
}
