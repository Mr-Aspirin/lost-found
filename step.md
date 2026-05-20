# 校园“失物线索墙”系统 Codex 开发步骤拆分

本文将 `plan.md` 中的总体方案，拆分为适合 Codex 分阶段执行的开发步骤。

拆分原则：

- 每一步范围尽量单一，避免一次同时改太多模块
- 每一步都有明确产出，便于直接给 Codex 下指令
- 优先先打通基础设施，再做核心业务，再接前端联调
- 每一步都尽量具备“可运行、可验证、可继续追加”的特点

---

## 一、推荐开发顺序

建议按下面顺序推进：

1. 初始化后端多模块工程
2. 搭建注册中心、配置中心、网关
3. 搭建用户服务并完成登录鉴权
4. 搭建线索服务并完成发布与查询
5. 搭建审核服务并串起审核流程
6. 接入 RabbitMQ 事件流
7. 搭建订阅服务并实现自动匹配
8. 搭建通知服务并实现站内通知
9. 完善网关鉴权、统一异常、文档与监控
10. 初始化前端工程
11. 完成前端核心页面与接口联调
12. 进行联调测试、补文档、整理交付

---

## 二、适合直接交给 Codex 的步骤清单

---

### 步骤 1：初始化后端 Maven 多模块骨架

目标：
创建 `lost-found-parent` 后端父工程，搭好所有模块目录和基础 `pom.xml`。

建议直接给 Codex 的任务：

```text
请在 D:\Projects\lost-found\lost-found-parent 下初始化 Maven 多模块工程，创建父 pom，并创建以下子模块：
eureka-server、config-server、gateway-service、user-service、clue-service、audit-service、subscription-service、notification-service、admin-server、zipkin-server。
要求先保证目录结构和父子模块关系正确，可以 mvn clean install 通过。
```

预期产出：

- 父工程 `pom.xml`
- 所有子模块目录
- 每个子模块基础 `pom.xml`
- 可正常执行 Maven 构建

完成标准：

- `mvn clean install` 不报模块结构错误
- 所有模块都被父工程识别

---

### 步骤 2：统一父 pom 依赖和版本管理

目标：
把 Spring Boot、Spring Cloud、公共依赖、Java 版本、插件管理统一到父工程。

建议直接给 Codex 的任务：

```text
请完善 lost-found-parent 父 pom，统一配置 Java 17、Spring Boot 3.2.12、Spring Cloud 2023.0.5，并补充后续微服务会用到的 dependencyManagement 和 pluginManagement。要求子模块后续可以直接继承使用。
```

预期产出：

- 父 `pom.xml` 中的版本管理
- 编译插件、打包插件配置
- 公共依赖约定

完成标准：

- 子模块无需重复写大部分版本号
- 项目可正常编译

---

### 步骤 3：搭建注册中心 `eureka-server`

目标：
先让服务注册发现跑起来。

建议直接给 Codex 的任务：

```text
请实现 eureka-server，包含启动类、application.yml 和最小可运行配置，端口使用 8761，并确保启动后可以访问注册中心首页。
```

预期产出：

- 启动类
- 配置文件
- 可运行的 Eureka Server

完成标准：

- 本地启动成功
- 浏览器可访问 `http://localhost:8761`

---

### 步骤 4：搭建配置中心 `config-server`

目标：
把集中配置能力搭起来，并读取 `config-repo`。

建议直接给 Codex 的任务：

```text
请实现 config-server，端口 8888，使用本地文件方式读取 lost-found-parent/config-repo 目录中的配置，并接入 Eureka 注册。
同时创建 config-repo 基础配置文件：application-dev.yml、gateway-service-dev.yml、user-service-dev.yml、clue-service-dev.yml、audit-service-dev.yml、subscription-service-dev.yml、notification-service-dev.yml。
```

预期产出：

- `config-server` 可运行
- `config-repo` 目录和基础配置文件

完成标准：

- 可访问配置接口
- 各服务后续可以从配置中心取配置

---

### 步骤 5：搭建网关 `gateway-service` 基础路由

目标：
先实现统一入口和基础路由转发，不急着一步做完全部安全逻辑。

建议直接给 Codex 的任务：

