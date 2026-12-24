package com.arin.deadstormcompat.loot;

import com.arin.deadstormcompat.DreadStorm;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.registry.slashblade.SlashBladeDefinition;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;

import javax.annotation.Nonnull;
import java.util.List;

/**
 * 把拔刀剑按各自概率注入战利品表。
 *
 * <p>刀的 ItemStack 通过 {@link SlashBladeDefinition#getBlade(HolderLookup.Provider)} 构造，
 * 数据组件/NBT 完全由拔刀剑自己负责，避免手写序列化出错。
 */
public class AddBladeModifier extends LootModifier {

    /** 一把刀 + 它的出现概率。 */
    public record Entry(ResourceLocation blade, double chance) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                ResourceLocation.CODEC.fieldOf("blade").forGetter(Entry::blade),
                Codec.DOUBLE.fieldOf("chance").forGetter(Entry::chance)
        ).apply(inst, Entry::new));
    }

    public static final MapCodec<AddBladeModifier> MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            IGlobalLootModifier.LOOT_CONDITIONS_CODEC.fieldOf("conditions").forGetter(m -> m.conditions),
            Entry.CODEC.listOf().fieldOf("entries").forGetter(m -> m.entries)
    ).apply(inst, AddBladeModifier::new));

    public static final Codec<AddBladeModifier> CODEC = MAP_CODEC.codec();

    private final List<Entry> entries;

    public AddBladeModifier(LootItemCondition[] conditions, List<Entry> entries) {
        super(conditions);
        this.entries = entries;
    }

    @Nonnull
    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        Registry<SlashBladeDefinition> registry;
        HolderLookup.Provider lookup;
        try {
            registry = SlashBlade.getSlashBladeDefinitionRegistry(context.getLevel());
            lookup = context.getLevel().registryAccess();
        } catch (Throwable t) {
            return generatedLoot;
        }
        if (registry == null || lookup == null) {
            return generatedLoot;
        }

        RandomSource random = context.getRandom();

        for (Entry entry : entries) {
            // 每把刀独立 roll，chance 就是它出现的概率
            if (random.nextDouble() >= entry.chance()) {
                continue;
            }
            SlashBladeDefinition def = registry.get(entry.blade());
            if (def == null) {
                DreadStorm.LOGGER.debug("战利品表引用了不存在的刀: {}", entry.blade());
                continue;
            }
            try {
                ItemStack blade = def.getBlade();
                if (!blade.isEmpty()) {
                    generatedLoot.add(blade);
                }
            } catch (Throwable t) {
                DreadStorm.LOGGER.warn("生成刀失败: {}", entry.blade(), t);
            }
        }

        return generatedLoot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
