# 校园“失物线索墙”系统前后端方案

## 一、项目定位

校园“失物线索墙”系统面向校园失物寻找场景，不仅提供传统的失物招领功能，还允许用户发布“线索”。

用户可以发布以下类型的信息：

- 我丢了某个物品
- 我捡到了某个物品
- 我在某个地点看到过某个物品
- 我知道某个物品的相关线索

系统支持用户订阅关键词，例如“校园卡”“钥匙”“耳机”“图书馆”等。当新的线索审核通过后，订阅服务会自动匹配相关用户，并通过站内通知提醒他们。

## 二、系统核心功能

| 功能 | 说明 |
|---|---|
| 用户注册登录 | 学生或管理员登录系统 |
| 发布线索 | 用户发布丢失、捡到、看到过的线索 |
| 查看线索墙 | 分页查看已发布线索 |
| 搜索线索 | 按关键词、地点、分类搜索 |
| 审核线索 | 管理员审核线索是否通过 |
| 订阅关键词 | 用户订阅物品、地点或关键词 |
| 自动匹配订阅 | 新线索发布后匹配相关订阅用户 |
| 站内通知 | 向用户发送匹配提醒或审核结果 |
| 点赞/举报 | 用户对线索进行简单互动和反馈 |

## 三、后端微服务方案

### 1. 微服务拆分

系统采用 6 个业务微服务：

```text
gateway-service
user-service
clue-service
audit-service
subscription-service
notification-service
```

同时包含基础设施服务：

```text
eureka-server
config-server
admin-server
zipkin-server
```

### 2. 后端模块结构

```text
lost-found-parent
├── pom.xml
├── eureka-server
├── config-server
├── gateway-service
├── user-service
├── clue-service
├── audit-service
├── subscription-service
├── notification-service
├── admin-server
└── zipkin-server
```

配置仓库放在 `lost-found-parent/config-repo` 目录中，由 `config-server` 统一读取：

```text
lost-found-parent
└── config-repo
    ├── application-dev.yml
    ├── gateway-service-dev.yml
    ├── user-service-dev.yml
    ├── clue-service-dev.yml
    ├── audit-service-dev.yml
    ├── subscription-service-dev.yml
    └── notification-service-dev.yml
```

### 3. 各微服务职责

| 微服务 | 主要职责 |
|---|---|
| `gateway-service` | 系统统一入口，负责路由转发、JWT 鉴权、跨域处理、限流 |
| `user-service` | 用户注册、登录、用户信息、角色管理 |
| `clue-service` | 线索发布、线索墙展示、线索搜索、线索详情、点赞、举报、线索状态维护 |
| `audit-service` | 线索审核、敏感词检测、审核记录、审核结果处理 |
| `subscription-service` | 关键词订阅、地点订阅、订阅管理、新线索匹配 |
| `notification-service` | 站内通知、未读通知、通知已读、审核结果提醒 |

### 4. 功能归属

| 功能 | 所属服务 |
|---|---|
| 用户注册 | `user-service` |
| 用户登录 | `user-service` |
| JWT 校验 | `gateway-service` |
| 发布线索 | `clue-service` |
| 查看线索墙 | `clue-service` |
| 搜索线索 | `clue-service` |
| 查看线索详情 | `clue-service` |
| 点赞线索 | `clue-service` |
| 举报线索 | `clue-service` |
| 审核线索 | `audit-service` |
| 敏感词检测 | `audit-service` |
| 审核记录 | `audit-service` |
| 订阅关键词 | `subscription-service` |
| 查看我的订阅 | `subscription-service` |
| 取消订阅 | `subscription-service` |
| 匹配新线索 | `subscription-service` |
| 创建通知 | `notification-service` |
| 查看通知 | `notification-service` |
| 标记已读 | `notification-service` |

### 5. 后端技术栈

