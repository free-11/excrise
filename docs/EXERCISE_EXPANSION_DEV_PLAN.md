# 动作库扩充与优化 —— 详细开发计划

> **已归档（2026-08-05）**：原前端落地基于微信小程序，客户端已改为 Android 原生应用；后端部分可继续参考，前端步骤需按 Android `feature/workout` 重新落地。
> 承接 `docs/EXERCISE_EXPANSION_PLAN.md`（需求分析与修改方案）| 规划日期：2026-08-04
> 目标：内置动作库 **45 → 104 个**，新增"小腿/前臂"部位，优化动作选择器查找效率。
> 预估工期：**3~4 天**（不含人工整理动作数据的时间）。

---

## 1. 目标与范围

### 1.1 本次做什么

| # | 目标 | 说明 |
|---|------|------|
| 1 | 扩充动作库 | 按方案文档第 4 节清单追加 59 个内置动作，总计 104 个 |
| 2 | 新增部位 | "小腿 / 前臂"成为独立 `muscle_group`，人体图可高亮 |
| 3 | 优化选择器 | 动作选择弹层支持「类别 tab + 肌群 tab」二级过滤 |
| 4 | 器械枚举 | equipment 注释补充"弹力带" |

### 1.2 本次不做（明确排除）

- wger / Exercises Dataset 1324 动作批量导入（二期，P3）
- 动作详情页、动作视频/动图、动作教学文案
- 自定义动作图片上传（已在阶段 2C-P0 计划中，与本任务无耦合）
- 后端 muscle_group 枚举校验改造（当前为自由文本，本次不动）

---

## 2. 任务分解与依赖关系

```
任务 A（后端数据层，P1）
 ├─ A1 schema.sql equipment 注释
 ├─ A2 data.sql 追加 59 个动作（INSERT + UPDATE 成对，幂等）
 └─ A3 种子脚本重放验证（H2/MySQL 各一次）

任务 B（前端部位映射，P1，A 之前或并行）
 ├─ B1 body-map.ts 拆分 小腿/前臂 + ALL_PARTS
 └─ B2 body-data.ts 核对前后身 path 覆盖（应无需改数据）

任务 C（前端选择器，P2，依赖 A 的数据形态）
 ├─ C1 workout.ts 数据模型 + applyFilter 增加肌群条件
 ├─ C2 workout.wxml 肌群 tab UI
 └─ C3 workout.wxss 样式

任务 D（联调验收）
 └─ D1 全链路验证 + 回归
```

**关键路径**：B → A → C → D（B 先做，A 的数据依赖新部位；C 依赖 A 返回的 muscleGroup 字段）。

---

## 3. 任务清单（逐项验收）

### 3.1 任务 A：后端数据层（预计 1.5~2 天）

#### A1 修改 `server/src/main/resources/db/schema.sql`

| 项 | 内容 |
|----|------|
| 改动 | `equipment` 字段 COMMENT 增加"弹力带"：`'器械：杠铃/哑铃/器械/自重/绳索/壶铃/弹力带/其他'` |
| 验收 | 无 CHECK 约束变更，存量数据不受影响；已部署库无需迁移 |

#### A2 追加 `server/src/main/resources/db/data.sql`

**写法要求**（与现有 5-199 行完全一致）：

```sql
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '站姿提踵', 'Standing Calf Raise', '力量', '小腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '站姿提踵' AND is_custom = 0);
UPDATE exercises SET muscle_group = '小腿', muscle_secondary = NULL WHERE name = '站姿提踵' AND is_custom = 0;
```

**59 个动作按 11 个区块追加**（清单以 `EXERCISE_EXPANSION_PLAN.md` 第 4 节为准）：

| 区块 | 数量 | 区块 | 数量 |
|------|------|------|------|
| 胸 | 5 | 核心 | 6 |
| 背 | 6 | 臀 | 3 |
| 肩 | 6 | 前臂 | 2 |
| 臂 | 6 | 功能性/全身 | 4 |
| 腿（含小腿 2 个） | 8 | 有氧 | 5 |
| | | 拉伸 | 8 |

> 合计 59 个。每个动作严格 2 条语句（INSERT + UPDATE），共 118 条 SQL。
> 建议分文件按区块提交（可拆 3~4 个 commit），便于 review 与回滚。

**验收标准**：
- [ ] `mvn` 启动时 H2 初始化无报错，`SELECT COUNT(*) FROM exercises WHERE is_custom=0` = 104
- [ ] 重复执行种子脚本不报错、不重复（幂等验证）
- [ ] 抽查新增动作的 `muscle_group` / `muscle_secondary` 与方案文档一致
- [ ] 自定义动作（`is_custom=1`）不受影响

#### A3 种子脚本重放验证

```bash
# H2 内存库验证（本地 dev profile）
mvn spring-boot:run
# MySQL 验证（若有本地实例）执行 schema.sql + data.sql 各两次
```

---

### 3.2 任务 B：前端部位映射（预计 0.5 天）

#### B1 修改 `miniprogram/utils/body-map.ts`

