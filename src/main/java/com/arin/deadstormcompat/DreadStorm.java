package com.arin.deadstormcompat;

import mods.flammpfeil.slashblade.registry.combo.ComboState;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dread Storm（独立版）— Forge 1.20.1
 *
 * <p>把《鬼泣5》维吉尔风格的连招做成独立模组。
 * 依赖拔刀剑、墨染琴弦的拔刀剑核心（sbr_core）与 True POWER，
 * **不依赖 The 28th Blade**。
 */
@Mod(DreadStorm.MODID)
public final class DreadStorm {

    public static final String MODID = "dreadstorm";
    public static final Logger LOGGER = LoggerFactory.getLogger("DreadStorm");

    /** Dread Storm 连招状态注册表。 */
    public static final DeferredRegister<ComboState> COMBO_STATE =
            DeferredRegister.create(ComboState.REGISTRY_KEY, MODID);

    /** 裁决之刃（Judgement Cut Stinger）的刀骨架动作。 */
    public static final ResourceLocation JUDGEMENT_CUT_STINGER_MOTION_LOC =
            vmdLocBlade("judgement_cut_stinger");

    public DreadStorm() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, DeadstormConfig.SPEC);

        COMBO_STATE.register(modEventBus);
        com.arin.deadstormcompat.loot.DreadStormLoot.register(modEventBus);

        // 触发 DreadStormComboStateRegistry 的静态初始化
        com.arin.deadstormcompat.dread.DreadStormComboStateRegistry.init();

        // 把刀的连招根指向本模组
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(ComboRootOverrideHandler.class);

        // 玩家动画通过 sbr_core 的 SlashBladePlayerAnimationRegistryEvent 注册，
        // 该事件由 sbr_core 的 MixinPlayerAnimationOverrider 在 MinecraftForge.EVENT_BUS 上 post。
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(
                    com.arin.deadstormcompat.dread.DreadStormPlayerAnim.class);
        }

        LOGGER.info("Dread Storm 已加载，连招根 = {}", prefix("dread_storm/standby"));
    }

    // ---------------------------------------------------------------
    // 路径辅助
    // ---------------------------------------------------------------

    public static ResourceLocation prefix(String path) {
        return new ResourceLocation(MODID, path);
    }

    public static ResourceLocation vmdLocBlade(String path) {
        return prefix("vmd/" + path + ".blade.vmd");
    }

    public static ResourceLocation vmdLocPlayer(String path) {
        return prefix("vmd/" + path + ".player.vmd");
    }
}
