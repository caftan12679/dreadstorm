package com.arin.deadstormcompat.dread;

import com.arin.deadstormcompat.DeadstormConfig;
import com.arin.deadstormcompat.DreadStorm;
import mods.flammpfeil.slashblade.capability.inputstate.CapabilityInputState;
import mods.flammpfeil.slashblade.capability.inputstate.IInputState;
import mods.flammpfeil.slashblade.capability.inputstate.InputState;
import mods.flammpfeil.slashblade.util.InputCommand;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.mrqx.sbr_core.utils.InputStream;
import net.mrqx.sbr_core.utils.JustSlashArtManager;

import java.util.EnumSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.Objects;

/**
 * 把「方向键 + 攻击」路由到对应的连招状态。
 *
 * <p>对应 True POWER 1.21.1 的 {@code ComboCommandsHandler}，
 * 但 1.20.1 的 True POWER 1.2.1 没有这个类，因此在这里自行实现。
 *
 * <p>关于「锁定」：鬼泣里要先进入锁定状态才能打出上挑/迅冲斩/虚无刀界。
 * 在拔刀剑里这个状态就是<b>潜行（蹲下）</b>，不需要真的锁定到生物。
 */
@SuppressWarnings("unused")
public final class DreadStormComboCommands {

    /** 虚无刀界 / 无影：前进与后退的按键窗口（tick）。 */
    private static final long SEQUENCE_OLD_TICK = 10L;

    public static ResourceLocation processComboCommand(LivingEntity livingEntity) {
        IInputState inputState = livingEntity.getCapability(CapabilityInputState.INPUT_STATE).orElseGet(InputState::new);
        EnumSet<InputCommand> commands = inputState.getCommands(livingEntity);

        // 锁定状态 = 潜行
        boolean lockedOn = commands.contains(InputCommand.SNEAK);
        boolean onGround = livingEntity.onGround();

        ResourceLocation defaultCombo = onGround
                ? defaultGroundCombo(livingEntity, commands, lockedOn)
                : defaultAerialCombo(livingEntity, commands, lockedOn);

        if (!DreadStormCompat.bladeState(livingEntity.getMainHandItem()).isPresent()
                || livingEntity.level().isClientSide) {
            return defaultCombo;
        }

        InputStream inputStream = InputStream.getOrCreateInputStream(livingEntity);
        ResourceLocation id = defaultCombo;

        // 先查「前→后」双键序列：虚无刀界 / 无影
        if (lockedOn && sequenceMatches(inputStream)) {
            id = onGround
                    ? DreadStormComboStateRegistry.VOID_SLASH.getId()
                    : DreadStormComboStateRegistry.NO_SHADOW.getId();
        } else if (lockedOn) {
            // 单键招式走时间线表
            id = DreadStormInputTimeLines.INPUTS.entrySet().stream()
                    .filter(entry -> inputStream.checkTimeLineInput(entry.getKey()))
                    .findFirst()
                    .map(Map.Entry::getValue)
                    .orElse(defaultCombo);
        }

        if (DeadstormConfig.DEBUG_LOG.get()) {
            StringBuilder sb = new StringBuilder();
            sb.append("[DreadStorm] processCombo: onGround=").append(onGround)
                    .append(" lockOn(sneak)=").append(lockedOn)
                    .append(" commands=").append(commands)
                    .append(" sequence=").append(sequenceMatches(inputStream))
                    .append(" -> ").append(id);
            for (Map.Entry<LinkedList<InputStream.TimeLineKeyInput>, ResourceLocation> e
                    : DreadStormInputTimeLines.INPUTS.entrySet()) {
                sb.append("\n    ").append(e.getValue().getPath())
                        .append(" = ").append(inputStream.checkTimeLineInput(e.getKey()));
            }
            DreadStorm.LOGGER.info(sb.toString());
        }

        if (!Objects.equals(id, defaultCombo)) {
            JustSlashArtManager.resetJustCount(livingEntity);
        }
        return id;
    }

    /**
     * 「前进 → 后退」双键序列。
     *
     * <p>不用 {@code checkTimeLineInput}：它要求按键在时间上严格递减，
     * 受 LinkedList 顺序和极窄的 2 tick 窗口限制，实际很难触发。
     * 这里改成两个独立的时间窗判定，宽松且稳定。
     */
    private static boolean sequenceMatches(InputStream stream) {
        return stream.checkInputWithRangedTime(InputCommand.FORWARD, InputStream.InputType.START,
                        SEQUENCE_OLD_TICK, 0L)
                && stream.checkInputWithRangedTime(InputCommand.BACK, InputStream.InputType.START,
                        SEQUENCE_OLD_TICK, 0L);
    }

    public static ResourceLocation defaultCombo(LivingEntity livingEntity, EnumSet<InputCommand> commands, boolean lockedOn) {
        return livingEntity.onGround()
                ? defaultGroundCombo(livingEntity, commands, lockedOn)
                : defaultAerialCombo(livingEntity, commands, lockedOn);
    }

    public static ResourceLocation defaultGroundCombo(LivingEntity livingEntity, EnumSet<InputCommand> commands, boolean lockedOn) {
        // 上挑 / 迅冲斩同样需要锁定状态（潜行）
        if (lockedOn && commands.contains(InputCommand.FORWARD)) {
            return DreadStormComboStateRegistry.RAPID_SLASH.getId();
        }
        if (lockedOn && commands.contains(InputCommand.BACK)) {
            return DreadStormComboStateRegistry.UPPER_SLASH.getId();
        }
        return DreadStormComboStateRegistry.COMBO_A1.getId();
    }

    public static ResourceLocation defaultAerialCombo(LivingEntity livingEntity, EnumSet<InputCommand> commands, boolean lockedOn) {
        if (lockedOn && commands.contains(InputCommand.FORWARD)) {
            return DreadStormComboStateRegistry.RAPID_SLASH.getId();
        }
        if (lockedOn && commands.contains(InputCommand.BACK)) {
            return DreadStormComboStateRegistry.AERIAL_CLEAVE.getId();
        }
        return DreadStormComboStateRegistry.AERIAL_RAVE_A1.getId();
    }
}
