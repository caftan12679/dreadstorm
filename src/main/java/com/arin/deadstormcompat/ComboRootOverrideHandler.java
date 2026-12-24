package com.arin.deadstormcompat;

import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import mods.flammpfeil.slashblade.event.SlashBladeEvent;
import mods.flammpfeil.slashblade.registry.ComboStateRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

/**
 * 把拔刀剑的 comboRoot 指向本模组的 Dread Storm 连招树。
 *
 * <p>{@code root_combo} 只是刀状态里的一个可写 ResourceLocation，默认是
 * {@code slashblade:standby}。我们的 {@code dreadstorm:dread_storm/*} 在全局注册表里，
 * 所以改这一个字段，任意一把刀都能用上这套连招。
 */
public final class ComboRootOverrideHandler {

    private static final ResourceLocation TARGET = DreadStorm.prefix("dread_storm/standby");
    private static final ResourceLocation VANILLA =
            ResourceLocation.tryParse("slashblade:standby");

    private static boolean notRegisteredLogged = false;

    private ComboRootOverrideHandler() {
    }

    @SubscribeEvent
    public static void onBladeUpdate(SlashBladeEvent.UpdateEvent event) {
        DeadstormConfig.Mode mode = DeadstormConfig.MODE.get();
        if (mode == DeadstormConfig.Mode.OFF) {
            return;
        }

        // 连招没注册成功就别乱写，否则刀会静默失灵且难以排查
        if (!isTargetRegistered()) {
            if (!notRegisteredLogged) {
                notRegisteredLogged = true;
                DreadStorm.LOGGER.error("{} 未注册，comboRoot 覆写停用。", TARGET);
            }
            return;
        }

        ISlashBladeState state = event.getSlashBladeState();
        if (state == null) {
            return;
        }

        ResourceLocation current = state.getComboRoot();

        // 已经是目标值就不再写入，避免每 tick 制造无意义的 NBT 变更
        if (TARGET.equals(current)) {
            return;
        }

        // DEFAULT_ONLY 只接管本来就指向拔刀剑默认根的普通刀，
        // 其他 mod 自带连招的刀（其他附属自带连招的刀）保持原样
        if (mode == DeadstormConfig.Mode.DEFAULT_ONLY && !isVanillaStandby(current)) {
            return;
        }

        if (isBlacklisted(event.getBlade())) {
            return;
        }

        state.setComboRoot(TARGET);
        if (DeadstormConfig.DEBUG_LOG.get()) {
            DreadStorm.LOGGER.info("[DreadStorm] comboRoot: {} -> {}", current, TARGET);
        }
    }

    private static boolean isTargetRegistered() {
        try {
            return ComboStateRegistry.REGISTRY.get().getValue(TARGET) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean isVanillaStandby(ResourceLocation current) {
        if (current == null) {
            return true;
        }
        return VANILLA != null && VANILLA.equals(current);
    }

    private static boolean isBlacklisted(ItemStack stack) {
        List<? extends String> list = DeadstormConfig.BLACKLIST.get();
        if (list == null || list.isEmpty() || stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String name = id.toString();
        for (Object entry : list) {
            if (entry instanceof String s && s.equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }
}
