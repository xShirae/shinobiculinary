package net.hosenka.shinobiculinary;

import net.hosenka.shinobiculinary.common.block.BlockChakraSteamer;
import net.hosenka.shinobiculinary.common.block.BlockChakraBoiler;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.state.IBlockState;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.Event;

@Mod.EventBusSubscriber(modid = ShinobiCulinary.MODID)
public final class InteractionEvents {

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || stack.getItem() != Items.WATER_BUCKET) return;
        if (!event.getEntityPlayer().isSneaking()) return;

        BlockPos pos = event.getPos();
        IBlockState state = event.getWorld().getBlockState(pos);

        // Works for both the Chakra Steamer and Boiler
        if (!(state.getBlock() instanceof BlockChakraSteamer ||
                state.getBlock() instanceof BlockChakraBoiler)) return;

        // Prevent vanilla bucket water placement
        event.setUseItem(Event.Result.DENY);   // Stop water from being placed
        event.setUseBlock(Event.Result.ALLOW); // Allow block interaction
    }
}
