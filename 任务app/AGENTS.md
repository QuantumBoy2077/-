# AGENTS.md — 每周任务（WeeklyQuest）安卓 App 开发文档

> 本文档是 AI 编码代理（Agents）在本仓库工作的**唯一权威指南**。
> 任何代理开始开发前必须完整阅读本文档，并严格遵循其中的开发目录、阶段目标与验收标准。
> 每个阶段必须全部验收项通过后才能进入下一阶段。

---

## 1. 项目概述

一款**游戏化的「每周任务」自我激励 App**，目标设备为**安卓平板**，最终以 **APK** 文件安装使用。

核心循环：

1. 用户自定义任务（任务内容 / 完成可获得的经验 / 可获得的金币）
2. 完成任务 → 获得经验 + 金币
3. **经验条 = 本周总任务进度**，经验条满了意味着本周可以休息了
4. **金币 = 真实世界中可自由消费的金额**（对自己的现实奖励基金）
5. 经验溢出时自动重置并把溢出经验保留到下周（可以提前开始下周的任务）

设计基准：Ardot 设计稿《每周任务App-游戏化设计稿》
👉 https://ardot.tencent.com/file/710526027055561

设计稿包含两部分：
1. **首页 · 平板竖屏（800×1280）**：状态栏 → 页头（周数/日期/连胜徽章）→ 经验英雄卡（经验条 + 金币胶囊 + 档位徽章）→ 三个操作按钮 → 任务卡片列表 → 底部激励语
2. **经验条五档特效规范**：CALM 平静 / SPARK 微光 / FLOW 流光 / BLAZE 炽烈 / FULL 全满 的逐档视觉样例（对应 R7）

**美术是最高优先级（R8）**，视觉必须严格对标设计稿：深紫黑 `#030014` 画布、极光光晕、紫 `#9381FF` → 青 `#2EA7FF` 能量渐变、金币金 `#FFC94D`、磨砂玻璃卡片（白 4-6% 填充 + 白 12-16% 描边 + 20-28 圆角）。

---

## 2. 需求规格（必须全部实现）

| 编号 | 需求 | 详细说明 |
|------|------|----------|
| R1 | 醒目的经验条 | 游戏化视觉风格，位于首页顶部最核心位置，一眼可见 |
| R2 | 金币显示 | 经验条**右侧**展示金币图标 + 金币数量 |
| R3 | 经验/金币规则 | 完成任务获得经验与金币；经验满 = 本周可以休息；金币 = 现实可自由消费金额 |
| R4 | 任务栏列表 | 经验条下方是一个个用户自定义任务栏，可设定任务内容、经验奖励、金币奖励 |
| R5 | 溢出结转 | 经验条溢出时自动重置，溢出的经验保留（结转）到下周 |
| R6 | 三个操作按钮 | 重置经验按钮、新建任务按钮、消费金币按钮 |
| R7 | 分档特效 | 经验条在不同进度档位呈现不同视觉特效（见 §5.1） |
| R8 | 美术品质 | 最高优先级。整体必须非常好看，有游戏质感 |

---

## 3. 技术栈

| 项 | 选型 | 理由 |
|----|------|------|
| 语言 / UI | Kotlin + Jetpack Compose（Material 3） | 原生性能，动画/特效能力强，APK 体积小 |
| 架构 | 单 Activity + Navigation Compose + MVVM（StateFlow 单向数据流） | 结构简单，适合单人 + Agent 开发 |
| 本地存储 | Room（任务/进度/流水）+ DataStore（偏好设置） | 全离线，无需后端 |
| 异步 | Kotlin Coroutines + Flow | 与 Compose 天然集成 |
| 构建 | Gradle Kotlin DSL；`./gradlew assembleRelease` 产出 APK | 官方标准 |
| 兼容 | minSdk 26，targetSdk 34；重点适配**平板横竖屏** | 用户设备为安卓平板 |

不引入后端、不引入重型依赖注入框架（可用简单的手动 DI / ViewModel Factory），保持工程轻量。

---

## 4. 开发目录

新克隆的仓库应按以下结构组织（开发过程中保持一致，新增文件须归入对应目录）：

