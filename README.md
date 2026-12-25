# 校园实验室设备借用管理系统（JavaEE8 课程设计）

## 题目

校园实验室设备借用管理系统 —— 学生在线浏览实验室设备并提交借用申请（填写用途与预计归还时间），管理员维护设备台账、审批申请（附审批意见）、确认归还并跟踪逾期，提供按分类/按状态的借用统计。

## 技术栈（课程统一基线）

| 项 | 版本/说明 |
|---|---|
| Java EE | JavaEE8，`javax.servlet.*`（Servlet 4.0 + JSP 2.3 + JSTL 1.2），**不使用 jakarta.*** |
| 运行容器 | Tomcat 9.0.x |
| JDK | 11（编译目标 release=11） |
| 构建 | Maven 3.8+，war 打包，产物 lab-borrow.war |
| 数据库 | MySQL 8.x / 9.x（utf8mb4），库名 lab_borrow_db |

## 运行步骤（他机复现）

1. **环境**：安装 JDK 11、Maven 3.8+、MySQL 8+、Tomcat 9。
2. **建库**：按顺序执行仓库内脚本
   ```bash
   mysql -u root -p < db/schema.sql   # 建库建表 lab_borrow_db
   mysql -u root -p < db/data.sql     # 初始化演示数据
   ```
3. **配置连接**：复制 `src/main/resources/db.properties.example` 为同目录 `db.properties`，修改其中的 url/username/password。
   也可用环境变量覆盖：`DB_URL` / `DB_USER` / `DB_PASSWORD`。
4. **构建**：
   ```bash
   mvn clean package        # 产出 target/lab-borrow.war；单测 4 个全部通过
   ```
5. **部署**：将 `target/lab-borrow.war` 复制到 Tomcat 9 的 webapps（或用 Context 描述符指向解包目录），启动 Tomcat。
6. **验证**：浏览器打开 `http://localhost:8080/lab-borrow/status`，应输出：
   ```
   app: UP
   time: ...
   db: UP
   ```
7. **演示账号**（密码均为 123456）：
   - 管理员：`admin`
   - 学生：`student`
   - 也可在登录页自行注册学生账号。

## 演示主流程（10 分钟完整走查时间线）

> 本表是**完整功能走查版**时间线，用于上台前自测与讲解排练；现场答辩按考核大纲三段式（陈述 0:40–3:40 / 演示 3:40–6:00 / 质询 6:00–10:00）执行，逐段脚本见 [docs/答辩/答辩演示脚本与PPT大纲.md](docs/答辩/答辩演示脚本与PPT大纲.md)。

| 时间点 | 操作 | 讲解要点 |
|---|---|---|
| 0:00–1:00 | 打开 `/status` 自检，再切到架构说明书第 1 节分层图 | 一页流讲清项目背景与架构：`app: UP` / `db: UP` 证明环境就绪；说明 Servlet（控制）+ JSP（视图，全在 WEB-INF）+ DAO（SQL）三层与 AuthFilter 横切，强调 JavaEE8（`javax.*`）/Servlet 4.0 基线 |
| 1:00–3:00 | 学生端：`student/123456` 登录 → 设备浏览页分类选「电子仪器」→ 对「数字示波器」点"申请借用"，用途填"电子实训课波形观测作业"，归还时间选明天 → 提交 | 登录做 SHA-256 摘要比对，库中无明文密码；分类筛选走 PreparedStatement 参数绑定、下拉由 `SELECT DISTINCT category` 生成；提交时服务端五步校验（参数完整性/设备可借/用途/归还时间/重复申请），全部通过才写入 WAITING 记录 |
| 3:00–6:00 | 切管理员 `admin/123456` → `/admin/audits`（默认待审核）→ 填意见"同意，注意用电安全"点"通过" → 回设备列表看库存变化 | 通过 = `updateAudit(PASSED)` + 库存 -1（减到 0 自动置"已全部借出"），审批意见回填到学生端"我的申请"；可现场挑一条不填理由点"驳回"，演示"驳回时必须填写理由"（TC-25） |
| 6:00–7:30 | 学生端"我的申请"核对记录状态与审批意见 → 切回管理员在审批列表点"确认归还" → 设备列表库存 +1、状态回到"在库可借" | 归还 = `markFinished`（写实际归还时间）+ 库存 +1，LENT 恢复 IN_STOCK，形成"申请→审批→归还"闭环；状态中文全部来自实体 `getStatusText()`，页面不写映射字典 |
| 7:30–9:00 | 打开 `/admin/stats` | 三个核心看板（在库可借设备种类/待审核申请数/逾期未还记录）与两张聚合表（按分类：种类数+库存总量；按状态：五态计数）与库中 `GROUP BY` 结果一致；页面打开时会先刷新逾期状态再聚合 |
| 9:00–10:00 | 回到 `/admin/audits?view=late` 讲逾期标记 → 收尾 | 逾期不是定时任务：访问审批页、我的申请、统计页时由 `BorrowRecordDAO.markLate()` 惰性批量把"PASSED 且已过预计归还时间"的记录置为 LATE，幂等且无调度依赖（口径见需求说明书 2.3）；收尾主动交代已知局限（库存并发未加锁、SHA-256 无盐、双 SQL 未包事务）与改进项 |

