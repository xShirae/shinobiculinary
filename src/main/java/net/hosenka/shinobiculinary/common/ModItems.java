package net.hosenka.shinobiculinary.common;

import net.hosenka.shinobiculinary.ShinobiCulinary;
import net.hosenka.shinobiculinary.common.interfaces.IModel;
import net.hosenka.shinobiculinary.common.item.ItemChakraShard;
import net.hosenka.shinobiculinary.common.item.ItemNinjaXpPotion;
import net.hosenka.shinobiculinary.common.pill.ItemChakraPill;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Mod.EventBusSubscriber(modid = ShinobiCulinary.MODID)
public class ModItems {

    // Seeds
    public static Item riceSeed, soybeanSeed, redbeanSeed;

    // Base Ingredients
    public static Item rice, riceFlour, wheatFlour;
    public static Item soybean, redbean, cookedSoybean;
    public static Item boiledKelp, groundKelp;
    public static Item ramenEgg;

    // Processed
    public static Item soySauce, tofu;
    public static Item noodles, cookedRice, moromi;

    // Foods
    public static Item dango, okonomiyaki, yakisoba;
    public static Item mochi, suika, yokan, anpan, daifukuMochi;
    public static Item okayu, onigiri, donburi, tofuCurry;
    public static Item misoSoup, tofuSoup, dashiSoup, zenzai, ramen;
    public static Item soyMilk;
    public static ItemChakraPill chakraPill1, chakraPill2, chakraPill3;
    public static Item ninjaXpPotion;
    public static Item chakraShard;



    // Shared cooldown list
    public static ItemChakraPill[] ALL_CHAKRA_PILLS;


    private static Item regBase(IForgeRegistry<Item> registry, String name) {
        Item item = new ItemBase()
                .setUnlocalizedName(name)
                .setRegistryName(name)
                .setCreativeTab(ShinobiCulinary.TAB);
        registry.register(item);
        return item;
    }

    private static <T extends Item> T reg(IForgeRegistry<Item> registry, T item, String name) {
        item.setUnlocalizedName(name)
                .setRegistryName(name)
                .setCreativeTab(ShinobiCulinary.TAB);
        registry.register(item);
        return item;
    }


    @SubscribeEvent
    public static void onRegisterItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> R = event.getRegistry();

        // Seeds
        riceSeed = new ItemRiceSeed(ModBlocks.riceCrop, net.minecraft.init.Blocks.FARMLAND)
                .setUnlocalizedName("rice_seed").setRegistryName("rice_seed").setCreativeTab(ShinobiCulinary.TAB);
        soybeanSeed = new ItemSoybeanSeed(ModBlocks.soybeanCrop, net.minecraft.init.Blocks.FARMLAND)
                .setUnlocalizedName("soybean_seed").setRegistryName("soybean_seed").setCreativeTab(ShinobiCulinary.TAB);
        redbeanSeed = new ItemRedbeanSeed(ModBlocks.redbeanCrop, net.minecraft.init.Blocks.FARMLAND)
                .setUnlocalizedName("redbean_seed").setRegistryName("redbean_seed").setCreativeTab(ShinobiCulinary.TAB);
        R.registerAll(riceSeed, soybeanSeed, redbeanSeed);

        // Base Ingredients
        rice = regBase(R, "rice");
        riceFlour = regBase(R, "rice_flour");
        wheatFlour = regBase(R, "wheat_flour");
        soybean = regBase(R, "soybean");
        redbean = regBase(R, "redbean");
        cookedSoybean = regBase(R, "cooked_soybean");
        boiledKelp = regBase(R, "boiled_kelp");
        groundKelp = regBase(R, "ground_kelp");
        ramenEgg = regBase(R, "ramen_egg");

