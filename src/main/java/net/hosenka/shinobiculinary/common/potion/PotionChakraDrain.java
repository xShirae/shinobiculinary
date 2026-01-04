package net.hosenka.shinobiculinary.common.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.narutomod.Chakra;
import net.narutomod.PlayerTracker;

public class PotionChakraDrain extends Potion {

    private static final ResourceLocation ICON = new ResourceLocation("shinobiculinary:textures/potions/chakra_drain.png");

    public PotionChakraDrain() {
        super(true, 0x550000); // true = negative effect
        setPotionName("effect.chakra_drain");
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {
        if (!(entity instanceof net.minecraft.entity.player.EntityPlayer)) return;
        net.minecraft.entity.player.EntityPlayer player = (net.minecraft.entity.player.EntityPlayer) entity;

        if (!PlayerTracker.isNinja(player)) return;

        Chakra.PathwayPlayer cp = Chakra.pathway(player);
        if (cp == null) return;

        double drainAmountPerTick;
        switch (amplifier) {
            case 0: drainAmountPerTick = 0.5; break;   // drains 10/sec
            case 1: drainAmountPerTick = 2.0; break;   // drains 40/sec
            case 2: drainAmountPerTick = 5.0; break;   // drains 100/sec
            default: drainAmountPerTick = (amplifier + 1) * 3.0;  // scaling for higher levels
        }

        cp.consume(drainAmountPerTick);
    }


    @Override
    public boolean isReady(int duration, int amplifier) {
        return true;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderInventoryEffect(int x, int y, PotionEffect effect, net.minecraft.client.Minecraft mc) {
        mc.getTextureManager().bindTexture(ICON);
        net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(x+6, y+7, 0, 0, 18, 18, 18, 18);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderHUDEffect(int x, int y, PotionEffect effect, net.minecraft.client.Minecraft mc, float alpha) {
        mc.getTextureManager().bindTexture(ICON);
        net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(x+3, y+3, 0, 0, 18, 18, 18, 18);
    }
}