```text
请实现 gateway-service，端口 8080，接入 Eureka 和 Config Server，先完成基础路由、统一 /api 前缀转发、跨域配置和健康检查。暂时先不做完整 JWT 鉴权，只保留后续扩展结构。
```

预期产出：

- 网关启动类
- 路由配置
- CORS 配置
- 基础过滤器结构

完成标准：

- 网关可启动
- 能通过 `/api/...` 转发到后端服务

---

### 步骤 6：搭建 `user-service` 基础能力

目标：
先把用户服务做成后续所有业务的认证入口。

建议直接给 Codex 的任务：

```text
请实现 user-service，包含用户表和用户角色表设计、注册、登录、查询当前用户信息接口。技术栈使用 Spring Boot + MyBatis-Plus + MySQL + JWT。先完成最小闭环：注册、登录、/users/me。
```

预期产出：

- `user`、`user_role` 表结构
- 实体、Mapper、Service、Controller
- JWT 生成工具

完成标准：

- 注册成功可入库
- 登录成功返回 token
- 携带 token 可访问 `/users/me`

---

### 步骤 7：补齐网关 JWT 鉴权

目标：
在用户服务可登录后，再把网关鉴权真正接上。

建议直接给 Codex 的任务：

```text
请在 gateway-service 中实现 JWT 鉴权过滤器，对匿名开放登录和注册接口，对其他业务接口校验 token，并将用户信息传递给下游服务。要求预留管理员角色校验扩展点。
```

预期产出：

- JWT 校验过滤器
- 白名单配置
- 用户上下文透传机制

完成标准：

- 未登录访问受保护接口被拦截
- 登录后可正常访问业务接口

---

### 步骤 8：实现 `clue-service` 的线索发布与查询

目标：
优先做项目的核心业务主链路。

建议直接给 Codex 的任务：

```text
请实现 clue-service，包含 clue、clue_like、clue_report 三张表，以及以下接口：
POST /clues
GET /clues
GET /clues/{id}
GET /clues/search
GET /clues/mine
要求新发布线索默认状态为 PENDING，并支持分页查询和基础搜索。
```

预期产出：

- 线索相关表结构
- 发布、列表、详情、我的线索、搜索接口
- 分页和查询条件封装

完成标准：

- 用户可发布线索
- 可分页查看线索
- 可按关键词或地点搜索

---

### 步骤 9：实现 `clue-service` 的点赞、举报、状态更新

目标：
把线索服务剩余核心接口补齐。

建议直接给 Codex 的任务：

```text
请继续完善 clue-service，补充 POST /clues/{id}/like、POST /clues/{id}/report、PUT /clues/{id}/status 接口，并处理重复点赞、举报内容记录、状态合法流转等基础规则。
```

预期产出：

- 点赞逻辑
- 举报逻辑
- 状态流转逻辑

完成标准：

- 点赞与举报能入库
- 线索状态更新受规则约束

---

### 步骤 10：实现 `audit-service` 审核流程

目标：
把 `PENDING -> PUBLISHED / REJECTED` 的审核链路跑通。

建议直接给 Codex 的任务：

```text
请实现 audit-service，包含 audit_record、sensitive_word 表及以下接口：
GET /audits/pending
POST /audits/{clueId}/approve
POST /audits/{clueId}/reject
GET /audits/records
要求审核时记录审核结果，并通过服务调用通知 clue-service 更新线索状态。
```

预期产出：

- 审核记录表
- 敏感词表基础结构
- 审核接口
- 调用 clue-service 更新状态的逻辑

完成标准：

- 能查看待审核线索
- 能审核通过/驳回
- 审核记录可查询

---

### 步骤 11：接入 RabbitMQ，打通线索事件

目标：
从同步直调逐步过渡到事件驱动。

建议直接给 Codex 的任务：

```text
请为 clue-service 和 audit-service 接入 RabbitMQ，实现线索创建后发送 ClueCreated 事件、线索审核通过后发送 CluePublished 事件，并补充消息实体、交换机、队列和消费者配置。
```

预期产出：

- RabbitMQ 配置类
- 事件消息对象
- 生产者与消费者

完成标准：