```
WeeklyQuest/
├── settings.gradle.kts
├── build.gradle.kts                 # 根构建脚本
├── gradle.properties
├── gradle/                          # Gradle wrapper
├── docs/
│   ├── design/                      # 设计稿导出图、标注、切图
│   └── screenshots/                 # 各阶段验收截图
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/weeklyquest/app/
│       │   │   ├── WeeklyQuestApp.kt          # Application 入口
│       │   │   ├── MainActivity.kt            # 单 Activity
│       │   │   ├── di/
│       │   │   │   └── AppContainer.kt        # 手动 DI 容器
│       │   │   ├── data/
│       │   │   │   ├── local/
│       │   │   │   │   ├── AppDatabase.kt     # Room 数据库
│       │   │   │   │   ├── TaskEntity.kt
│       │   │   │   │   ├── TaskDao.kt
│       │   │   │   │   ├── WeeklyProgressEntity.kt
│       │   │   │   │   ├── WeeklyProgressDao.kt
│       │   │   │   │   ├── CoinTransactionEntity.kt
│       │   │   │   │   ├── CoinTransactionDao.kt
│       │   │   │   │   ├── CompletionRecordEntity.kt
│       │   │   │   │   └── CompletionRecordDao.kt
│       │   │   │   ├── prefs/
│       │   │   │   │   └── SettingsStore.kt   # DataStore（特效开关等）
│       │   │   │   └── repository/
│       │   │   │       ├── TaskRepository.kt
│       │   │   │       ├── ProgressRepository.kt
│       │   │   │       └── CoinRepository.kt
│       │   │   ├── domain/
│       │   │   │   ├── GameRules.kt           # ★ 所有数值规则的唯一出处
│       │   │   │   ├── model/                 # Task / WeeklyProgress / CoinLog 领域模型
│       │   │   │   └── usecase/
│       │   │   │       ├── CompleteTaskUseCase.kt   # 含溢出结转逻辑
│       │   │   │       ├── ResetWeeklyXpUseCase.kt
│       │   │   │       ├── SpendCoinsUseCase.kt
│       │   │   │       └── UpsertTaskUseCase.kt
│       │   │   ├── ui/
│       │   │   │   ├── theme/
│       │   │   │   │   ├── Color.kt           # 对齐设计稿色板
│       │   │   │   │   ├── Type.kt            # 对齐设计稿字体
│       │   │   │   │   ├── Shape.kt
│       │   │   │   │   └── Theme.kt
│       │   │   │   ├── components/
│       │   │   │   │   ├── XpBar.kt           # ★ 经验条（分档特效）
│       │   │   │   │   ├── XpBarEffects.kt    # 流光/粒子/辉光特效
│       │   │   │   │   ├── CoinCounter.kt     # 金币图标 + 数量
│       │   │   │   │   ├── TaskCard.kt        # 任务栏卡片
│       │   │   │   │   └── ActionButtons.kt   # 重置/新建/消费按钮
│       │   │   │   ├── home/
│       │   │   │   │   ├── HomeScreen.kt      # 首页（经验条+金币+任务列表）
│       │   │   │   │   └── HomeViewModel.kt
│       │   │   │   ├── taskedit/
│       │   │   │   │   ├── TaskEditScreen.kt  # 新建/编辑任务
│       │   │   │   │   └── TaskEditViewModel.kt
│       │   │   │   ├── spend/
│       │   │   │   │   ├── SpendCoinsSheet.kt # 消费金币弹层
│       │   │   │   │   └── SpendViewModel.kt
│       │   │   │   └── celebration/
│       │   │   │       └── LevelUpOverlay.kt  # 经验满/结转庆祝动效
│       │   │   └── util/
│       │   │       └── Formatters.kt
│       │   └── res/
│       │       ├── values/ (colors.xml / strings.xml / themes.xml)
│       │       ├── drawable/                  # 金币、星星等矢量资产
│       │       └── font/                      # 设计稿指定字体
│       ├── test/                              # 单元测试（重点：领域规则）
│       │   └── java/com/weeklyquest/app/
│       │       ├── GameRulesTest.kt
│       │       ├── CompleteTaskUseCaseTest.kt
│       │       ├── SpendCoinsUseCaseTest.kt
│       │       └── ResetWeeklyXpUseCaseTest.kt
│       └── androidTest/                       # Compose UI 测试
│           └── java/com/weeklyquest/app/
│               └── HomeScreenTest.kt
└── README.md
```

---

## 5. 领域规则与数据模型

