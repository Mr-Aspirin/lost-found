# Lost Found

校园失物线索墙系统，采用前后端分离与 Spring Cloud 微服务架构，面向校园失物寻找、拾获登记、线索协作、订阅提醒和审核管理等场景。

系统支持用户发布“我丢了”“我捡到了”“我看到了”“我知道线索”四类线索信息，并通过审核、订阅匹配和站内通知形成完整业务闭环。

## 功能特性

- 用户注册、登录、JWT 鉴权
- 个人资料维护：修改昵称、修改密码
- 线索发布、分页查询、搜索、详情、点赞
- 我的线索管理
- 管理员审核通过与驳回
- 订阅关键词、地点、分类
- 线索发布后自动匹配订阅
- 站内通知、未读统计、单条已读、全部已读
- Eureka 注册发现
- Spring Cloud Config 配置中心
- Spring Boot Admin 服务监控
- OpenAPI 接口文档

## 系统模块

- 用户模块：注册、登录、当前用户信息、昵称修改、密码修改
- 线索模块：线索发布、线索墙分页、搜索筛选、详情查看、点赞互动、我的线索
- 审核模块：待审核线索处理、敏感词校验、审核记录管理
- 订阅模块：关键词、地点、分类订阅与匹配记录查看
- 通知模块：审核结果通知、订阅匹配通知、未读统计、已读处理
- 网关与鉴权模块：统一入口、JWT 校验、请求转发、跨域处理
- 注册与配置模块：Eureka 服务发现、Config 配置中心
- 运维监控模块：Spring Boot Admin 服务监控、OpenAPI 接口文档、Zipkin 链路追踪

## 技术栈

### 后端

- `Java 17`
- `Spring Boot 3.2.12`
- `Spring Cloud 2023.0.5`
- `Spring Cloud Gateway`
- `Eureka`
- `Spring Cloud Config`
- `OpenFeign`
- `MyBatis-Plus`
- `MySQL 8`
- `RabbitMQ`
- `JWT`
- `Springdoc OpenAPI`
- `Spring Boot Admin`
- `Micrometer Tracing`

### 前端

- `Vue 3`
- `Vite`
- `Vue Router`
- `Pinia`
- `Axios`
- `Element Plus`

## 项目结构

```text
D:\Projects\lost-found
├── lost-found-parent   后端 Maven 多模块工程
├── lost-found-web      前端 Vue 3 工程
├── databases.sql       数据库建库脚本
├── init.sql            完整初始化与演示数据脚本
└── README.md
```

## 后端服务

```text
eureka-server
config-server
gateway-service
user-service
clue-service
audit-service
subscription-service
notification-service
admin-server
```

## 端口说明

| 服务 | 端口 |
|---|---|
| `eureka-server` | `8761` |
| `config-server` | `8888` |
| `admin-server` | `9090` |
| `gateway-service` | `8080` |
| `user-service` | `9006` |
| `clue-service` | `9002` |
| `audit-service` | `9003` |
| `subscription-service` | `9004` |
| `notification-service` | `9005` |
| `Vite dev server` | `5173` |
| `MySQL` | `3307` |
| `RabbitMQ` | `5672` |
| `RabbitMQ 管理台` | `15672` |
| `Zipkin` | `9411` |

## 数据库与中间件

本项目依赖以下中间件容器：

- `lost-found-mysql`
- `lost-found-rabbitmq`
- `lost-found-zipkin`

启动已有容器：

```powershell
docker start lost-found-mysql lost-found-rabbitmq lost-found-zipkin
```

首次创建容器：

```powershell
docker run -d --name lost-found-mysql -p 3307:3306 -e MYSQL_ROOT_PASSWORD=123456 -e TZ=Asia/Shanghai mysql:8.0
docker run -d --name lost-found-rabbitmq -p 5672:5672 -p 15672:15672 -e RABBITMQ_DEFAULT_USER=guest -e RABBITMQ_DEFAULT_PASS=guest rabbitmq:3.13-management
docker run -d --name lost-found-zipkin -p 9411:9411 openzipkin/zipkin
```

## 数据初始化

### 1. 仅创建业务库

```powershell
Get-Content -Raw D:\Projects\lost-found\databases.sql | docker exec -i lost-found-mysql mysql -uroot -p123456
```

### 2. 重置并初始化完整演示数据

```powershell
Get-Content -Raw D:\Projects\lost-found\init.sql | docker exec -i lost-found-mysql mysql -uroot -p123456
```

`init.sql` 可重复执行，会完成：

- 建库
- 建表
- 清理旧数据
- 插入演示数据

### 演示账号

以下账号密码统一为 `123456`：

- `admin01`
- `admin02`
- `student01`
- `student02`
- `student03`
- `student04`
- `student05`
- `student06`

## 启动顺序

