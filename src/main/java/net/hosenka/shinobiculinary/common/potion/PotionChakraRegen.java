package net.hosenka.shinobiculinary.common.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.narutomod.Chakra;
import net.narutomod.PlayerTracker;

public class PotionChakraRegen extends Potion {

    private static final ResourceLocation ICON = new ResourceLocation("shinobiculinary:textures/potions/chakra_regen.png");

    public PotionChakraRegen() {
        super(false, 0x00E6FF);
        setPotionName("effect.chakra_regen"); // keep name
    }

    @Override
    public void performEffect(EntityLivingBase entity, int amplifier) {
        if (!(entity instanceof net.minecraft.entity.player.EntityPlayer)) return;
        net.minecraft.entity.player.EntityPlayer player = (net.minecraft.entity.player.EntityPlayer) entity;

        if (!PlayerTracker.isNinja(player)) return;

        Chakra.PathwayPlayer cp = Chakra.pathway(player);
        if (cp == null) return;

        // Base chakra restored *per tick*
        double baseRegen = 0.8; // Regen ~16 per second

        // Amplifier scaling (multiplicative)
        double regen = baseRegen * (amplifier + 1);

        cp.consume(-regen);

        // Optional debug:
        // System.out.println("[ChakraRegen] amp=" + amplifier + " +"+regen+"/tick");
    }


    @Override
    public boolean isReady(int duration, int amplifier) { return true; }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderInventoryEffect(int x, int y, PotionEffect effect, net.minecraft.client.Minecraft mc) {
        mc.getTextureManager().bindTexture(ICON);
        net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(x + 6, y + 7, 0, 0, 18, 18, 18, 18);
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void renderHUDEffect(int x, int y, PotionEffect effect, net.minecraft.client.Minecraft mc, float alpha) {
        mc.getTextureManager().bindTexture(ICON);
        net.minecraft.client.gui.Gui.drawModalRectWithCustomSizedTexture(x + 3, y + 3, 0, 0, 18, 18, 18, 18);
    }
}