| 分类 | 技术选型 | 作用 |
|---|---|---|
| 基础框架 | Spring Boot 3.2.12 | 构建每个独立微服务 |
| 微服务框架 | Spring Cloud 2023.0.5 | 提供微服务治理能力 |
| 注册发现 | Eureka | 服务注册与发现 |
| 配置中心 | Spring Cloud Config | 集中管理各微服务配置 |
| 配置刷新 | Spring Cloud Bus | 配置变更后通过消息总线统一刷新 |
| API 网关 | Spring Cloud Gateway | 统一入口、路由、鉴权、限流 |
| 服务调用 | Spring Cloud OpenFeign | 声明式远程调用 |
| 负载均衡 | Spring Cloud LoadBalancer | 多实例服务调用时自动负载均衡 |
| 熔断降级 | Resilience4j | 服务异常时熔断、限流、重试、降级 |
| 链路追踪 | Micrometer Tracing + Zipkin | 记录请求调用链，方便排错 |
| ORM 框架 | MyBatis-Plus | 简化 CRUD、分页、条件查询 |
| 数据库 | MySQL | 使用一个 MySQL 实例，多业务库分别存储用户、线索、订阅、通知、审核记录等数据 |
| 消息队列 | RabbitMQ | 业务异步消息和 Spring Cloud Bus 配置刷新消息 |
| 用户认证 | JWT | 登录认证与身份识别 |
| 接口文档 | Springdoc OpenAPI 2.x | 生成 Swagger 接口文档 |
| 服务监控 | Spring Boot Actuator | 暴露健康检查和运行指标 |
| 可视化监控 | Spring Boot Admin 3.x | 集中查看微服务运行状态 |
| 构建工具 | Maven 多模块 | 统一管理项目模块和依赖 |

### 6. 开发环境与中间件准备

本项目在 Windows 本机开发，当前 Docker Desktop 中尚未创建项目容器，首次开发前需要先执行本节的 `docker run` 命令创建并启动 MySQL、RabbitMQ、Zipkin。

#### 本机基础环境

| 环境 | 当前配置 | 用途 |
|---|---|---|
| JDK | Java 17.0.14 LTS | 后端 Spring Boot 3.2.12 |
| Maven | 已安装 | 后端 Maven 多模块构建 |
| Node.js | 22.0.0 | 前端 Vue 3 + Vite |
| Docker Desktop | 29.4.3 | 运行 MySQL、RabbitMQ、Zipkin |
| Git | 2.45.1.windows.1 | 版本管理、上传 GitHub |
| Nginx | Windows stable 版 | 最终托管前端静态资源 |

#### Docker 中间件

| 组件 | 容器名 | 宿主机地址 | 说明 |
|---|---|---|---|
| MySQL | `lost-found-mysql` | `localhost:3307` | 不挂载数据卷，删除容器后数据随容器删除 |
| RabbitMQ | `lost-found-rabbitmq` | `localhost:5672` | 业务消息和 Spring Cloud Bus 配置刷新消息 |
| RabbitMQ 管理页 | `lost-found-rabbitmq` | `http://localhost:15672` | 账号 `guest`，密码 `guest` |
| Zipkin | `lost-found-zipkin` | `http://localhost:9411` | 分布式链路追踪 |

#### 首次创建并启动容器

MySQL：

```powershell
docker run -d --name lost-found-mysql -p 3307:3306 -e MYSQL_ROOT_PASSWORD=123456 -e TZ=Asia/Shanghai mysql:8.0
```

RabbitMQ：

```powershell
docker run -d --name lost-found-rabbitmq -p 5672:5672 -p 15672:15672 -e RABBITMQ_DEFAULT_USER=guest -e RABBITMQ_DEFAULT_PASS=guest rabbitmq:3.13-management
```

Zipkin：

```powershell
docker run -d --name lost-found-zipkin -p 9411:9411 openzipkin/zipkin
```

查看容器运行状态：

```powershell
docker ps
```

#### 后续启动已有容器

容器已经创建后，后续开发只需要执行：

```powershell
docker start lost-found-mysql lost-found-rabbitmq lost-found-zipkin
```

#### 重置 MySQL 容器

MySQL 容器不挂载数据卷，因此删除容器会同时删除容器内数据库数据。需要重置数据库时执行：

```powershell
docker stop lost-found-mysql
docker rm lost-found-mysql
docker run -d --name lost-found-mysql -p 3307:3306 -e MYSQL_ROOT_PASSWORD=123456 -e TZ=Asia/Shanghai mysql:8.0
```

#### 创建业务数据库

进入 MySQL 容器：

```powershell
docker exec -it lost-found-mysql mysql -uroot -p123456
```

创建数据库：

```sql
CREATE DATABASE lost_found_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE lost_found_clue DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE lost_found_audit DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE lost_found_subscription DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE lost_found_notification DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

后端统一 MySQL 连接参数：

```text
host: localhost
port: 3307
username: root
password: 123456
```

RabbitMQ 连接参数：

```text
host: localhost
port: 5672
username: guest
password: guest
```

Zipkin 地址：

```text
http://localhost:9411
```

#### 项目端口规划

| 服务 | 端口 |
|---|---|
| `eureka-server` | `8761` |
| `config-server` | `8888` |
| `gateway-service` | `8080` |
| `admin-server` | `9090` |
| `user-service` | `9001` |
| `clue-service` | `9002` |
| `audit-service` | `9003` |
| `subscription-service` | `9004` |
| `notification-service` | `9005` |
| Vue Vite | `5173` |
| Nginx | `80` |

### 7. 核心业务流程

#### 用户发布线索流程

```text
用户
  ↓
