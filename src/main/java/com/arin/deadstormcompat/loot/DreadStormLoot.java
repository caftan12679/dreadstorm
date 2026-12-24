package com.arin.deadstormcompat.loot;

import com.arin.deadstormcompat.DreadStorm;
import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** 战利品修饰器注册。 */
public final class DreadStormLoot {

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, DreadStorm.MODID);

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>,
            MapCodec<? extends IGlobalLootModifier>> ADD_BLADE =
            LOOT_MODIFIERS.register("add_blade", () -> AddBladeModifier.CODEC);

    public static void register(IEventBus bus) {
        LOOT_MODIFIERS.register(bus);
    }

    private DreadStormLoot() {
    }
}
