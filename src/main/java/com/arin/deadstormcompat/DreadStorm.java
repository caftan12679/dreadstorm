package com.arin.deadstormcompat;

import mods.flammpfeil.slashblade.registry.combo.ComboState;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Dread Storm（独立版）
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

    public DreadStorm(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON, DeadstormConfig.SPEC);

        COMBO_STATE.register(modEventBus);
        com.arin.deadstormcompat.loot.DreadStormLoot.register(modEventBus);

        // 触发 DreadStormComboStateRegistry 的静态初始化
        com.arin.deadstormcompat.dread.DreadStormComboStateRegistry.init();

        // 把刀的连招根指向本模组
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(ComboRootOverrideHandler.class);

        // 玩家动画必须注册到拔刀剑自己的 MOD 事件总线：
        // PlayerAnimationInitEvent 是在 SlashBlade.MOD_EVENT_BUS 上 post 的，
        // 走 NeoForge 的总线收不到。
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            mods.flammpfeil.slashblade.SlashBlade.MOD_EVENT_BUS.register(
                    com.arin.deadstormcompat.dread.DreadStormPlayerAnim.class);
        }

        LOGGER.info("Dread Storm 已加载，连招根 = {}", prefix("dread_storm/standby"));
    }

    // ---------------------------------------------------------------
    // 路径辅助
    // ---------------------------------------------------------------

    public static ResourceLocation prefix(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    public static ResourceLocation vmdLocBlade(String path) {
        return prefix("vmd/" + path + ".blade.vmd");
    }

    public static ResourceLocation vmdLocPlayer(String path) {
        return prefix("vmd/" + path + ".player.vmd");
    }
}