gateway-service 校验 JWT
  ↓
clue-service 保存线索，状态为 PENDING
  ↓
RabbitMQ 发送 ClueCreated 消息
  ↓
audit-service 生成审核任务
```

#### 管理员审核流程

```text
管理员
  ↓
gateway-service 校验 JWT 和管理员身份
  ↓
audit-service 审核线索
  ↓
audit-service 调用 clue-service 更新线索状态
  ↓
notification-service 创建审核结果通知
```

#### 审核通过后的订阅匹配流程

```text
线索审核通过
  ↓
clue-service 更新状态为 PUBLISHED
  ↓
RabbitMQ 发送 CluePublished 消息
  ↓
subscription-service 消费消息
  ↓
匹配用户订阅关键词
  ↓
notification-service 创建站内通知
```

#### 配置刷新流程

```text
开发者修改 config-repo 中的配置
  ↓
config-server 读取最新配置
  ↓
调用 config-server 的 /actuator/busrefresh
  ↓
Spring Cloud Bus 发送刷新事件到 RabbitMQ
  ↓
各微服务收到刷新事件
  ↓
刷新带有 @RefreshScope 的配置 Bean
```

### 8. 数据库与数据表设计

系统使用一个 MySQL 实例，按照微服务边界划分多个业务库：

```text
lost_found_user
lost_found_clue
lost_found_audit
lost_found_subscription
lost_found_notification
```

| 服务 | 数据表 |
|---|---|
| `user-service` | `lost_found_user.user`、`lost_found_user.user_role` |
| `clue-service` | `lost_found_clue.clue`、`lost_found_clue.clue_like`、`lost_found_clue.clue_report` |
| `audit-service` | `lost_found_audit.audit_record`、`lost_found_audit.sensitive_word` |
| `subscription-service` | `lost_found_subscription.subscription`、`lost_found_subscription.subscription_match_record` |
| `notification-service` | `lost_found_notification.notification` |

### 9. 线索状态设计

```text
PENDING     待审核
PUBLISHED   已发布
REJECTED    已驳回
RESOLVED    已找回
EXPIRED     已失效
```

### 10. 后端接口设计

#### 用户服务

```text
POST /users/register
POST /users/login
GET  /users/me
GET  /users/{id}
```

#### 线索服务

```text
POST /clues
GET  /clues
GET  /clues/{id}
GET  /clues/search
GET  /clues/mine
POST /clues/{id}/like
POST /clues/{id}/report
PUT  /clues/{id}/status
```

#### 审核服务

```text
GET  /audits/pending
POST /audits/{clueId}/approve
POST /audits/{clueId}/reject
GET  /audits/records
```

#### 订阅服务

```text
POST   /subscriptions
GET    /subscriptions/mine
DELETE /subscriptions/{id}
GET    /subscriptions/matches
```

#### 通知服务

```text
GET /notifications
GET /notifications/unread-count
PUT /notifications/{id}/read
PUT /notifications/read-all
```

### 11. 启动顺序

```text
1. 创建或启动 Docker 容器：lost-found-mysql、lost-found-rabbitmq、lost-found-zipkin
2. 在 MySQL 中创建业务数据库
3. eureka-server
4. config-server
5. admin-server
6. gateway-service
7. user-service
8. clue-service
9. audit-service
10. subscription-service
11. notification-service
```

## 四、前端方案

### 1. 前端技术栈

| 技术 | 作用 |
|---|---|
| Vue 3 | 前端主体框架 |
| Vite | 前端构建工具，启动快、配置简单 |
| Vue Router | 页面路由管理 |
| Pinia | 全局状态管理，例如用户信息、token |
| Axios | 调用后端 Gateway 接口 |
| Element Plus | UI 组件库，快速完成表单、表格、弹窗 |
| localStorage | 保存 JWT token |
| Nginx | 最终展示和部署时托管前端静态资源 |

前端技术栈确定为：

```text
Vue 3 + Vite + Vue Router + Pinia + Axios + Element Plus
```

### 2. 前端页面设计

| 页面 | 主要功能 | 对应后端服务 |
|---|---|---|
| 登录页 | 用户登录，保存 JWT | `user-service` |
| 注册页 | 用户注册 | `user-service` |
| 线索墙首页 | 展示线索列表、分页、搜索、筛选 | `clue-service` |
| 发布线索页 | 填写并提交线索，提交后进入待审核状态 | `clue-service` |
| 线索详情页 | 查看详情、点赞、举报、标记已找回 | `clue-service` |
| 我的订阅页 | 添加、查看、删除关键词或地点订阅 | `subscription-service` |
| 消息通知页 | 查看通知、未读数、标记已读 | `notification-service` |
| 个人中心页 | 查看个人信息、我发布的线索、退出登录 | `user-service`、`clue-service` |
| 管理员审核页 | 查看待审核线索、审核通过、审核驳回 | `audit-service` |

### 3. 前端路由设计

```text
/login                 登录
/register              注册
/                      线索墙首页
/clues/:id             线索详情
/publish               发布线索
/subscriptions         我的订阅
/notifications         消息通知
/profile               个人中心
/admin/audits          管理员审核
```

### 4. 前端项目结构

```text
lost-found-web
├── src
│   ├── api
│   │   ├── user.js
│   │   ├── clue.js
│   │   ├── audit.js
│   │   ├── subscription.js
│   │   └── notification.js
│   ├── router
│   │   └── index.js
│   ├── stores
│   │   └── user.js
│   ├── views
│   │   ├── Login.vue
│   │   ├── Register.vue
│   │   ├── ClueWall.vue
│   │   ├── ClueDetail.vue
│   │   ├── PublishClue.vue
│   │   ├── Subscription.vue
│   │   ├── Notification.vue
│   │   ├── Profile.vue
│   │   └── AdminAudit.vue
│   ├── components
│   │   ├── ClueCard.vue
│   │   ├── SearchBar.vue
│   │   └── AppHeader.vue
│   ├── utils
│   │   └── request.js
│   ├── App.vue
│   └── main.js
├── package.json
└── vite.config.js
```

### 5. 前后端交互方式

前端不直接访问各个微服务，而是统一访问网关：

```text
Vue 前端
  ↓
