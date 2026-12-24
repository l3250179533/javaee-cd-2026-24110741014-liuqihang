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

## 演示主流程（答辩脚本参考）

学生登录 → 设备浏览（按分类筛选）→ 申请借用（用途+预计归还时间）→ 退出并以管理员登录 → 借用审批（填意见，通过 → 库存-1）→ 确认归还（库存+1）→ 借用统计页查看聚合数据。

### 10 分钟答辩演示脚本（对齐考核大纲表6 时段）

| 时段 | 演示动作 |
|---|---|
| 0:40–3:40 陈述 | 打开本 README 与架构说明书：讲题目背景 → 三层架构图（第1节）→ 两个关键决策（ADR-2 密码摘要 / ADR-3 视图保护）及其代价 → AI 使用声明指向 AI_LOG.md |
| 3:40–6:00 演示 | 走通主流程一行到底；候选"评委指定操作"：TC-15（过期时间）、TC-17（重复申请）、TC-25（驳回必填理由）、TC-28（逾期自动标记） |
| 6:00–10:00 质询 | 备查材料：接口清单（调用链）、ADR-5（并发/事务应答）、缺陷登记（DEF-01/02 讲排查过程）、AI_LOG（合规留痕） |

## 目录说明

```
├── db/                      建库与初始化数据脚本（一键建库）
├── docs/
│   ├── 需求/需求规格说明书.md       边界、角色、用例、功能与非功能清单、验收标准
│   ├── 设计/架构设计说明书.md       分层、模块、部署、ADR、扩展性
│   ├── 设计/数据库设计说明书.md     ER、表结构、状态机、索引、一致性
│   ├── 设计/接口清单.md             全部端点的方法/参数/行为
│   └── 测试/                        测试用例集、测试报告、缺陷登记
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
