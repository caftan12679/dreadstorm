package com.arin.deadstormcompat;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/** 配置。 */
public final class DeadstormConfig {

    public enum Mode {
        /** 只改连招根为 slashblade:standby 的普通刀。 */
        DEFAULT_ONLY,
        /** 覆盖全部刀。 */
        ALL,
        /** 关闭。 */
        OFF
    }

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.EnumValue<Mode> MODE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> BLACKLIST;
    public static final ModConfigSpec.BooleanValue DEBUG_LOG;
    public static final ModConfigSpec.DoubleValue BASE_SIZE_SCALE;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Dread Storm - 让任意拔刀剑使用本模组的 Dread Storm 连招").push("general");

        MODE = builder
                .comment(" DEFAULT_ONLY = 只接管普通刀（comboRoot 为 slashblade:standby）",
                        " ALL          = 覆盖全部刀",
                        " OFF          = 关闭")
                .defineEnum("mode", Mode.ALL);

        BLACKLIST = builder
                .comment("按物品注册名排除，例如 [\"slashblade:muramasa\"]")
                .defineListAllowEmpty("blacklist", List.of(), () -> "", o -> o instanceof String);

        DEBUG_LOG = builder
                .comment("打印 comboRoot 改写日志")
                .define("debug_log", true);

        BASE_SIZE_SCALE = builder
                .comment("刀光尺寸 / 攻击范围缩放系数。",
                        "拔刀剑的机制：baseSize != 1.0 时，会按 baseSize 的比例",
                        "以 ADD_MULTIPLIED_TOTAL 加到玩家的 ENTITY_INTERACTION_RANGE，",
                        "所以 baseSize=2 实际等于攻击范围 +200%（3 倍），远大于刀光覆盖。",
                        "0.5 会把 2.0 压到 1.0（不加成，用玩家默认范围），最贴合刀光。",
                        "默认 0.5，范围 0.0 ~ 2.0。")
                .defineInRange("base_size_scale", 0.5D, 0.0D, 2.0D);

        builder.pop();
        SPEC = builder.build();
    }

    private DeadstormConfig() {
    }

    /**
     * 按配置系数缩放刀光尺寸。
     *
     * <p>拔刀剑在 {@code EntitySlashEffect.tick()} 里，当 {@code baseSize != 1.0f} 时
     * 会给玩家的 {@code ENTITY_INTERACTION_RANGE} 加一个
     * {@code ADD_MULTIPLIED_TOTAL} 修饰符，幅度就是 baseSize。
     * 也就是说 {@code baseSize=2} → 攻击范围 +200%，判定远大于刀光。
     *
     * <p>这里缩放后，默认 0.5 会把 2.0 压到 1.0，正好不触发加成。
     */
    public static float scaleBaseSize(float baseSize) {
        try {
            double scale = BASE_SIZE_SCALE.get();
            return (float) (baseSize * scale);
        } catch (Throwable t) {
            return baseSize;
        }
    }
}
