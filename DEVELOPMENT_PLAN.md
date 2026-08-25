# MyLife —— 详细开发计划

> **已归档（2026-08-05）**：本计划基于微信小程序路线，客户端已改为 Android 原生应用，服务端保留并移除微信登录（见 `docs/ANDROID_NATIVE_REWRITE_PLAN.md`）。本文档仅作历史记录。
> 基于 GitHub 开源项目调研后的全栈开发方案 | 2026-08-04

---

## 1. 项目概述

**定位**：一款健身训练记录微信小程序，帮助用户快速记录每次训练（动作/组数/重量/次数）、制定并执行多天训练计划（如推拉腿分化）、查看历史数据与身体变化趋势。

**为什么选小程序**：扫码即用零安装、一套代码免双端、微信生态审核快、健身属低频刚需场景、可复用微信支付闭环。

---

## 2. 开源项目调研总结

| 项目 | 技术栈 | 亮点 | 借鉴点 |
|------|--------|------|--------|
| wger | Django + PostgreSQL | 最老牌完整开源健身平台 | 领域模型划分（动作/计划/训练/身体数据）、REST API 版本化 |
| workout-cool | Next.js + Prisma + PG | ~5.5k star，2025 明星项目 | 动作库设计（视频/说明/肌群分类）、计划编排 |
| MyFitness | Kotlin + Firebase | 运动轨迹记录 | 运动数据模型、离线缓存 |
| free-fitness | Flutter | 训练做组、周期计划 | 周期化训练数据结构 |
| fitness 小程序 | 小程序原生+本地缓存 | 纯本地无后端、训练日自动轮转 | 本地缓存策略、轮转逻辑 |
| sanhuamao 健身小程序 | Taro+NestJS+MongoDB | 动作/记录/计划三页结构、canvas 肌肉可视化 | 小程序肌肉可视化（**不支持 SVG 必须用 canvas**）、自定义动作 |
| Exercises Dataset | JSON | **1324 个动作**，MIT 协议 | 动作库数据源直接导入 |

**核心学习结论**：
1. 领域模型：动作库 / 训练计划 / 训练记录 / 身体数据 四大域，行业通用。
2. 训练记录用「会话-组」两层：`Session`（一次训练）→ `Set`（每组重量+次数+RPE），gym 类应用标准模型。
3. 训练计划用「计划-天-动作」三层：`Plan` → `PlanDay` → 动作列表，完成后自动轮转下一训练日。
4. 动作库必须支持内置 + 用户自定义（自定义可传图）。
5. 1RM 估算用 Epley 公式：`1RM = w × (1 + r/30)`。

---

## 3. 功能规划

### V1.0 MVP（核心闭环）
- 微信登录（code2session）/ 游客模式
- 动作库：内置动作（按肌群分类）+ 自定义动作
- **训练记录核心流程**：开始训练 → 选动作 → 逐组录入（重量/次数/力竭）→ 保存
- 训练历史：按日期查看每次训练详情
- 训练计划：多训练日计划 + 自动轮转
- 统计看板：训练次数 / 总组数 / 总容量(吨位) / 训练时长

### V1.1 增强
- 体重记录 + 体重曲线
- 1RM 估算与力量进步曲线
- 肌肉可视化（canvas 高亮训练部位）
- 动作库扩充（导入 1324 动作数据）
- 训练中离线草稿、断网恢复后批量同步
- 数据导出（JSON/CSV）

### V2.0 进阶
- 经典训练模板（5×5、PHUL、PPL 一键套用）
- 打卡日历 / 训练提醒
- 训练海报分享
- 数据云同步多端

### V3.0 远期
- AI 动作指导（姿势识别）、AI 计划推荐、穿戴设备接入

---

## 4. 技术选型

| 方案 | 前端 | 后端 | 数据库 | 优点 | 缺点 | 年成本 |
|------|------|------|--------|------|------|--------|
| **A（推荐）** | 小程序原生 + TS | **Java (Spring Boot 3)** | MySQL 8 | 企业级成熟稳定、生态丰富、性能强、技术价值高 | 开发期比 Node 略重 | ¥120~1500 |
| A1（部署形态） | 小程序原生 + TS | Java (Spring Boot 3) | MySQL 8 | **微信云托管**部署：免备案、免域名、自动 HTTPS | 依赖腾讯生态 | ¥120~500 |
| B | 小程序原生 | 微信云开发 | 云数据库 | 零运维 | 仅支持 Node.js，**无法用 Java** | ¥0~240 |
| C | Taro (React) | Java (Spring Boot 3) | MySQL/MongoDB | 多端复用 | Taro 编译层问题 | ¥120~1500 |

### 推荐技术栈（Java 后端）

