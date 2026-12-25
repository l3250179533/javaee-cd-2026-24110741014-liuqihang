# AI_LOG.md —— AI 协作留痕

> 本文件按《考核大纲》第七章与《设计方案》表9 的 L2 级要求，逐条记录实质性 AI 协作。
> 记录要素：时间、工具、目的、提示要点、产出摘要、采纳与修改情况。
> 工具统一为：**Trae（IDE 内置 AI 助手，GLM 模型）**，下表简写 Trae/AI。

| # | 时间 | 目的 | 提示要点 | 产出摘要 | 采纳与修改 |
|---|---|---|---|---|---|
| 1 | 2026-12-24 | 明确课程设计合规边界 | 我提供了《考核大纲/设计方案/评分要点》三份文档，要求按一人一题规则复用此前实验项目主题但不得雷同，并遵守 JavaEE8/javax.* 基线 | AI 输出复用-改造策略：保留业务主题，更换包名/表名/字段/状态值/技术细节，并新增统计功能；标注 AI_LOG、需求文档、架构与数据库文档为必备件 | 全部采纳；本人决策：仓库名年份 2026、README 不写抽题编号 |
| 2 | 2026-12-24 | 工程骨架与依赖 | 要求基于 maven-archetype-webapp 重写 pom：javax.servlet-api 4.0.1(provided)、jsp-api 2.3.3、jstl 1.2、mysql-connector-j 8.4.0、junit 4.13.2、release=11、finalName=lab-borrow | AI 产出完整 pom.xml | 采纳原样 |
| 3 | 2026-12-24 | 数据库脚本设计 | 指定库名 lab_borrow_db、三表改名 sys_user/equipment_item/borrow_record，新增 category/location/purpose/audit_comment 字段，密码 SHA-256 存储并给出 data.sql 初始数据 | AI 产出 db/schema.sql + db/data.sql（含索引与外键） | 采纳；数据内容与状态示例为人工指定 |
| 4 | 2026-12-24 | 架构方案比选（ADR 素材） | 要求对比"原生 Servlet+JSP vs Spring Boot vs Struts"并给出书面前置依据 | AI 产出选型对比与放弃理由，构成 ADR-1 底稿 | 采纳；ADR 文字结构由本人按课程模板改写 |
| 5 | 2026-12-24 | 实体/DAO/工具层实现 | 指定实体字段与状态常量（IN_STOCK/LENT/FIXING、WAITING/PASSED/DENIED/FINISHED/LATE），要求 PreparedStatement、通用查询回调、分类筛选、统计聚合、重复申请校验 | AI 产出 5 实体 + 3 DAO + DBUtil + SecurityUtil | 采纳；SecurityUtilTest 由 AI 补充（UT-01 校验脚本摘要一致性），本人确认 |
| 6 | 2026-12-24 | 认证授权模块 | 要求 SHA-256 登录、AuthFilter 双重拦截（未登录/角色互斥）、视图置于 /WEB-INF、注册校验（格式/长度/一致性/唯一） | AI 产出 AuthFilter + 4 Servlet + web.xml 4.0 + 登录注册页 + 共享 CSS | 采纳；绿色主题样式细节人工调整 |
| 7 | 2026-12-24 | 学生端模块 | 要求分类筛选下拉自动生成、申请表单（用途必填≤200字、归还时间未来且≤30天）、重复申请拒绝 | AI 产出 3 Servlet + 3 视图 | 采纳原样 |
| 8 | 2026-12-24 | 管理端模块 | 要求台账 CRUD（校验+回填）、审批通过/驳回（意见回填、驳回理由必填）、归还确认（库存联动 LENT↔IN_STOCK）、变更操作一律 POST | AI 产出 2 Servlet + 3 视图 | AI 初版 item-form.jsp 存在**重复 category 控件缺陷**（DEF-01），本人复查发现并删除空 select；其余采纳 |
| 9 | 2026-12-24 | 统计模块（新增功能） | 要求看板（在库种类/待审核/逾期）+ 按分类聚合 + 按状态聚合 | AI 产出 StatsServlet + stats.jsp | 采纳原样 |
| 10 | 2026-12-24 | 构建与部署验证 | 本人要求给出 JDK11 构建命令、建库验证、Tomcat 独立实例部署与冒烟测试步骤 | AI 给出命令序列并代执行：构建 SUCCESS、4/4 单测通过、status 返回 UP、登录/越权拦截/统计页实测通过 | 全部执行结果由本人确认截图留档 |
| 11 | 2026-12-24 | 文档套件撰写 | 以真实代码与真实测试结果为依据，产出需求规格说明书、架构+数据库+接口、测试用例/报告/缺陷登记、README、AI_LOG | AI 产出 9 个文档 | 采纳；测试报告中"已执行条目"严格对应本轮真实执行结果，其余标注待回归 |
| 12 | 2026-12-24 | Git 过程组织 | 要求 feature 分支+dev 合并留痕、里程碑标签建议（v0.1/v0.2/v0.5/v1.0）、提交信息按"类型(范围): 说明" | AI 给出分支/合并/打标签命令并代执行 | 采纳 |

