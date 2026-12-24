package com.arin.deadstormcompat.dread;

import mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;
import net.mrqx.sbr_core.utils.InputStream;

import java.util.Map;

/**
 * 预输入事件（本模组内部使用）。
 *
 * <p>原版是 True POWER 1.3.3 的 {@code net.mrqx.truepower.event.PreInputEvent}，
 * 1.20.1 的 True POWER 1.2.1 没有这套预输入子系统，因此在本模组内重建。
 */
@Cancelable
public class DreadStormPreInputEvent extends Event {

    private final ItemStack blade;
    private final ISlashBladeState slashBladeState;
    private final Level level;
    private final LivingEntity entity;
    private final InputStream inputStream;
    private final Map.Entry<Integer, ResourceLocation> currentComboStateTicks;
    private ResourceLocation preInputComboStateId;

    public DreadStormPreInputEvent(ItemStack blade,
                                   ISlashBladeState slashBladeState,
                                   Level level,
                                   LivingEntity entity,
                                   InputStream inputStream,
                                   ResourceLocation preInputComboStateId,
                                   Map.Entry<Integer, ResourceLocation> currentComboStateTicks) {
        this.blade = blade;
        this.slashBladeState = slashBladeState;
        this.level = level;
        this.entity = entity;
        this.inputStream = inputStream;
        this.preInputComboStateId = preInputComboStateId;
        this.currentComboStateTicks = currentComboStateTicks;
    }

    public ItemStack getBlade() {
        return blade;
    }

    public ISlashBladeState getSlashBladeState() {
        return slashBladeState;
    }

    public Level getLevel() {
        return level;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public InputStream getInputStream() {
        return inputStream;
    }

    public ResourceLocation getPreInputComboStateId() {
        return preInputComboStateId;
    }

    public void setPreInputComboStateId(ResourceLocation id) {
        this.preInputComboStateId = id;
    }

    public Map.Entry<Integer, ResourceLocation> getCurrentComboStateTicks() {
        return currentComboStateTicks;
    }
}
