package net.hosenka.shinobiculinary.common;

import net.hosenka.shinobiculinary.common.potion.PotionChakraDrain;
import net.minecraft.potion.Potion;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry; // <-- correct import
import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.hosenka.shinobiculinary.common.potion.PotionPoisonImmunity;
import net.hosenka.shinobiculinary.common.potion.PotionChakraRegen;

@Mod.EventBusSubscriber(modid = ShinobiCulinary.MODID)
public class ModPotions {

    public static Potion POISON_IMMUNITY;
    public static Potion CHAKRA_REGEN;
    public static Potion CHAKRA_DRAIN;

    @SubscribeEvent
    public static void onRegisterPotions(RegistryEvent.Register<Potion> event) {

        POISON_IMMUNITY = new PotionPoisonImmunity()
                .setRegistryName(ShinobiCulinary.MODID, "poison_immunity");

        CHAKRA_REGEN = new PotionChakraRegen()
                .setRegistryName(ShinobiCulinary.MODID, "chakra_regen");

        CHAKRA_DRAIN = new PotionChakraDrain()
                .setRegistryName(ShinobiCulinary.MODID, "chakra_drain");

        event.getRegistry().registerAll(
                POISON_IMMUNITY,
                CHAKRA_REGEN,
                CHAKRA_DRAIN
        );
    }
}