## 目录说明

```
├── db/                      建库与初始化数据脚本（一键建库）
├── docs/
│   ├── 需求/需求规格说明书.md       边界、角色、用例、功能与非功能清单、验收标准
│   ├── 设计/架构设计说明书.md       分层、模块、部署、ADR、扩展性
│   ├── 设计/数据库设计说明书.md     ER、表结构、状态机、索引、一致性
│   ├── 设计/接口清单.md             全部端点的方法/参数/行为
│   ├── 过程/第1次反馈整改说明.md     评审反馈逐条整改对照
│   ├── 测试/                        测试用例集、测试报告、缺陷登记
│   └── 答辩/                        答辩演示脚本与 PPT 大纲（含预判问答、故障兜底）
├── src/main/java/com/lab/borrow
│   ├── entity/    UserAccount / EquipmentItem / BorrowRecord / StatItem
│   ├── dao/       三个 DAO（PreparedStatement，含统计聚合与分类筛选查询）
│   ├── filter/    AuthFilter（登录拦截 + 角色越权拦截）
│   ├── servlet/   10 个控制器（认证/学生端/管理端/统计/自检）
│   └── util/      DBUtil（配置外置+环境变量覆盖）、SecurityUtil（SHA-256）
├── src/main/webapp
│   ├── css/style.css                共享样式（绿色主题）
│   ├── WEB-INF/web.xml              Servlet 4.0 描述符
│   └── WEB-INF/views/               全部 JSP（外部不可直接访问）
├── src/test/java                    JUnit 单元测试
├── AI_LOG.md                        AI 协作留痕（合规声明与逐条记录）
└── README.md                        本文件
```

## 分支与标签

- 分支模型：`main` 可运行主干，`dev` 集成分支，`feature/*` 功能分支（经合并进入 dev）；
- 里程碑：`v0.1` 需求冻结 / `v0.2` 架构与数据库评审 / `v0.5` 中期版本 / `v1.0` 答辩版本。

## AI 工具使用声明

本项目为 **AI 辅助开发**（合规使用，L2 级须声明项均已留痕）：

- 使用工具：Trae IDE 内置 AI 助手（GLM 模型）；
- 使用范围：工程骨架与依赖配置、数据库脚本草案、分层架构方案比选、实体/DAO/Servlet/JSP 代码生成与迁移改造、测试用例与文档草稿撰写；
- 全部实质性协作已**逐条记录于 [AI_LOG.md](AI_LOG.md)**（时间、目的、提示要点、产出摘要、采纳与修改情况）；
- 人工工作：需求取舍与验收标准制定、代码逐文件审查与修正（例：修复 AI 初版 item-form.jsp 的重复字段缺陷）、构建部署与全部验证执行、缺陷定位与登记；
- 未使用 AI 整包生成后不做审查直接提交；所有提交内容本人可解释，核心调用链见架构说明书第 3 节。

## 提交信息规范

提交信息统一格式为 `类型(范围): 说明`。

| 类型 | 用途 |
|---|---|
| feat | 新增功能 |
| fix | 缺陷修复 |
| docs | 文档变更 |
| style | 格式/样式调整（不改逻辑） |
| refactor | 重构（行为不变） |
| test | 测试相关 |
| chore | 构建、依赖、脚本等杂项 |

说明部分的要求：

1. 必须写清"改了什么、为什么改"，一句话能还原变更意图；
2. 范围取模块、目录或功能名，如 `feat(auth)`、`fix(admin-items)`、`docs(design)`；
3. 禁止 `fix:bug`、`update`、`修改一下`、`test` 这类无法定位的模糊描述；
4. 一次提交只做一件事，文档与代码改动尽量分开提交。

示例：

```
feat(auth): 新增 AuthFilter 拦截 /student/* 与 /admin/*，未登录重定向登录页
fix(admin-items): 删除 item-form.jsp 重复的 category 控件，修复分类提交为空（DEF-01）
docs(design): 接口清单补充 M2 设备管理 action 参数明细与 M5 借用统计接口
```