```ts
// FRONT_MAP / BACK_MAP：从"臂/腿"中拆分
臂: ['biceps', 'triceps'], 前臂: ['forearm'],
腿: ['quadriceps', 'adductors', 'tibialis'], 小腿: ['calves']
// ALL_PARTS
const ALL_PARTS = ['胸', '背', '腿', '肩', '臂', '核心', '臀', '小腿', '前臂']
```

#### B2 核对 `miniprogram/utils/body-data.ts`

- 确认 `BODY_FRONT` / `BODY_BACK` 均含 `calves`、`forearm` path（方案文档已确认存在，纯核对）
- 若 BACK 侧缺少某 path，需在 SVG 数据中补充（预计不需要）

**验收标准**：
- [ ] 人体图选择"小腿"→ 前/后身小腿区域均高亮
- [ ] 选择"前臂"→ 前/后身前臂区域均高亮
- [ ] 原有 7 个部位高亮行为无回归

---

### 3.3 任务 C：动作选择器肌群 tab（预计 1 天）

#### C1 `miniprogram/pages/workout/workout.ts`

```ts
// data 增加
pickerMuscle: '全部',
muscles: ['全部', '胸', '背', '腿', '肩', '臂', '核心', '臀', '小腿', '前臂'],
// applyFilter() 追加条件
const matchMuscle =
  this.data.pickerMuscle === '全部' ||
  e.muscleGroup === this.data.pickerMuscle ||
  (e.muscleSecondary || '').includes(this.data.pickerMuscle)
```

#### C2 `workout.wxml` 选择弹层

- 顶部保留类别 tab（全部/力量/有氧/拉伸）
- 选中"力量"时显示第二行肌群 tab（复用现有 tab 样式组件或新增 scroll-view 横向 tab）
- 切换类别时重置肌群为"全部"

#### C3 `workout.wxss`

- 肌群 tab 复用类别 tab 样式变量，保持视觉一致

**验收标准**：
- [ ] 类别=力量 时出现肌群 tab，其余类别不出现
- [ ] 选择"小腿"→ 仅显示主部位或次部位含"小腿"的动作（站姿/坐姿提踵、小腿拉伸）
- [ ] 关键词 + 类别 + 肌群三者可叠加过滤
- [ ] 空结果有"未找到匹配动作"空态提示

---

### 3.4 任务 D：联调与回归（预计 0.5 天）

| # | 验证项 | 方法 |
|---|--------|------|
| 1 | 新增动作可选、可录入组 | 训练页真实添加 3 个新动作录组 |
| 2 | 人体图新部位 | 统计页/动作详情验证小腿、前臂高亮 |
| 3 | 旧动作回归 | 卧推/深蹲/平板支撑 3 个旧动作正常 |
| 4 | 自定义动作不受影响 | 创建 1 个自定义动作，仍可筛选 |
| 5 | 种子幂等 | 二次执行 data.sql 无重复 |

---

## 4. 里程碑时间线

```
[Day 1]  B1+B2 人体图部位映射（0.5d）→ A1+A2 数据层追加（1.5d）
[Day 2]  A2 完成（59 动作 SQL 全部入库）→ A3 幂等验证
[Day 3]  C1 过滤逻辑 → C2+C3 肌群 tab UI
[Day 4]  D 联调回归 → 提测
```

**里程碑**：
- M1（Day 1 末）：数据层 + 部位映射完成，动作库 104 个，人体图支持 9 部位
- M2（Day 3 末）：选择器肌群 tab 可用
- M3（Day 4 末）：全部验收通过，可合入主分支

---

## 5. 验收总清单

- [ ] 内置动作数 45 → 104，无重复，幂等可重放
- [ ] 新增 9 个动作经人工抽查主/次肌群正确
- [ ] "小腿/前臂"为独立部位，人体图前后身高亮正确
- [ ] 选择器二级过滤（类别+肌群）可用，空态友好
- [ ] 旧功能（训练记录/计划/统计/自定义动作）零回归
- [ ] `mvn test` 全绿（如有新增测试）

---

## 6. 测试补充建议（可选）

- 后端：`ExerciseServiceTest` 增补 1 个用例——按 `muscle_group=小腿` 查询返回正确
- 前端：无单测框架，以联调清单 D 人工验证为准

---

## 7. 风险与注意

| 风险 | 应对 |
|------|------|
| 59 个动作的 muscle_secondary 人工填写易错 | 按方案文档表格逐条核对；提交前跑一次 SQL 抽查 |
| 已部署生产库无增量 SQL 机制 | 确认现有 `schema.sql`+`data.sql` 执行方式；若有独立迁移，改走增量脚本 |
| 肌群 tab 增加 UI 复杂度 | 若工期紧，可先只做 C1 逻辑 + 简单 tab，样式后续迭代 |
| body-data.ts 背面前臂 path 缺失（待核对） | B2 提前核对，缺失则补 SVG path（成本低） |

---

*本文档与 `docs/EXERCISE_EXPANSION_PLAN.md` 配套使用：前者定"改什么"，本文档定"怎么排期落地"。完成后再归档一份汇报至 `docs/reports/`。*