```
微信小程序（原生+TS）: WXML/WXSS/TS + mobx-miniprogram + ec-canvas(ECharts) + 本地缓存
        ↓ RESTful API (JWT) /api/v1/...
Java 后端 (Spring Boot 3 + JDK 17): Spring Security + MyBatis-Plus + springdoc-openapi
        ↓
MySQL 8 (主库) + Docker 镜像部署（微信云托管 / 自建服务器）
```

**Java 技术栈明细**
- 框架：Spring Boot 3.x（JDK 17+）
- 认证：Spring Security + JWT（jjwt）
- ORM：MyBatis-Plus（国内健身管理系统主流选择）
- 数据库：MySQL 8（本地开发可用 H2 内存库零配置）
- API 文档：springdoc-openapi（Swagger UI）
- 构建：Maven + JDK 17

### 部署上线成本分析（按年估算）

| 成本项 | 微信云托管（推荐起步） | 自建云服务器 |
|--------|----------------------|-------------|
| 服务器/容器 | 按量计费，个人项目约 ¥10~30/月 | 轻量 2C2G ¥60~100/月 |
| 域名 | 不需要（自带域名） | ¥60~100/年 |
| ICP 备案 | 不需要 | 个人备案需 1~2 周 |
| HTTPS | 自动 | 免费证书 |
| 数据库 | MySQL 托管/自建 | 自建(0) 或 RDS ¥100+/月 |
| 小程序注册 | 免费（个人主体） | 免费 |
| **年合计** | **约 ¥120~360** | **¥800~1500+** |

**成本结论**：
1. Java 后端**不必买服务器** —— 用微信云托管跑 Docker 镜像，免备案、免域名、自动 HTTPS，个人项目月成本几十元；
2. 用户量增长后再平滑迁移自建服务器或云厂商 RDS；
3. 若想连几十元都省，可先做「纯本地缓存版」跑通核心流程，再开云端同步。

---

## 5. 架构设计

### 后端模块（Spring Boot 包结构）
```
src/main/java/com/fitness/
├── FitnessApplication.java
├── config/          # Security / CORS / Swagger / 数据源配置
├── common/          # 统一响应、全局异常、分页工具
├── security/        # JWT 过滤器 + 认证入口
└── modules/
    ├── auth/        微信登录 + JWT
    ├── user/        用户资料
    ├── exercise/    内置动作库 + 自定义动作
    ├── session/     训练会话（开始/结束）
    ├── record/      组记录（重量/次数/RPE）
    ├── plan/        训练计划（计划-天-动作）
    ├── weight/      体重记录
    └── stats/       统计聚合（次数/组数/容量/曲线）
```

### 前端页面（小程序）
```
pages/
├── index/      首页：今日训练入口、快捷开始
├── workout/    训练中：动作列表、逐组录入、计时
├── history/    历史：按日期浏览记录
├── stats/      统计：ECharts（频次/容量/1RM 曲线）
├── plan/       计划：训练日列表、编辑、轮转
├── exercises/  动作库：分类浏览、自定义动作
└── profile/    我的：体重、导出、设置
components/  stores(mobx)  utils(请求/日期/1RM)  assets
```

### 核心流程
```
首页 → 开始训练 → 选计划/自由训练 → 添加动作 → 逐组录入(重量×次数) → 完成
    → 后端存 Session+Sets → 清本地草稿 → 首页展示 → 统计自动更新
离线：训练中断网 → 存本地 storage → 恢复后批量同步
```

---

## 6. 数据库设计

### ER 关系
```
users 1─N workout_plans 1─N plan_days 1─N plan_day_exercises
users 1─N workout_sessions 1─N workout_sets
users 1─N exercises(自定义,内置的user_id=NULL)
users 1─N weight_records
```

### 核心表

**users**
```sql
id BIGINT PK, openid VARCHAR(64) UNIQUE, nickname, avatar_url,
gender TINYINT, height_cm DECIMAL(5,1), target_goal VARCHAR(32),
created_at, updated_at
```

**exercises（动作库）**
```sql
id, name, name_en, category(力量/有氧/拉伸), muscle_group(胸/背/腿/肩/臂/核心),
equipment(杠铃/哑铃/器械/自重/绳索), description, image_url,
is_custom TINYINT, user_id BIGINT NULL, status(软删除), created_at
```

**workout_sessions（训练会话）**
```sql
id, user_id, plan_day_id NULL, started_at, ended_at,
duration_sec INT, note, status(0进行中/1完成), created_at
```

**workout_sets（训练组，核心明细）**
```sql
id, session_id, exercise_id, set_index INT, weight_kg DECIMAL(6,2),
reps INT, is_failure TINYINT, rpe DECIMAL(2,1), note, created_at
```