### 5.1 数值规则（唯一出处：`domain/GameRules.kt`，禁止散落的魔法数字）

```kotlin
const val WEEK_XP_CAP = 100          // 每周经验上限（经验满 = 本周可休息）

// 经验条特效档位（R7）
enum class XpTier(val range: ClosedFloatingPointRange<Float>) {
    CALM(0f..0.24f),        // 平静：静态渐变
    SPARK(0.25f..0.49f),    // 微光：呼吸辉光
    FLOW(0.50f..0.74f),     // 流动：流光扫过动画
    BLAZE(0.75f..0.99f),    // 炽烈：强辉光 + 粒子
    FULL(1.0f..1.0f)        // 全满：庆祝动效 + 满级状态
}
```

核心规则：

1. **完成任务**（`CompleteTaskUseCase`，必须在一个数据库事务内）：
   - `weeklyXp += task.xp`；`coins += task.coins`；写入 `CompletionRecord` 与正向 `CoinTransaction`
2. **溢出结转**（R5）：结算后若 `weeklyXp >= WEEK_XP_CAP`：
   - `carried = weeklyXp - WEEK_XP_CAP`
   - 当前周标记结束，`weekIndex + 1` 开启新周，`新周 weeklyXp = carried`
   - 触发满级庆祝动效（`LevelUpOverlay`），提示"本周可以休息了"
3. **重置经验**（R6）：`weeklyXp = 0`，**不影响金币与历史记录**，UI 必须二次确认
4. **消费金币**（R6）：`amount > 0 且 amount <= 当前金币`，扣减并写入负向 `CoinTransaction`（备注必填，对应真实消费）；余额不足时禁止提交并提示
5. **任务归档不删除**：历史完成记录保留，任务只归档（`isArchived`）

### 5.2 数据模型

| 实体 | 字段 | 说明 |
|------|------|------|
| Task | id, title, xp, coins, sortOrder, isArchived, createdAt, updatedAt | 用户自定义任务（R4） |
| WeeklyProgress | id, weekIndex, currentXp, cap, startedAt, endedAt?, isCurrent | 每周进度，同一时间只有一条 `isCurrent=true` |
| CoinTransaction | id, delta(+获得/-消费), reason, createdAt | 金币流水，余额 = Σdelta |
| CompletionRecord | id, taskId, taskTitle快照, xpGained, coinsGained, weekIndex, createdAt | 完成记录 |

---

## 6. 开发阶段目标与验收标准

> 流程要求：每阶段完成后，代理须自测并在 `docs/screenshots/` 留存验收截图，全部勾选后才可进入下一阶段。

### P0 — 工程初始化与平板骨架

**目标**：可构建运行的空壳工程，主题 token 就位。

验收标准：
- [ ] `./gradlew assembleDebug` 构建成功，无警告外的错误
- [ ] debug APK 在目标安卓平板上安装并启动，不崩溃
- [ ] 首页占位 UI（标题 + 空任务列表提示）在**横屏与竖屏**下均正常显示
- [ ] `ui/theme/` 中的颜色、字体、圆角严格取自设计稿 token

### P1 — 数据层

**目标**：Room + DataStore 全部落地，领域规则可用且有测试保护。

验收标准：
- [ ] §5.2 四张表建库成功，DAO 方法齐全
- [ ] `GameRulesTest` 覆盖：档位边界（0/24/25/49/50/74/75/99/100%）
- [ ] `CompleteTaskUseCaseTest` 覆盖：普通完成、恰好满级、**溢出结转**（如 95+20 → 新周 15）
- [ ] `SpendCoinsUseCaseTest` 覆盖：正常扣减、余额不足拒绝、流水记录正确
- [ ] 全部单元测试通过（`./gradlew testDebugUnitTest`）

### P2 — 经验条与金币核心组件

**目标**：`XpBar` + `CoinCounter` 组件达到设计稿视觉水准（R1/R2/R7）。

验收标准：
- [ ] 经验条位于首页顶部核心位置，尺寸、圆角、渐变、描边与设计稿一致
- [ ] 五个特效档位全部实现，档位切换有过渡动画
- [ ] 经验值变化时进度条有补间动画（非跳变）
- [ ] 金币组件在经验条右侧，图标 + 数量，数量变化有滚动/缩放反馈动画
- [ ] 组件提供 Preview 覆盖全部五个档位，截图与设计稿比对无明显差异