        // Processed
        soySauce = regBase(R, "soy_sauce");
        tofu = regBase(R, "tofu");
        cookedRice = regBase(R, "cooked_rice");
        noodles = regBase(R, "noodles");
        moromi = regBase(R, "moromi");

// ---------------- SWEETS ----------------
        mochi = reg(R, new ItemChakraFood(6, 0.8F, false, 20, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 100, 1),
                new ItemChakraFood.EffectEntry("minecraft:absorption", 600, 0)
        )), "mochi");

        suika = reg(R, new ItemChakraFood(6, 0.9F, false, 20, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 120, 1),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 600, 0)
        )), "suika");

        dango = reg(R, new ItemChakraFood(7, 0.9F, false, 20, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 130, 2),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 640, 0)
        )), "dango");

        anpan = reg(R, new ItemChakraFood(7, 1.0F, false, 20, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 140, 2),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 700, 0)
        )), "anpan");

        yokan = reg(R, new ItemChakraFood(8, 1.0F, false, 20, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 140, 3),
                new ItemChakraFood.EffectEntry("minecraft:resistance", 600, 0)
        )), "yokan");

        zenzai = reg(R, new ItemChakraFood(8, 1.1F, false, 20, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 140, 3),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 620, 0)
        )) {
            @Override
            public EnumAction getItemUseAction(ItemStack stack) {
                return EnumAction.DRINK;
            }
        }, "zenzai");

        daifukuMochi = reg(R, new ItemChakraFood(9, 1.2F, false, 20, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 160, 3),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 700, 1),
                new ItemChakraFood.EffectEntry("minecraft:absorption", 600, 1)
        )), "daifuku_mochi");


// ---------------- SOUPS ----------------
        tofuSoup = reg(R, new ItemChakraFood(8, 1.1F, false, 60, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 240, 2),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 700, 0),
                new ItemChakraFood.EffectEntry("minecraft:fire_resistance", 1200, 0)
        )) {
            @Override
            public EnumAction getItemUseAction(ItemStack stack) {
                return EnumAction.DRINK;
            }
        }, "tofu_soup");

        dashiSoup = reg(R, new ItemChakraFood(8, 1.1F, false, 60, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 300, 3),
                new ItemChakraFood.EffectEntry("minecraft:water_breathing", 1200, 0)
        )) {
            @Override
            public EnumAction getItemUseAction(ItemStack stack) {
                return EnumAction.DRINK;
            }
        }, "dashi_soup");

        misoSoup = reg(R, new ItemChakraFood(9, 1.2F, false, 60, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 350, 4),
                new ItemChakraFood.EffectEntry("minecraft:resistance", 1200, 0),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 700, 0)
        )) {
            @Override
            public EnumAction getItemUseAction(ItemStack stack) {
                return EnumAction.DRINK;
            }
        }, "miso_soup");


// ---------------- MEALS ----------------
        okayu = reg(R, new ItemChakraFood(9, 1.3F, false, 120, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 450, 1),
                new ItemChakraFood.EffectEntry("minecraft:health_boost", 1200, 0)
        )), "okayu");

        onigiri = reg(R, new ItemChakraFood(10, 1.4F, false, 120, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 500, 1),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 600, 0)
        )), "onigiri");

        donburi = reg(R, new ItemChakraFood(12, 1.6F, false, 120, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 600, 2),
                new ItemChakraFood.EffectEntry("minecraft:strength", 1200, 0),
                new ItemChakraFood.EffectEntry("minecraft:absorption", 1200, 0)
        )), "donburi");

        tofuCurry = reg(R, new ItemChakraFood(12, 1.7F, false, 120, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 700, 3),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 800, 0)
        )), "tofu_curry");

        okonomiyaki = reg(R, new ItemChakraFood(13, 1.8F, false, 120, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 800, 3),
                new ItemChakraFood.EffectEntry("minecraft:strength", 1200, 0),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 600, 1)
        )), "okonomiyaki");