**workout_plans / plan_days / plan_day_exercises**
```sql
plans:      id, user_id, name, is_active, created_at
plan_days:  id, plan_id, day_index, name(如"推日")
plan_day_exercises: id, plan_day_id, exercise_id, sort_order,
                    target_sets INT(默认3), target_reps VARCHAR(16)(默认'8-12')
```

**weight_records**
```sql
id, user_id, weight_kg DECIMAL(5,2), recorded_at DATE, note
```

**索引**：`sets(session_id)`、`sessions(user_id,started_at)`、`exercises(category,muscle_group)`、`weights(user_id,recorded_at)`

---

## 7. API 设计（v1）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/v1/auth/wechat-login | 微信 code 换 JWT |
| GET | /api/v1/users/me | 用户资料 |
| GET | /api/v1/exercises?category=&muscle_group= | 动作库列表 |
| POST | /api/v1/exercises | 创建自定义动作 |
| POST | /api/v1/sessions | 开始训练 |
| PUT | /api/v1/sessions/:id | 结束训练 |
| POST | /api/v1/sessions/:id/sets | 追加一组 |
| DELETE | /api/v1/sets/:id | 删除一组 |
| GET | /api/v1/sessions?date=&page= | 训练历史（分页） |
| GET | /api/v1/sessions/:id | 训练详情 |
| POST | /api/v1/plans | 创建计划 |
| PUT | /api/v1/plans/:id | 更新计划 |
| POST | /api/v1/plans/:id/activate | 启用计划 |
| GET | /api/v1/plans/active | 当前计划+今日训练日 |
| POST | /api/v1/plans/:id/next-day | 轮转下一训练日 |
| POST | /api/v1/weights | 记录体重 |
| GET | /api/v1/weights?range= | 体重历史 |
| GET | /api/v1/stats/overview | 统计总览 |
| GET | /api/v1/stats/volume?range= | 容量趋势 |
| GET | /api/v1/stats/one-rm?exercise_id= | 1RM 曲线 |

统一响应：`{ code: 0, data: ..., message: "ok" }`

---

## 8. 开发计划与里程碑

### 阶段 0：环境准备（0.5~1 天）
注册小程序账号拿 AppID、装微信开发者工具/JDK17/Maven/IDEA、Spring Boot 3 脚手架（H2 本地库跑通）、小程序 TS 模板 + 请求封装 + mobx。
**产出**：前后端空项目跑通。

### 阶段 1：核心闭环（4~6 天）★
- 后端：微信登录(JWT) + 用户表（Spring Security）
- 后端：动作库 CRUD + 预置数据种子
- 后端：训练会话 API（开始/结束/追加组）
- 小程序：首页、训练页（选动作→逐组录入→完成）、历史页
**产出**：V1.0 核心闭环真机可跑。

### 阶段 2：计划 + 统计（3~4 天）
- 后端：训练计划三层 API、统计聚合 API
- 小程序：计划页（创建/编辑/轮转）、统计页（ECharts）、我的页
**产出**：V1.0 功能全部完成。

### 阶段 3：打磨与发布（3~4 天）
- 导入 1324 动作扩充库、1RM 计算、体重曲线
- 离线草稿 + 断网恢复、UX 细节（空态/加载/错误）
- 接口联调、边界用例、真机兼容测试
- 小程序提审 + 发布
**产出**：V1.0 上线。

### 阶段 4（V1.1+，视反馈迭代）
肌肉可视化(canvas)、经典模板(5×5/PHUL/PPL)、数据导出、训练海报。

**总工期：MVP 约 2 周，含增强 3~4 周。**

---

## 9. 风险与注意事项

| 风险 | 应对 |
|------|------|
| 小程序审核被拒 | 类目选「工具-健康管理」，提前做好隐私协议与授权说明 |
| 个人主体无支付权限 | 初期不做付费，或转企业主体 |
| 数据误删/丢失 | 软删除 + 定期备份 + 客户端离线草稿 |
| 1324 条动作数据量大 | 分页懒加载 + 肌群索引 |
| 表结构变更 | TypeORM migration 管理 |
| 服务器成本 | MVP 部署到微信云托管（月几十元），量大了再迁自建服务器 |

---

## 10. 下一步行动清单

1. **技术选型已定**：Java (Spring Boot 3) + MySQL 8 + 小程序原生前端，部署先用微信云托管控制成本
2. 注册小程序账号拿 AppID（个人主体即可）
3. 确认功能优先级：是否保留 V1.1 的体重/1RM/肌肉可视化进 MVP
4. 立即开始阶段 0：搭建 Spring Boot 脚手架 + 小程序骨架
# Deprecated: this historical plan describes the former WeChat mini program.
# The active implementation plan is docs/ANDROID_NATIVE_REWRITE_PLAN.md.