gateway-service
  ↓
user-service / clue-service / audit-service / subscription-service / notification-service
```

系统统一通过 `gateway-service` 访问后端接口，网关端口固定为 `8080`，接口统一使用 `/api` 前缀：

```text
http://localhost:8080/api/users/login
http://localhost:8080/api/clues
http://localhost:8080/api/subscriptions/mine
http://localhost:8080/api/notifications
```

Axios 请求拦截器统一携带 JWT：

```text
Authorization: Bearer <token>
```

### 6. 前端功能重点

#### 线索墙首页

展示已发布线索，支持：

- 分页查询
- 关键词搜索
- 地点筛选
- 物品分类筛选
- 按发布时间排序

#### 发布线索页

用户填写：

- 线索标题
- 线索类型：我丢了、我捡到了、我看到了、我知道线索
- 物品分类
- 地点
- 描述
- 标签

提交后状态为：

```text
PENDING 待审核
```

#### 我的订阅页

用户订阅范围确定为：

- 关键词
- 地点
- 物品分类

系统后续根据新发布线索自动匹配订阅。

#### 管理员审核页

管理员功能确定为：

- 查看待审核线索
- 审核通过
- 审核驳回
- 管理敏感词
- 查看审核记录

## 五、系统创新点

1. 线索协作模式：不只发布失物和招领信息，还支持“看到过”“知道线索”等弱线索。
2. 关键词订阅机制：用户可以订阅物品、地点或关键词，避免反复手动搜索。
3. 自动匹配提醒：新线索审核通过后，系统异步匹配订阅并发送站内通知。
4. 审核服务独立拆分：审核逻辑从线索服务中拆出，包含审核记录和敏感词检测。
5. 异步事件驱动：使用 RabbitMQ 解耦线索发布、审核、订阅匹配和通知。
6. 配置中心与消息总线：使用 Spring Cloud Config 和 Spring Cloud Bus 实现集中配置与批量刷新。
7. 现代微服务治理：使用 Gateway、Eureka、OpenFeign、LoadBalancer、Resilience4j、Zipkin、Admin 等组件体现完整微服务架构。

## 六、最终方案

后端采用：

```text
Spring Boot 3.2.12
Spring Cloud 2023.0.5
Eureka
Spring Cloud Config
Spring Cloud Bus
Spring Cloud Gateway
Spring Cloud OpenFeign
Spring Cloud LoadBalancer
Resilience4j
Micrometer Tracing + Zipkin
MyBatis-Plus
MySQL
RabbitMQ
JWT
Springdoc OpenAPI 2.x
Spring Boot Actuator
Spring Boot Admin 3.x
Maven 多模块
```

前端采用：

```text
Vue 3
Vite
Vue Router
Pinia
Axios
Element Plus
```

整体采用：

```text
前端 Vue 单页应用
  ↓
Spring Cloud Gateway
  ↓
6 个业务微服务
  ↓
MySQL + RabbitMQ
```

该方案功能规模适中，微服务拆分清晰，技术组件完整，适合作为微服务课程设计项目。