// ---------------- LEGENDARY ----------------
        yakisoba = reg(R, new ItemChakraFood(13, 1.9F, false, 200, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 800, 4),
                new ItemChakraFood.EffectEntry("minecraft:strength", 2400, 0),
                new ItemChakraFood.EffectEntry("minecraft:resistance", 2400, 0),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 800, 0),
                new ItemChakraFood.EffectEntry("minecraft:saturation", 600, 0)
        )), "yakisoba");

        ramen = reg(R, new ItemChakraFood(14, 2.0F, false, 200, Arrays.asList(
                new ItemChakraFood.EffectEntry("shinobiculinary:chakra_regen", 1000, 5),
                new ItemChakraFood.EffectEntry("minecraft:strength", 3000, 1),
                new ItemChakraFood.EffectEntry("minecraft:regeneration", 1000, 1),
                new ItemChakraFood.EffectEntry("minecraft:resistance", 2400, 0),
                new ItemChakraFood.EffectEntry("minecraft:saturation", 1200, 0)
        )), "ramen");



// ---------------- SOY MILK ----------------
        soyMilk = reg(R, new ItemFood(0, 0F, false) {

            @Override
            public EnumAction getItemUseAction(ItemStack s) {
                return EnumAction.DRINK;
            }

            @Override
            public ActionResult<ItemStack> onItemRightClick(World w, EntityPlayer p, EnumHand h) {
                p.setActiveHand(h);
                return new ActionResult<>(EnumActionResult.SUCCESS, p.getHeldItem(h));
            }

            @Override
            protected void onFoodEaten(ItemStack s, World w, EntityPlayer p) {
                if (!w.isRemote) {
                    p.removePotionEffect(MobEffects.POISON);
                    p.addPotionEffect(new PotionEffect(ModPotions.POISON_IMMUNITY, 600, 0, false, true));
                }
            }

            @Override
            @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
                tooltip.add(net.minecraft.client.resources.I18n.format("item.soy_milk.tooltip"));
            }


        }, "soy_milk");



// ---------------- CHAKRA PILLS ----------------
        chakraPill1 = reg(R, new ItemChakraPill(
                600,        // +600 instant (instead of 40)
                120, 2,     // regen for 6 seconds, amp 2 (fast trickle)
                0, 0, 0,
                1800        // cooldown 90s
        ), "chakra_pill_1");

        chakraPill2 = reg(R, new ItemChakraPill(
                1800,       // +1800 instant
                200, 3,     // regen ~10s, very noticeable
                0, 0, 0,
                3000        // cooldown ~2.5 minutes
        ), "chakra_pill_2");

        chakraPill3 = reg(R, new ItemChakraPill(
                3500,        // +3500 instant
                400, 4,      // regen ~20s, big sustain window
                600, 400, 3, // after ~30s → drain hard for ~20s
                7200          // cooldown 6 min
        ), "chakra_pill_3");

// Register cooldown group
        ALL_CHAKRA_PILLS = new ItemChakraPill[] { chakraPill1, chakraPill2, chakraPill3 };

        ninjaXpPotion = reg(R, new ItemNinjaXpPotion(), "ninja_xp_potion");

        chakraShard = reg(R, new ItemChakraShard(1000), "chakra_shard");
    }




        @Mod.EventBusSubscriber(modid = ShinobiCulinary.MODID, value = Side.CLIENT)
    public static class ModelHandler {
        @SubscribeEvent
        public static void onModelRegister(ModelRegistryEvent event) {
            for (Item item : ForgeRegistries.ITEMS.getValuesCollection()) {
                if (item == null) continue;
                if (item.getRegistryName() == null) continue;

                // Use getNamespace() instead of getResourceDomain()
                if (!item.getRegistryName().getResourceDomain().equals(ShinobiCulinary.MODID)) continue;


                ModelLoader.setCustomModelResourceLocation(
                        item,
                        0,
                        new ModelResourceLocation(item.getRegistryName(), "inventory")
                );
            }
        }
    }

}


