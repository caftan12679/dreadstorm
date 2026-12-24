# Dread Storm

把《鬼泣5》维吉尔的 **Dread Storm（死亡风暴）** 连招搬进《我的世界》的拔刀剑模组。

自己注册连招状态、自带 VMD 动作资产、自己驱动 PlayerAnimator，然后把**任意一把拔刀剑**的连招根指向它。
**不依赖 The 28th Blade**，装上就能用。

- 1.21.1 / NeoForge → `main` 分支
- 1.20.1 / Forge → `forge-1.20.1` 分支

---

## 依赖

两个版本都要装这些（缺一样就进不去游戏）：

| 模组 | 1.21.1 | 1.20.1 |
|---|---|---|
| **SlashBlade: Resharped** 拔刀剑：重锋 | 2.2.2 | **1.9.65** |
| **sbr_core**（墨染琴弦的拔刀剑核心） | 1.7.0 | **1.4.1** |
| **True POWER** | 1.3.3 | **1.2.1-hotfix1** |
| **PlayerAnimator**（可选但强烈推荐） | 2.0.4 | 1.0.2-rc1 |

> ⚠️ **1.20.1 的版本组合不能乱换。**
> True POWER 1.2.1 的字节码里写死了 `VmdAnimation.setBlendLegs` 的旧签名，只适用于 SlashBlade ≤ 1.9.65；
> 而 sbr_core 1.4.1-hotfix1 又是专门为 1.9.67 做的，两者互斥。
> **1.9.65 + sbr_core 1.4.1 + True POWER 1.2.1-hotfix1 是唯一能共存的一套。**

---

## 安装

1. 装好上面的依赖
2. 把本模组的 jar 丢进 `mods/`
3. 进游戏，随便拿一把拔刀剑就行——不用合成新武器

---

## 招式

| 招式 | 操作 | 说明 |
|---|---|---|
| 普通连斩 | 连点左键 | 鬼泣式的多段连招 |
| 迅冲斩 | 潜行 + 前进 + 左键 | 突进斩击 |
| 上挑斩 | 潜行 + 后退 + 左键 | 把敌人挑飞 |
| 虚无刀界 | 潜行 + 站地面 + 前→后 + 左键 | 召唤大量剑气轰击 |
| 无影 | 潜行 + 空中 + 前→后 + 左键 | 空中的虚无刀界 |
| 空中连斩 | 空中连点左键 | |
| 空中上挑 | 空中 + 潜行 + 后退 + 左键 | |

**「潜行」就是鬼泣里的锁定状态**——按住 Shift 即可，不需要真的锁到某个敌人。

---

## 配置

`config/dreadstorm-common.toml`

| 项 | 默认 | 作用 |
|---|---|---|
| `mode` | `ALL` | `ALL` 接管全部刀 / `DEFAULT_ONLY` 只接管普通刀 / `OFF` 关闭 |
| `blacklist` | `[]` | 按物品注册名排除，例如 `["slashblade:muramasa"]` |
| `debug_log` | `true` | 打印 `comboRoot` 改写与连招路由日志 |
| `base_size_scale` | `0.5` | 刀光尺寸 / 攻击范围缩放（见下） |
| `enable_pre_input` | `true` | 预输入：待机时按住方向键再左键可提前衔接 |
| `blade_arts_need_shift` | `false` | 时间线招式是否额外要求潜行 |
| `require_lock_on` | `true` | 上挑 / 迅冲斩 / 虚无刀界是否需要锁定（潜行） |

### 关于 `base_size_scale`

拔刀剑的机制：`baseSize != 1.0` 时，会给玩家的 `ENTITY_INTERACTION_RANGE`
加一个 `ADD_MULTIPLIED_TOTAL` 修饰符，幅度就是 baseSize。
所以 `baseSize = 2` 实际是**攻击范围 +200%（3 倍）**，远大于刀光实际覆盖的面积
（这是"刀光没碰到却有伤害"的来源）。

`0.5` 会把它压到 `1.0`（不触发加成，用玩家默认范围），最贴合刀光。
想要原汁原味的 28 附属手感就设成 `1.0`。

---

## 内容

### 连招树

`dreadstorm:dread_storm/*` 一整套连招状态，共 40+ 个，
覆盖地面连斩、空中连招、虚无刀界、无影、裁决之刃等。
挂在任意一把刀的 `comboRoot` 上即可生效。

### 玩家动作

16 个 `.vmd` 资产，驱动机器人化的玩家骨架（`DreadStormPlayerAnim`），
覆盖所有招式的起手、循环与收招。

### 村庄战利品

拔刀剑会出现在村庄箱子里，**伤害越高概率越低**，且能出 SA 的刀只在铁匠铺刷新。

**铁匠铺**（`toolsmith` / `weaponsmith` / `armorer`）

| 刀 | 概率 |
|---|---:|
| 无铭刀「木偶」 | 0.15 |
| 利刀「白鞘」 | 0.075 |
| 无铭刀「竹光」 | 0.075 |
| 名刀「银纸竹光」 | 0.05 |
| 无铭「无名」 | 0.025 |
| 狐月刀 黑狐 / 白狐 / 加贺奉行 / 红玉 / 柚木 / 锈刀 | 0.0175 |
| 「千鹤」村正 | 0.0125 |

**普通村庄箱子**（平原 / 沙漠 / 草原 / 雪原 / 针叶林）

| 刀 | 概率 |
|---|---:|
| 无铭刀「木偶」 | 0.15 |
| 利刀「白鞘」 | 0.075 |
| 无铭刀「竹光」 | 0.075 |
| 名刀「银纸竹光」 | 0.05 |

**这些刀不进箱子**：
- 打怪掉落的（散华、妖刀、阎魔刀断刀等）
- 需要打怪掉落的刀当材料的（妖刀、阎魔刀系列）
- 刀挂台转换的、刀挂台佣兵的

测试方法：

```mcfunction
/loot give @s loot minecraft:chests/village/village_toolsmith
/loot give @s loot minecraft:chests/village/village_plains_house
```

### 工作台配方

拔刀剑原有的**工作台配方已全部移除**（13 个），
但保留了修复类配方（断裂的阎魔刀、生锈的鄂门等），
炉子、刀挂台、材料配方都没动。

---

## 从源码构建

需要 JDK 17（1.20.1）或 JDK 21（1.21.1）。

```bash
./gradlew build
```

产物在 `build/libs/`。

`libs/` 里需要放这些第三方 jar（从 Modrinth 下载，**不随仓库分发**）：

```
SlashBladeResharped-<版本>.jar
mrqxs_Slashblade_Core-<版本>.jar
True_POWER-<版本>.jar
player-animation-lib-forge-<版本>.jar
```

CI：`.github/workflows/build.yml`，push 后自动构建并上传 jar 为 artifact。

---

## 致谢

- **拔刀剑：重锋** —— 提供连招系统与 VMD 动作管线
- **The 28th Blade**（mrqx0195）—— 连招树的原始实现，本项目移植自它（MIT）
- **sbr_core**（mrqx0195）—— 输入时间线、Just Slash Art
- **True POWER**（mrqx0195）—— 连招修饰器、虚无刀界
- **《鬼泣5》**（CAPCOM）—— 招式灵感来源

VMD 资产来自 The 28th Blade（MIT），详见 [ATTRIBUTION.md](ATTRIBUTION.md)。

## 许可

MIT