### 记录 6 补充说明：认证授权模块

- **提示词要点**：要求用 `@WebFilter` 注解实现一个认证授权过滤器，同时覆盖 `/student/*` 与 `/admin/*`；未登录一律重定向到 `/auth/login`；已登录但角色不匹配时不得放行，须重定向到本人身份的首页；登录密码用 JDK 自带 `MessageDigest` 做 SHA-256 摘要后与库中 `password_hash` 比对；所有 JSP 放进 `/WEB-INF/views/` 只允许经 Servlet forward 访问；注册校验账号格式、长度、两次密码一致性与账号唯一性。
- **AI 初版产出要点**：`AuthFilter` 从 `HttpSession` 取 `currentUser`，为空即 `sendRedirect` 到 `/auth/login`；非空时按请求 URI 前缀判断 `"/admin/"`、`"/student/"` 并读取 `UserAccount.isAdmin()` 做角色判定，不符则重定向到对应首页，其余情况 `chain.doFilter` 放行；`LoginServlet` 用 `SecurityUtil.sha256Hex` 摘要比对，成功后按 `isAdmin()` 分流 `/admin/items` 或 `/student/items`；配套 `RegisterServlet`、`LogoutServlet`、`web.xml`（Servlet 4.0）与登录/注册页。
- **采纳情况**：整体结构采纳（过滤器 + 4 个认证相关 Servlet + WEB-INF 视图方案），未更换技术路线。
- **人工修改点**：① AI 初版只做了"未登录拦截"，未写角色互斥分支，本人补上"学生访问 `/admin/*` 回 `/student/items`、管理员访问 `/student/*` 回 `/admin/items`"两段；② 过滤器映射范围初版含 `/*`，会导致登录页自身也被拦截而形成循环重定向，本人收窄为 `{"/student/*", "/admin/*"}`，并改用 `req.getSession(false)` 避免为匿名请求创建会话；③ 登录失败提示统一为"账号或密码不正确"（不区分账号不存在与密码错误），并只把账号回填到表单；④ 绿色主题等样式细节人工调整。
- **验证方式**：部署后实测三条路径并截图留档——未登录直接访问 `/admin/items` → 302 到 `/auth/login`（TC-06）；学生登录后访问 `/admin/items` → 302 到 `/student/items`（TC-07）；管理员登录后访问 `/student/items` → 302 到 `/admin/items`。另验证 `/WEB-INF/views/` 下 JSP 无法直接请求（TC-08/A12）。

## 未采纳或待改进的 AI 建议

| 建议 | 处置 |
|---|---|
| 使用 bcrypt 加盐替代 SHA-256（强度更高） | 未采纳：课程环境保持零第三方依赖的 JDK 自带实现；已在 ADR-2 与测试报告风险节登记为已知局限与改进项 |
| 引入数据库事务包裹"审批+库存联动"双 SQL | 未采纳：保持调用链简单可解释；在 ADR-5 与测试报告登记为改进项（答辩应答素材） |
| 伪造历史提交时间以模拟周分布 | **拒绝**：违反《考核大纲》"伪造提交时序"一票否决条款，全部提交使用真实时间戳 |

## 合规自查

- AI 使用级别：L2（架构方案/需求拆解/核心代码生成），已逐条留痕 ✔
- README 已声明工具与范围 ✔
- 全部 AI 产出经本人审查、修改或验证后提交 ✔
- 未使用 AI 代写答辩问答脚本，未伪造运行结果/测试数据 ✔