- 发布线索后能产生创建事件
- 审核通过后能产生发布事件

---

### 步骤 12：实现 `subscription-service`

目标：
完成订阅和订阅匹配核心能力。

建议直接给 Codex 的任务：

```text
请实现 subscription-service，包含 subscription、subscription_match_record 两张表，以及以下接口：
POST /subscriptions
GET /subscriptions/mine
DELETE /subscriptions/{id}
GET /subscriptions/matches
并消费 CluePublished 事件，根据关键词、地点、分类匹配订阅记录。
```

预期产出：

- 订阅表和匹配记录表
- 订阅管理接口
- 事件消费和匹配逻辑

完成标准：

- 用户可新增、查看、删除订阅
- 新线索发布后可匹配订阅用户

---

### 步骤 13：实现 `notification-service`

目标：
完成通知闭环，让审核结果和订阅匹配真正反馈到用户。

建议直接给 Codex 的任务：

```text
请实现 notification-service，包含 notification 表及以下接口：
GET /notifications
GET /notifications/unread-count
PUT /notifications/{id}/read
PUT /notifications/read-all
并支持接收审核结果通知和订阅匹配通知的创建请求。
```

预期产出：

- 通知表
- 通知查询和已读接口
- 创建通知的内部服务逻辑

完成标准：

- 用户可查看通知列表
- 可查看未读数量
- 可标记单条和全部已读

---

### 步骤 14：串联审核通知和订阅通知

目标：
把业务闭环彻底打通。

建议直接给 Codex 的任务：

```text
请联调 audit-service、subscription-service、notification-service：审核通过或驳回后创建审核结果通知；订阅服务匹配到用户后批量创建站内通知。要求补充必要的 Feign 调用或消息通知逻辑，并保证失败时有基础日志。
```

预期产出：

- 审核通知链路
- 匹配通知链路
- 基础异常和日志处理

完成标准：

- 审核结果能通知到用户
- 匹配结果能通知到订阅用户

---

### 步骤 15：补齐公共基础能力

目标：
把项目从“能跑”提升到“像一个完整课程设计项目”。

建议直接给 Codex 的任务：

```text
请为各后端服务补充统一异常处理、统一返回体、接口参数校验、OpenAPI 文档、Actuator 健康检查，并接入 Spring Boot Admin 和 Zipkin 所需配置。
```

预期产出：

- 公共返回结构
- 全局异常处理
- 参数校验
- Swagger/OpenAPI
- Actuator、Admin、Zipkin 配置

完成标准：

- 服务接口风格统一
- 文档可访问
- 基础监控可用

---

### 步骤 16：初始化前端 `lost-found-web`

目标：
先搭前端壳子，不急着一次写完所有页面。

建议直接给 Codex 的任务：

```text
请在 D:\Projects\lost-found\lost-found-web 下初始化 Vue 3 + Vite 项目，并接入 Vue Router、Pinia、Axios、Element Plus，创建基础目录结构：api、router、stores、views、components、utils。
```

预期产出：

- 前端初始化工程
- 路由、状态管理、请求工具基础结构

完成标准：

- `npm install` 成功
- `npm run dev` 可启动

---

### 步骤 17：实现登录、注册、路由守卫

目标：
先打通前端认证主链路。

建议直接给 Codex 的任务：

```text
请实现前端登录页、注册页、用户状态管理和路由守卫，对接 user-service 的注册登录接口，使用 localStorage 保存 token，并在 Axios 拦截器中自动携带 Authorization 请求头。
```

预期产出：

- `Login.vue`
- `Register.vue`
- `stores/user.js`
- `utils/request.js`
- 路由守卫

完成标准：

- 可完成注册登录
- 刷新页面后仍能保留登录状态

---

### 步骤 18：实现线索墙与线索详情页

目标：
先完成前端最核心浏览体验。

建议直接给 Codex 的任务：

```text
请实现线索墙首页和线索详情页，对接 clue-service，支持分页、关键词搜索、地点筛选、查看详情，并拆分基础组件如 ClueCard、SearchBar、AppHeader。
```

预期产出：

- `ClueWall.vue`
- `ClueDetail.vue`
- 公共组件
- 线索接口封装

