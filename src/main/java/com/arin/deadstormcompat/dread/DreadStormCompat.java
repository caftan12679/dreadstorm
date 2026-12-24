package com.arin.deadstormcompat.dread;

import com.arin.deadstormcompat.DreadStorm;
import mods.flammpfeil.slashblade.SlashBlade;
import mods.flammpfeil.slashblade.entity.EntitySlashEffect;
import mods.flammpfeil.slashblade.registry.combo.ComboState;
import mods.flammpfeil.slashblade.util.AttackManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.mrqx.sbr_core.utils.InputStream;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.function.Function;

/**
 * 1.20.1 兼容层。
 *
 * <p>本模组原本依赖 sbr_core 1.7.0 的 {@code MrqxComboStateRegistry} 与 True POWER 1.3.3 的
 * {@code ComboCommandsHandler}，这些在 1.20.1 的 sbr_core 1.4.1 / True POWER 1.2.1 里不存在。
 * 这里按原实现（反编译确认）重建所需常量。
 */
public final class DreadStormCompat {

    /** {@code slashblade:none}，即「无连招」。 */
    public static final ResourceLocation NONE_COMBO = SlashBlade.prefix("none");

    /** 恒返回 {@link #NONE_COMBO}，用于 ComboState 的 next / nextOfTimeout。 */
    public static final Function<LivingEntity, ResourceLocation> NONE_COMBO_FUNCTION = entity -> NONE_COMBO;

    /**
     * 收刀音效动作：在第 0 tick 借着拔刀剑的挥刀音效「唰」一声收刀，
     * 并按玩家蓄力程度微调音高。
     *
     * <p>注意原始实现（sbr_core 的 {@code SHEATH_SOUND_ACTION}）直接调了
     * {@code AttackManager.doSlash}，那会真的生成一个 120° 的 EntitySlashEffect，
     * 于是收刀时会多出一道明显的刀光（还可能带判定）。
     * 这里保留音效，但生成后立刻把刀光压成不可见、零伤害、1 tick 消失。
     */
    public static final ComboState.TimeLineTickAction SHEATH_SOUND_ACTION =
            ComboState.TimeLineTickAction.getBuilder().put(0, DreadStormCompat::playSheathSound).build();

    private static void playSheathSound(LivingEntity entity) {
        double pitch;
        if (entity instanceof Player player) {
            float scale = player.getAttackStrengthScale(0.5F);
            pitch = 0.2F + scale * scale * 0.8F;
            player.resetAttackStrengthTicker();
        } else {
            pitch = 1.0D;
        }

        EntitySlashEffect slash = AttackManager.doSlash(entity, 120.0F, false, false, pitch);
        if (slash != null) {
            // 只留声音：隐藏刀光、去掉伤害、立刻消失
            slash.setDamage(0.0D);
            slash.setBaseSize(0.0F);
            slash.setLifetime(1);
        }
        entity.swing(InteractionHand.MAIN_HAND);
    }

    /**
     * sbr_core 1.4.1 没有单键版本的 {@code checkInputWithTimeLineKeyInput}，
     * 用单元素的 {@code checkTimeLineInput} 等价实现。
     */
    public static boolean checkKey(InputStream stream, InputStream.TimeLineKeyInput key) {
        return stream.checkTimeLineInput(new java.util.LinkedList<>(Collections.singletonList(key)));
    }

    /**
     * 是否锁定了目标。
     *
     * <p>拔刀剑的锁定不是按键，而是刀状态里记录的 {@code targetEntityId}：
     * 潜行看向实体时由 {@code LockOnManager} 写入，判定方式就是
     * {@code getTargetEntity != null && isAlive()}。
     */
    public static boolean hasTarget(LivingEntity entity) {
        var state = bladeState(entity.getMainHandItem()).resolve().orElse(null);
        if (state == null) {
            return false;
        }
        net.minecraft.world.entity.Entity target = state.getTargetEntity(entity.level());
        return target != null && target.isAlive();
    }

    /**
     * 取刀的状态能力。
     *
     * <p>SlashBlade 1.9.65 的 {@code CapabilitySlashBlade} 只有 {@code BLADESTATE} 字段，
     * 没有 {@code get(ItemStack)}，所以要手工走 {@code getCapability}。
     */
    public static net.minecraftforge.common.util.LazyOptional<mods.flammpfeil.slashblade.capability.slashblade.ISlashBladeState>
    bladeState(net.minecraft.world.item.ItemStack stack) {
        return stack.getCapability(
                mods.flammpfeil.slashblade.capability.slashblade.CapabilitySlashBlade.BLADESTATE);
    }

    /**
     * 关闭动画对四肢/躯干/头部的混合。
     *
     * <p>为什么用反射：{@code setBlendArms/Legs/Torso/Head} 这几个方法在
     * SlashBlade 1.9.65 里声明在 {@code VmdAnimation} 上并返回 {@code VmdAnimation}，
     * 而 1.9.67 把它们挪到了父类 {@code PlayerAnimationBase} 并改成返回该父类。
     * JVM 的方法签名包含返回类型，直接调用会绑定到具体版本的描述符，
     * 换个版本就抛 {@code NoSuchMethodError}。反射按名字查找（含继承的 public 方法），
     * 两个版本都能命中。
     *
     * <p>只在动画注册时执行一次，不在每帧路径上。
     */
    public static void disableBlending(Object animation) {
        if (animation == null) {
            return;
        }
        for (String name : BLEND_SETTERS) {
            try {
                Method m = animation.getClass().getMethod(name, boolean.class);
                m.invoke(animation, false);
            } catch (NoSuchMethodException ignored) {
                // 该版本没有这个方法，跳过
            } catch (Throwable t) {
                DreadStorm.LOGGER.debug("调用 {} 失败", name, t);
            }
        }
    }

    private static final String[] BLEND_SETTERS = {
            "setBlendArms", "setBlendLegs", "setBlendTorso", "setBlendHead"
    };

    private DreadStormCompat() {
    }
}