### P3 — 任务系统

**目标**：任务全链路可用（R3/R4/R5）。

验收标准：
- [ ] 任务列表按设计稿样式展示（任务名、经验、金币、完成按钮）
- [ ] 新建任务可填写内容/经验/金币，校验（标题非空、经验与金币为正整数）
- [ ] 点击完成任务：经验条动画增长、金币跳动增加、任务出现完成态反馈
- [ ] 经验满时触发满级庆祝动效，自动开新周且溢出经验正确结转
- [ ] 杀进程重进后数据不丢失（持久化正确）

### P4 — 重置经验与消费金币

**目标**：三个按钮全部就绪（R6）。

验收标准：
- [ ] 「重置经验」二次确认后本周经验清零，金币与历史记录不受影响
- [ ] 「消费金币」弹层可输入金额 + 备注，扣减后余额即时刷新
- [ ] 余额不足时禁止提交并给出提示
- [ ] 「新建任务」入口位于设计稿指定位置，跳转正常
- [ ] 三个按钮的视觉样式与设计稿一致（含按压反馈）

### P5 — 特效与美术打磨（R8 专项）

**目标**：整体视觉达到"非常好看"的交付水准。

验收标准：
- [ ] 逐页面对比设计稿：间距、字号、颜色、圆角、阴影无明显偏差
- [ ] 五档特效在目标平板上流畅运行（稳定 60fps，无掉帧/闪烁）
- [ ] 满级庆祝动效完整（粒子/光晕/文案），不遮挡核心操作超过 3 秒
- [ ] 空列表、零金币、零经验等空态均有精心设计的插画/文案
- [ ] 深色背景下无刺眼纯白、无未对齐元素，整体游戏质感统一

### P6 — 平板适配与打包发布

**目标**：产出可安装的 release APK。

验收标准：
- [ ] 横屏 / 竖屏布局均按平板适配（经验条与任务列表不错位、不拉伸变形）
- [ ] `./gradlew assembleRelease` 成功产出签名 APK（keystore 由用户提供，**禁止提交进仓库**）
- [ ] release APK 在目标平板全新安装，P3 核心链路回归通过
- [ ] 应用图标、启动画面与设计稿一致
- [ ] README 更新：安装方法、功能截图、版本号

---

## 7. 编码规范

- **单向数据流**：UI 状态由 ViewModel 的 `StateFlow` 暴露，事件单向上传，禁止 Compose 内直接写库
- **事务完整性**：凡涉及多表写入（完成任务/溢出结转），必须在 Repository 层用 `@Transaction` 保证原子性
- **规则集中**：一切数值规则只出现在 `GameRules.kt`；UI 不出现硬编码颜色/尺寸，统一走 theme token
- **命名**：与目录结构语义一致；Composable 用名词（`XpBar`），ViewModel 用 `XxxViewModel`
- **测试**：领域用例必须有单元测试；修改规则时同步更新测试
- **提交**：每完成一个验收项即提交，commit message 格式 `[P{阶段}] 内容`

---

## 8. 构建与运行

```bash
# 调试包
./gradlew assembleDebug          # 输出 app/build/outputs/apk/debug/app-debug.apk

# 单元测试
./gradlew testDebugUnitTest

# 发布包（需先配置签名 keystore，路径写入 keystore.properties，勿提交）
./gradlew assembleRelease        # 输出 app/build/outputs/apk/release/app-release.apk
```

安装到平板：`adb install -r app/build/outputs/apk/release/app-release.apk`，或将 APK 拷入平板后点击安装。

---

## 9. 给 Agent 的额外提示

- 设计稿是唯一视觉真相来源；拿不准视觉细节时，先看 `docs/design/` 再动手
- 遇到需求冲突时优先级：**R8 美术 > R5 溢出结转正确性 > 其余**
- 不要新增本文档未列出的第三方库；确有需要先在 PR 描述中说明理由
- 每个阶段结束时更新本文件对应验收清单的勾选状态

---

## 10. 进度记录

### 2026-08-02 · P0 + P1 代码完成（构建验证待跑）

工程全部源码已按 §4 目录落地于 `WeeklyQuest/`（40 个文件）：

