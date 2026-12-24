# Dread Storm

把《鬼泣5》风格的 **Dread Storm（死亡风暴）** 连招做成一个**独立的拔刀剑扩展**：
自己注册连招状态、自带 VMD 动作资产、自己驱动 PlayerAnimator，
然后把**任意**拔刀剑的连招根指向它。

不依赖 The 28th Blade（teblade），装上就能用。

## 原理

拔刀剑的连招入口 `root_combo` 只是刀状态里的一个可写 `ResourceLocation`：

```java
ISlashBladeState#getComboRoot()
ISlashBladeState#setComboRoot(ResourceLocation)
```

本模组做三件事：

1. **注册连招** —— 用拔刀剑公开的 `ComboState.REGISTRY_KEY` 自建 `dreadstorm:` 命名空间的
   `DeferredRegister<ComboState>`，注册 `standby` 与 8 个带独立 VMD 的招式。
2. **注入玩家动画** —— 把这 8 招的 `.player.vmd` 塞进 `PlayerAnimationOverrider` 的动画表
   （key 就是 ComboState 的注册 ID，因为 `BladeMotionEvent.getCombo()` 传的是它）。
3. **改写连招根** —— 订阅 `SlashBladeEvent.UpdateEvent`，按策略把 `comboRoot` 指向
   `dreadstorm:standby`。

刀本体动画由拔刀剑自己加载 `dreadstorm:vmd/<名字>.blade.vmd`（`BladeMotionManager.getMotion`），
不需要我们介入。

## 包含的招式

| 招式 | VMD 帧数 | 类型 |
|---|---|---|
| `combo_b` | 331 | 地面 |
| `judgement_cut_stinger` | 106 | 地面 |
| `combo_a4` | 86 | 地面 |
| `upper_slash` | 183 | 地面 |
| `rapid_slash` | 57 | 地面 |
| `no_shadow` | 82 | 地面 |
| `diving_star` | 56 | 空中 |
| `aerial_rave_b4_loop` | 11 | 空中 |

第一阶段是一条**线性派生链**：`combo_b → combo_a4 → rapid_slash → upper_slash →
no_shadow → judgement_cut_stinger → combo_b`，空中两招互相循环，超时都回到待机。

## 环境要求

| 项 | 版本 |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.256+（工程按 21.1.256 编译） |
| Java | 21 |
| 拔刀剑：重锋 | 1.21.1（必需） |
| PlayerAnimator | 1.21.1（可选，但**不装就没有玩家挥刀动画**） |
| True POWER | 可选，与本模组无耦合 |

## 配置

`config/dreadstorm-common.toml`

```toml
[general]
    # DEFAULT_ONLY = 只改普通刀（comboRoot 为 slashblade:standby）
    # ALL          = 覆盖全部刀
    # OFF          = 关闭
    mode = "DEFAULT_ONLY"

    # 按物品注册名排除
    blacklist = []
```

`DEFAULT_ONLY` 是刻意设计的默认值：只接管本来就指向 `slashblade:standby` 的普通刀，
不会打扰其他 mod 自带连招的刀。

## 构建

```bash
sh gradlew build
```

产物：`build/libs/dreadstorm-1.0.0.jar`

## 连招为什么能打出伤害

`ComboState` 本身**只描述动画与状态机，不产生任何攻击判定**。伤害、刀光、碰撞箱、
音效与缓降全部由 `clickAction` 里调用 `AttackManager.doSlash(...)` 生成
`EntitySlashEffect` 来完成：

```java
.clickAction(le -> AttackManager.doSlash(le, angle, Vec3.ZERO, false, false, damageScale))
```

`clickAction` 在 `ISlashBladeState#updateComboSeq` 里被调用，**每次切换到该招式时触发一次**。

同时 `next` 必须用 `ComboState.TimeoutNext.buildFromFrame(frame, fn)` 包装，
否则连招窗口不生效。

> 曾经踩过的坑：只写 `.motionLoc(...)` 而不写 `.clickAction(...)`，
> 表现就是「攻击时只播动画，没有伤害、没有刀光、没有碰撞箱、没有音效、也没有缓降」。

## 尚未验证的点（重要）

代码编译通过、产物结构已核对，但**运行时行为尚未在真实客户端验证**：

1. **派生链是否可玩**。当前 `next` 是无条件跳转（只在窗口帧之后生效），实际手感需要进游戏调。
   `startAndEnd` 用的是 VMD 文件内的整段帧号（0 ~ 末帧），teblade 原版会对
   不同招用不同子区间（例如 combo_a4 只用 21~79），所以**动作衔接可能有多余的前后摇**。
2. **伤害数值与斩击角度**。当前统一用 `-80°`、伤害缩放 `0.25`（轻击 `0.18`），
   是从内置招式的量级估出来的，需要实测调整。
3. **`aerial()` 标记是否正确**。空中两招靠这个字段判定，可能需要配合实际的跳跃状态调整。
4. **VMD 加载路径大小写与扩展名**。路径按 teblade 的约定写成
   `vmd/<名字>.blade.vmd`（扩展名包含在路径里），已核对反编译结果，但未实测。
5. **PlayerAnimator 缺失时的行为**。代码里做了保护，但没跑过。

第二阶段计划：从 teblade 逐条还原完整派生树（C3→D3 原地突刺、B2 过头双月斩、
Void Slash→Void Cut 等）。

## 许可

本模组代码以 MIT 发布。VMD 动作资产来自 The 28th Blade（作者 mrqx0195，MIT），
详见 `ATTRIBUTION.md`。