完成标准：

- 首页能正常展示线索
- 能进入详情页查看内容

---

### 步骤 19：实现发布线索、我的订阅、通知页

目标：
完成普通用户核心使用路径。

建议直接给 Codex 的任务：

```text
请实现 PublishClue.vue、Subscription.vue、Notification.vue，并分别对接发布线索、订阅管理、通知查看相关接口。要求基础表单校验完整，交互能覆盖新增、查看、删除、已读等操作。
```

预期产出：

- 发布页
- 订阅页
- 通知页
- 对应 API 封装

完成标准：

- 用户可完整使用发布、订阅、查看通知功能

---

### 步骤 20：实现个人中心和管理员审核页

目标：
把前端角色化功能补齐。

建议直接给 Codex 的任务：

```text
请实现个人中心页和管理员审核页，对接我发布的线索、用户信息、待审核列表、审核通过、审核驳回等接口，并按普通用户/管理员角色控制页面入口。
```

预期产出：

- `Profile.vue`
- `AdminAudit.vue`
- 角色路由控制

完成标准：

- 普通用户可查看个人信息和我的线索
- 管理员可完成审核操作

---

### 步骤 21：后端联调与前端联调修复

目标：
集中处理前后端联调中的真实问题。

建议直接给 Codex 的任务：

```text
请对当前前后端项目进行联调检查，重点排查网关转发、JWT、跨域、分页参数、返回结构、状态字段、时间格式、前端页面报错等问题，并直接修复能定位到的问题。
```

预期产出：

- 联调问题修复
- 接口与前端字段对齐

完成标准：

- 核心页面可实际操作
- 核心主流程能走通

---

### 步骤 22：补测试、启动说明和交付文档

目标：
让项目具备答辩、演示、提交代码的完整度。

建议直接给 Codex 的任务：

```text
请为项目补充 README、数据库初始化 SQL、启动顺序说明、接口说明、关键业务流程说明，并尽量补充核心服务的基础测试或最小验证方法。
```

预期产出：

- `README.md`
- 初始化 SQL
- 启动文档
- 测试说明

完成标准：

- 新人按文档可完成环境启动
- 项目具备演示和提交条件

---

## 三、最推荐的实际执行批次

如果你准备一段一段让 Codex 开发，最推荐按这 6 批走：

### 第 1 批：项目基础搭建

- 步骤 1
- 步骤 2
- 步骤 3
- 步骤 4
- 步骤 5

### 第 2 批：认证与核心线索能力

- 步骤 6
- 步骤 7
- 步骤 8
- 步骤 9

### 第 3 批：审核与事件流

- 步骤 10
- 步骤 11

### 第 4 批：订阅与通知闭环

- 步骤 12
- 步骤 13
- 步骤 14

### 第 5 批：前端核心页面

- 步骤 16
- 步骤 17
- 步骤 18
- 步骤 19
- 步骤 20

### 第 6 批：完善与交付

- 步骤 15
- 步骤 21
- 步骤 22

---

## 四、给 Codex 下任务时的建议

- 一次只下一个步骤或一个批次，不要把 20 多步一次性丢给 Codex
- 每一步都要求“直接改代码，不只给方案”
- 每一步都要求“完成后说明改了哪些文件、如何启动、如何验证”
- 涉及数据库时，要求同时输出 SQL 或初始化脚本
- 涉及联调时，要求同时修复前后端字段不一致问题

推荐指令模板：

```text
请按 D:\Projects\lost-found\step.md 中的“步骤 X”直接实现代码。
要求：
1. 直接修改项目，不要只输出方案
2. 完成后说明修改了哪些文件
3. 说明启动方式和验证方式
4. 如果涉及数据库，请补充 SQL
5. 如果发现上一步遗留问题，一并修复
```

---

## 五、当前最适合先做的第一步

如果你现在就要开始开发，建议先从这里开始：

```text
请按 D:\Projects\lost-found\step.md 中的“步骤 1：初始化后端 Maven 多模块骨架”开始直接实现。
```

如果你愿意，我下一步可以继续直接帮你把 `plan.md` 也同步精简成“课程设计版”或者“实际开发执行版”两种格式中的一种。