建议按以下顺序启动：

1. `eureka-server`
2. `config-server`
3. `admin-server`
4. `gateway-service`
5. `user-service`
6. `clue-service`
7. `audit-service`
8. `subscription-service`
9. `notification-service`
10. `lost-found-web`

## 后端启动

构建：

```powershell
cd D:\Projects\lost-found\lost-found-parent
mvn clean package
```

分别启动：

```powershell
java -jar D:\Projects\lost-found\lost-found-parent\eureka-server\target\eureka-server-1.0.0-SNAPSHOT.jar
java -jar D:\Projects\lost-found\lost-found-parent\config-server\target\config-server-1.0.0-SNAPSHOT.jar
java -jar D:\Projects\lost-found\lost-found-parent\admin-server\target\admin-server-1.0.0-SNAPSHOT.jar
java -jar D:\Projects\lost-found\lost-found-parent\gateway-service\target\gateway-service-1.0.0-SNAPSHOT.jar
java -jar D:\Projects\lost-found\lost-found-parent\user-service\target\user-service-1.0.0-SNAPSHOT.jar
java -jar D:\Projects\lost-found\lost-found-parent\clue-service\target\clue-service-1.0.0-SNAPSHOT.jar
java -jar D:\Projects\lost-found\lost-found-parent\audit-service\target\audit-service-1.0.0-SNAPSHOT.jar
java -jar D:\Projects\lost-found\lost-found-parent\subscription-service\target\subscription-service-1.0.0-SNAPSHOT.jar
java -jar D:\Projects\lost-found\lost-found-parent\notification-service\target\notification-service-1.0.0-SNAPSHOT.jar
```

## 前端启动

```powershell
cd D:\Projects\lost-found\lost-found-web
npm install
npm run dev -- --host 0.0.0.0
```

本地开发代理：

```text
/api -> http://localhost:8080
```

## 核心访问地址

- Eureka：[http://localhost:8761](http://localhost:8761)
- Config Server 示例：[http://localhost:8888/gateway-service/dev](http://localhost:8888/gateway-service/dev)
- Spring Boot Admin：[http://localhost:9090](http://localhost:9090)
- Gateway 自检：[http://localhost:8080/api/_gateway/ping](http://localhost:8080/api/_gateway/ping)
- Gateway Swagger：[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- User Swagger：[http://localhost:9006/swagger-ui.html](http://localhost:9006/swagger-ui.html)
- Clue Swagger：[http://localhost:9002/swagger-ui.html](http://localhost:9002/swagger-ui.html)
- Audit Swagger：[http://localhost:9003/swagger-ui.html](http://localhost:9003/swagger-ui.html)
- Subscription Swagger：[http://localhost:9004/swagger-ui.html](http://localhost:9004/swagger-ui.html)
- Notification Swagger：[http://localhost:9005/swagger-ui.html](http://localhost:9005/swagger-ui.html)
- Zipkin：[http://localhost:9411](http://localhost:9411)
- Frontend：[http://localhost:5173](http://localhost:5173)

## 主要接口

### 用户服务

- `POST /users/register`
- `POST /users/login`
- `GET /users/me`
- `GET /users/{id}`
- `PATCH /users/me/nickname`
- `PATCH /users/me/password`

### 线索服务

- `POST /clues`
- `GET /clues`
- `GET /clues/{id}`
- `GET /clues/{id}/raw`
- `GET /clues/search`
- `GET /clues/mine`
- `POST /clues/{id}/like`
- `PUT /clues/{id}/status`

### 审核服务

- `GET /audits/pending`
- `POST /audits/{clueId}/approve`
- `POST /audits/{clueId}/reject`
- `GET /audits/records`

### 订阅服务

- `POST /subscriptions`
- `GET /subscriptions/mine`
- `DELETE /subscriptions/{id}`
- `GET /subscriptions/matches`

### 通知服务

- `GET /notifications`
- `GET /notifications/unread-count`
- `PUT /notifications/{id}/read`
- `PUT /notifications/read-all`

## 验证命令

### 后端健康检查

```powershell
curl http://localhost:8080/api/_gateway/ping
curl http://localhost:9006/actuator/health
curl http://localhost:9002/actuator/health
curl http://localhost:9003/actuator/health
curl http://localhost:9004/actuator/health
curl http://localhost:9005/actuator/health
```

### 前端构建

```powershell
cd D:\Projects\lost-found\lost-found-web
npm run build
```

### 后端构建

```powershell
cd D:\Projects\lost-found\lost-found-parent
mvn -DskipTests package
```

## 说明

- `gateway-service` 已允许匿名只读访问公开线索接口
- `user-service` 已固定使用 `9006`
- 链路追踪直接对接 Docker 中的 Zipkin 容器
- 管理端监控采用 Eureka 自动发现模式
