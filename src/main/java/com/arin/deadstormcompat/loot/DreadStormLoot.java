package com.arin.deadstormcompat.loot;

import com.arin.deadstormcompat.DreadStorm;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 战利品修饰器注册（Forge 1.20.1）。 */
public final class DreadStormLoot {

    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, DreadStorm.MODID);

    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> ADD_BLADE =
            LOOT_MODIFIERS.register("add_blade", () -> AddBladeModifier.CODEC);

    public static void register(IEventBus bus) {
        LOOT_MODIFIERS.register(bus);
    }

    private DreadStormLoot() {
    }
}