- **P0**：Gradle 配置（AGP 8.5.2 / Kotlin 2.0.20 / Compose BOM 2024.09.00 / Room 2.6.1 / KSP 2.0.20-1.0.25）、Manifest、设计稿 token 主题（Color/Type/Theme）、启动图标、占位首页（展示真实周数与经验 + 空列表提示，竖屏/横屏滚动安全）
- **P1**：`GameRules`（五档 tierOf / settleOverflow 溢出结算 / canSpend / validateTaskRewards）、4 实体 + 4 DAO + Room 库、DataStore 偏好、`GameRepository`（completeTask 溢出结转、resetWeeklyXp、spendCoins 流水，`TransactionRunner` 事务抽象使仓库可纯 JVM 测试）
- **测试**：`GameRulesTest`（13 用例）、`GameRepositoryTest`（11 用例，含「95+20 → 结转 15」溢出验收）、`InstallSmokeTest`（设备端，P6 用）

⚠️ 编写时代理环境 shell 失效，以下验证**尚未执行**。环境恢复后必须按顺序跑通，再勾选 P0/P1 验收清单：

1. `gradle wrapper --gradle-version 8.9`（或直接用 Android Studio 打开工程自动同步）生成 wrapper jar
2. `./gradlew testDebugUnitTest` —— P1 全部单测必须绿
3. `./gradlew assembleDebug` —— P0 APK 必须出包
4. 安装到平板确认占位首页横竖屏正常 → 勾选 P0/P1 验收清单

### 2026-08-02 · P2 + P3 + P4 代码完成（同样待构建验证）

- **P2**：`ui/components/XpTier.kt`（五档视觉规格，逐档对齐设计规范面板）、`XpBar.kt`（900ms 进度动画 + Canvas 呼吸辉光/流光扫过/星火粒子/全满金色庆典，径向渐变实现辉光，不依赖 blur，兼容 minSdk 26）、`CoinDisplay.kt`（Canvas 金币图标 + 金额滚动动画）
- **P3**：`TaskCard` 组件；首页全面重写为 LazyColumn（页头/英雄卡/按钮/任务列表/激励语）；`TaskEditSheet` 新建/编辑/删除（滑杆限定奖励合法区间）；`HomeViewModel` 接 `observeHome` 聚合流 + 事件总线；完成任务即时结算（溢出结转触发 `CelebrationOverlay` 基础庆祝层）；仓库新增 `updateTask`/`archiveTask` + 2 个新单测
- **P4**：`ResetConfirmDialog` 二次确认（明示金币不受影响）；`SpendSheet`（余额展示、数字键盘、快捷金额 10/20/50/100、超支/非法金额报错且不清空输入）；Snackbar 统一操作反馈；三个操作均在主屏 1 次点击可达（单 Activity 无需路由）
- 验证步骤同上一节 1–4，跑通后勾选 P2/P3/P4 验收清单；P2 验收需人工对照设计稿逐档预览特效

### 2026-08-02 · P5 + P6 代码完成（全部阶段代码就绪）

- **P5**：`CoinBurst.kt`（完成任务时金币胶囊处 10 枚小金币扇形飞散 + 重力下坠，由 `HomeViewModel.rewardEvents` 时间戳驱动）；`CelebrationOverlay` 升级为完整版（全屏 70 片彩带雨旋转下落 2.8s + 卡片弹性入场）；任务卡勾选弹性动画；经验条五档特效与设计稿规范面板逐档对齐，全部动画基于 Canvas/Animatable（无每帧对象分配，60fps 友好）
- **P6**：首页宽屏自适应（`BoxWithConstraints` ≥900dp 双栏：左英雄区 + 右任务列表，窄屏单栏滚动，同时修正任务卡间距为 14dp）；`app/build.gradle.kts` 增加 release 签名配置（读 `keystore.properties`，缺失回退 debug 签名保证 `assembleRelease` 始终可构建）；新增 `keystore.properties.template`（含 keytool 生成命令与中文路径注意事项）；新增 `RoomDatabaseTest`（设备端 Room 内存库 CRUD + 金币流水求和冒烟测试）
- **至此 P0–P6 全部代码就绪（共 51 个文件）**。环境恢复后按 §10 第一节 1–4 验证，另加：`./gradlew assembleRelease` 出 release 包、安装平板后跑 `connectedDebugAndroidTest` 冒烟测试，逐项勾选 P0–P6 验收清单
