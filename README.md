# CloudMall

CloudMall 是一个基于 Spring Cloud 微服务架构的商城后端系统。

项目围绕用户、商品、订单三个核心领域进行服务拆分，通过 Nacos、Spring Cloud Gateway、OpenFeign 完成服务治理与通信，结合 Redis、RabbitMQ、MySQL 构建缓存、消息和数据持久化能力，并提供 Docker Compose 容器化一键部署方案。

> 当前版本：`v0.11` · Java 17 · Spring Boot 3 · Spring Cloud · Docker Compose

## 项目简介

CloudMall 采用 Maven 多模块组织方式，展示一个商城后端从单一工程骨架演进为微服务系统的完整过程。项目强调清晰的服务边界、稳定的服务间契约和可独立部署的运行单元，适合作为微服务架构实践、技术方案验证和面试项目展示。

项目当前具备以下工程能力：

- **微服务架构：** 用户、商品、订单按业务领域独立开发、部署和扩容。
- **服务治理：** 使用 Nacos 注册服务实例，通过服务名完成动态发现。
- **分布式组件：** 使用 Redis 缓存商品详情，使用 RabbitMQ 处理订单异步事件。
- **统一入口：** Gateway 负责路由转发、JWT 校验和可信用户身份传递。
- **服务通信：** 订单服务通过 OpenFeign 与 LoadBalancer 调用用户、商品服务。
- **容器化部署：** Docker Compose 编排应用服务和全部基础设施。

## 核心功能

- 微服务领域拆分与独立数据库设计
- Nacos 服务注册与发现
- Spring Cloud Gateway 统一 API 入口
- OpenFeign 声明式服务调用
- JWT 登录认证与网关统一鉴权
- Redis Cache-Aside 商品详情缓存
- RabbitMQ 订单创建异步消息
- MySQL 用户、商品、订单数据持久化
- Docker Compose 一键构建与启动
- Maven 多模块构建及自动化测试

## 技术栈

| 分类 | 技术 | 用途 |
| --- | --- | --- |
| 开发语言 | Java 17 | 服务端开发语言 |
| 基础框架 | Spring Boot 3 | 应用构建与自动配置 |
| 微服务框架 | Spring Cloud | 微服务基础能力与组件协作 |
| API 网关 | Spring Cloud Gateway | 统一入口、动态路由、JWT 鉴权 |
| 服务治理 | Nacos | 服务注册与发现 |
| 服务调用 | OpenFeign、Spring Cloud LoadBalancer | 声明式 HTTP 调用与客户端负载均衡 |
| 数据存储 | MySQL、MyBatis-Plus | 业务数据持久化与数据访问 |
| 缓存 | Redis、Spring Data Redis | 商品详情 Cache-Aside 缓存 |
| 消息队列 | RabbitMQ、Spring AMQP | 订单创建异步事件 |
| 身份认证 | JWT、JJWT、BCrypt | 登录认证、Token 签发与校验 |
| 工程构建 | Maven | 多模块依赖与构建管理 |
| 容器编排 | Docker、Docker Compose | 镜像构建与一键部署 |

## 项目架构

```mermaid
flowchart TB
    Client[用户请求] --> Gateway[cloud-gateway<br/>统一入口 / 路由 / JWT 鉴权]

    Gateway --> User[user-service<br/>用户服务]
    Gateway --> Product[product-service<br/>商品服务]
    Gateway --> Order[order-service<br/>订单服务]

    Order -. OpenFeign .-> User
    Order -. OpenFeign .-> Product

    Gateway -. 注册与发现 .-> Nacos[(Nacos)]
    User -. 注册与发现 .-> Nacos
    Product -. 注册与发现 .-> Nacos
    Order -. 注册与发现 .-> Nacos

    User --> UserDB[(MySQL<br/>cloud_mall_user)]
    Product --> ProductDB[(MySQL<br/>cloudmall_product)]
    Order --> OrderDB[(MySQL<br/>cloudmall_order)]

    Product --> Redis[(Redis<br/>商品详情缓存)]
    Order --> RabbitMQ[(RabbitMQ<br/>订单异步消息)]
    RabbitMQ --> OrderConsumer[订单消息消费者]
```

外部请求统一进入 Gateway，由 Gateway 根据路径匹配目标服务。业务服务不依赖固定 IP，而是通过 Nacos 中的服务名发现可用实例。用户、商品和订单分别维护独立数据库，避免跨服务共享表结构；Redis 和 RabbitMQ 分别承担读性能优化与异步解耦职责。

## 模块说明

| 模块 | 职责 | 默认端口 |
| --- | --- | --- |
| `cloud-gateway` | 系统统一入口；完成服务路由、JWT 校验和用户身份头传递 | `8080` |
| `user-service` | 用户领域服务；提供注册、登录和用户查询，独占用户数据库 | `8081` |
| `product-service` | 商品领域服务；提供商品新增与查询，并使用 Redis 缓存商品详情 | `8082` |
| `order-service` | 订单领域服务；通过 OpenFeign 编排用户与商品查询，并发布订单事件 | `8083` |
| `cloud-common` | 存放稳定的跨服务 DTO、基础类型和 JWT 公共工具，不独立运行 | — |

`cloud-common` 只承载真正通用且稳定的契约，具体业务逻辑保留在所属服务中，防止共享模块演变为新的单体应用。

## 快速启动

### 环境要求

- Docker Engine 24+ 或 Docker Desktop 4+
- Docker Compose v2
- 建议至少 4 GB 可用内存
- 首次启动需要联网拉取基础镜像和 Maven 依赖

使用容器化方案时，本机无需单独安装 Java、Maven、MySQL、Redis、RabbitMQ 和 Nacos。

### 一键启动

克隆项目后，在项目根目录执行：

```bash
docker compose up -d
```

该命令会构建并启动以下依赖和应用：

1. MySQL、Redis、RabbitMQ、Nacos。
2. `user-service`、`product-service`、`order-service`。
3. `cloud-gateway`。

MySQL 数据卷首次创建时会自动执行三个服务的建表脚本，初始化用户库、商品库和订单库。所有容器均加入 `cloudmall-network`，应用通过 `mysql`、`redis`、`rabbitmq`、`nacos` 等 Compose 服务名通信。

查看运行状态与日志：

```bash
docker compose ps
docker compose logs -f
```

停止服务：

```bash
docker compose down
```

如需同时删除 MySQL、Redis 和 RabbitMQ 持久化数据，可执行：

```bash
docker compose down -v
```

### 服务访问地址

| 服务 | 地址 | 说明 |
| --- | --- | --- |
| Cloud Gateway | `http://localhost:8080` | 推荐的 API 统一入口 |
| User Service | `http://localhost:8081` | 用户服务直连地址 |
| Product Service | `http://localhost:8082` | 商品服务直连地址 |
| Order Service | `http://localhost:8083` | 订单服务直连地址 |
| Nacos 控制台 | `http://localhost:8848/nacos` | 服务注册与发现控制台 |
| RabbitMQ 管理台 | `http://localhost:15672` | `cloudmall` / `cloudmall` |
| MySQL | `localhost:3306` | `root` / `root` |
| Redis | `localhost:6379` | 默认无密码 |

> Compose 中的账号和 JWT 密钥仅用于本地演示。生产环境必须通过安全配置中心或密钥管理系统替换默认凭据。

## API 路由

Gateway 使用 `lb://服务名` 从 Nacos 获取实例，并由 Spring Cloud LoadBalancer 选择目标。转发前会移除公共路径前缀，使业务服务只处理领域内部路径。

| 外部路径 | 目标服务 | 下游路径示例 |
| --- | --- | --- |
| `/api/user/**` | `user-service` | `/api/user/users/1` → `/users/1` |
| `/api/product/**` | `product-service` | `/api/product/products/list` → `/products/list` |
| `/api/order/**` | `order-service` | `/api/order/orders/1` → `/orders/1` |

Spring Cloud Gateway 工作在应用层，可直接使用 Nacos 服务名、Spring 配置和过滤器链完成微服务路由与鉴权；Nginx 更适合承担 TLS 终止、静态资源和通用反向代理。生产环境可以由 Nginx 承接入口流量，再将 API 请求转发给 Gateway，两者职责互补。

### 主要接口

| 服务 | 方法与路径 | 说明 |
| --- | --- | --- |
| 用户 | `POST /users/register` | 注册用户并使用 BCrypt 保存密码哈希 |
| 用户 | `POST /users/login` | 校验凭据并签发 JWT |
| 用户 | `GET /users/{id}` | 查询用户基本信息 |
| 商品 | `POST /products` | 新增商品 |
| 商品 | `GET /products/{id}` | 查询商品详情并使用 Redis 缓存 |
| 商品 | `GET /products/list` | 查询商品列表 |
| 订单 | `POST /orders` | 查询用户和商品后创建订单 |
| 订单 | `GET /orders/{id}` | 查询订单详情 |

登录并访问受保护接口：

```bash
curl -X POST http://localhost:8080/api/user/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"password123"}'

curl http://localhost:8080/api/product/products/7 \
  -H "Authorization: Bearer <登录返回的 token>"
```

## 关键设计

### 服务拆分与数据隔离

用户、商品、订单属于不同业务领域，其变化频率、资源压力和发布节奏并不相同。CloudMall 将它们拆分为独立服务，使每个领域可以独立开发、测试、部署和扩容。

每个业务服务拥有自己的数据库：

- `user-service` 管理 `cloud_mall_user`，其他服务只能通过用户 API 获取数据。
- `product-service` 管理 `cloudmall_product`，价格使用 `BigDecimal` 和 `DECIMAL` 保证金额精度。
- `order-service` 管理 `cloudmall_order`，保存下单时的商品名称、单价和总金额快照。

三个业务服务均采用 `Entity → Mapper → Service → Controller` 分层，使用 DTO 接收请求、VO 输出响应，避免将持久化实体直接暴露给外部。用户密码使用 BCrypt 带盐单向哈希保存，用户名唯一性由业务预检查和数据库唯一索引共同保证。

订单服务不会跨库读取用户表或商品表。历史订单查询依赖订单快照，不受商品当前名称和价格变化影响。当前商品 `stock` 仅作为基础字段展示，订单创建不会执行库存扣减或预占。

### Nacos 服务治理

服务实例地址会随部署、重启和扩容变化。网关和业务服务统一注册到 Nacos 的 `DEFAULT_GROUP`，调用方通过稳定的服务名发现实例，避免维护容易失效的固定 IP。

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `NACOS_SERVER_ADDR` | `127.0.0.1:8848` | Nacos Server 地址 |
| `NACOS_GROUP` | `DEFAULT_GROUP` | 服务分组 |
| `NACOS_NAMESPACE` | 空（public） | 命名空间 ID |

### OpenFeign 服务调用

订单创建前必须同步确认用户和商品信息，因此 `order-service` 使用 `UserClient`、`ProductClient` 发起 OpenFeign 调用。客户端只声明服务名和 HTTP 契约，由 Nacos 与 LoadBalancer 提供实例发现和负载均衡，不写死下游地址。

跨服务 DTO 只暴露调用方所需字段，不直接传输数据库实体或密码等敏感数据，从而降低服务间耦合。

用户查询契约中的 `UserDTO` 包含 `id`、`username` 和 `displayName`，其中 `displayName` 与用户昵称保持兼容；订单服务无需了解用户持久化实体的内部结构。

### JWT 认证与网关鉴权

用户登录成功后由 `user-service` 使用 HS256 签发 JWT，默认有效期为 2 小时。Gateway 在路由前统一完成 Token 提取、签名校验、issuer 校验和过期检查，避免每个服务重复实现认证逻辑。

匿名接口：

- `POST /api/user/users/register`
- `POST /api/user/users/login`

其他 Gateway 请求必须携带 `Authorization: Bearer <token>`。鉴权成功后，Gateway 会移除客户端可能伪造的 `X-User-Id`，再根据 JWT 中的 `userId` Claim 写入可信身份头并转发到下游。

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `JWT_SECRET_BASE64` | 项目演示密钥 | Base64 编码的 HMAC 密钥，生产环境必须替换 |
| `JWT_ISSUER` | `cloud-mall` | Token 签发者 |
| `JWT_EXPIRATION` | `2h` | Token 有效期 |

### Redis 缓存设计

商品详情采用 Cache-Aside 模式：先读取 Redis，未命中时查询 MySQL，再将成功结果以 JSON 写回缓存。Redis 只保存可过期的查询副本，MySQL 始终是最终事实来源。

| 项目 | 设计 |
| --- | --- |
| Key | `product:detail:{id}` |
| Value | `ProductVO` JSON |
| 默认 TTL | 10 分钟 |
| 缓存未命中 | 查询 MySQL 并回填 Redis |
| Redis 异常 | 记录警告并回退到 MySQL |

该降级策略使 Redis 连接异常或缓存内容损坏时仍可继续提供商品查询服务。

### RabbitMQ 异步消息

订单创建前的用户、商品校验属于必须立即得到结果的同步调用；订单保存后的扩展动作使用 RabbitMQ 异步通知，降低后续处理对订单接口响应时间的影响。

| 项目 | 配置 |
| --- | --- |
| Exchange | `order.exchange`，Direct、持久化 |
| Queue | `order.queue`，持久化 |
| Routing Key | `order.created` |
| 消息格式 | JSON |
| 消息字段 | `orderId`、`userId`、`messageType` |
| `messageType` | `ORDER_CREATED` |

消息在数据库事务提交后发送，订单回滚时不会误发。本阶段提供基础异步链路，不包含可靠投递补偿、重试、死信队列或分布式事务。

## 配置参考

所有服务均提供适合本地运行的默认值，并支持使用环境变量覆盖。Docker Compose 已为容器网络配置对应的服务名；生产环境不应继续使用默认密码和演示密钥。

### 数据源

| 服务 | 地址变量 | 用户名变量 | 密码变量 | 默认数据库 |
| --- | --- | --- | --- | --- |
| 用户服务 | `MYSQL_URL` | `MYSQL_USERNAME` | `MYSQL_PASSWORD` | `cloud_mall_user` |
| 商品服务 | `PRODUCT_MYSQL_URL` | `PRODUCT_MYSQL_USERNAME` | `PRODUCT_MYSQL_PASSWORD` | `cloudmall_product` |
| 订单服务 | `ORDER_MYSQL_URL` | `ORDER_MYSQL_USERNAME` | `ORDER_MYSQL_PASSWORD` | `cloudmall_order` |

### Redis

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `REDIS_HOST` | `127.0.0.1` | Redis 主机 |
| `REDIS_PORT` | `6379` | Redis 端口 |
| `REDIS_PASSWORD` | 空 | Redis 密码 |
| `REDIS_DATABASE` | `0` | 数据库编号 |
| `REDIS_CONNECT_TIMEOUT` | `2s` | 连接超时 |
| `REDIS_TIMEOUT` | `2s` | 命令超时 |
| `PRODUCT_DETAIL_CACHE_TTL` | `10m` | 商品详情缓存时间 |

### RabbitMQ

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `RABBITMQ_HOST` | `127.0.0.1` | RabbitMQ 主机 |
| `RABBITMQ_PORT` | `5672` | AMQP 端口 |
| `RABBITMQ_USERNAME` | `guest` | 用户名 |
| `RABBITMQ_PASSWORD` | `guest` | 密码 |
| `RABBITMQ_VIRTUAL_HOST` | `/` | Virtual Host |
| `RABBITMQ_CONNECTION_TIMEOUT` | `3s` | 连接超时 |

## 项目亮点

以下内容适合用于简历或面试中说明项目设计取舍：

- **微服务拆分思想：** 按用户、商品、订单领域划分边界，服务独立持有数据，避免共享数据库导致的跨领域耦合。
- **服务间通信设计：** 需要即时结果的业务使用 OpenFeign 同步调用，订单后续事件使用 RabbitMQ 异步通知，明确同步与异步职责。
- **服务治理设计：** Nacos 管理动态实例，Gateway 和 Feign 均通过服务名寻址，不依赖固定 IP。
- **缓存设计：** 商品详情采用 Cache-Aside、TTL 和故障回退策略，在提升读取性能的同时保留 MySQL 的最终一致性地位。
- **异步消息设计：** 订单事务提交后发布持久化 Direct Exchange 消息，避免业务回滚时产生错误事件。
- **认证鉴权设计：** 用户服务负责签发 JWT，Gateway 统一验签并清理伪造身份头，下游只消费可信身份信息。
- **数据建模设计：** 订单保存商品快照，历史数据不受商品实时信息变化影响；金额字段使用十进制定点类型。
- **工程化能力：** Maven 多模块统一版本管理，Docker 多阶段构建，Compose 编排完整运行环境，并提供隔离外部依赖的自动化测试。

## 本地开发与测试

如需在本机直接运行服务，应先启动 MySQL、Redis、RabbitMQ 和 Nacos，并执行各服务的数据库脚本：

```text
user-service/src/main/resources/db/schema.sql
product-service/src/main/resources/db/schema.sql
order-service/src/main/resources/db/schema.sql
```

服务均支持通过环境变量覆盖 MySQL、Redis、RabbitMQ、Nacos 和 JWT 配置。随后可按模块启动，例如：

```bash
mvn -pl user-service spring-boot:run
mvn -pl product-service spring-boot:run
mvn -pl order-service spring-boot:run
mvn -pl cloud-gateway spring-boot:run
```

执行全部测试：

```bash
mvn test
```

测试环境会关闭实际 Nacos 注册和 RabbitMQ 监听，三个业务服务使用 H2 内存数据源；Feign、Redis、RabbitMQ 和 JWT 相关测试使用测试替身或本地测试配置，因此运行单元与上下文测试时不要求外部基础设施在线。

## 项目演进

| 版本 | 主题 | 主要内容 |
| --- | --- | --- |
| `v0.1` | 微服务骨架 | Maven 多模块工程、网关与三个业务服务骨架 |
| `v0.2` | Nacos | 业务服务注册与发现 |
| `v0.3` | Gateway | 统一入口与基于服务名的动态路由 |
| `v0.4` | OpenFeign | 声明式服务间 HTTP 调用 |
| `v0.5` | 用户服务 | 用户注册、BCrypt 密码存储、用户查询与独立数据库 |
| `v0.6` | 商品服务 | 商品新增、查询、分层结构与独立数据库 |
| `v0.7` | 订单服务 | 订单创建、商品快照和用户/商品服务编排 |
| `v0.8` | Redis 缓存 | 商品详情 Cache-Aside 缓存与故障回退 |
| `v0.9` | RabbitMQ | 订单创建异步消息生产与消费 |
| `v0.10` | JWT 认证 | 用户登录、Token 签发、Gateway 统一鉴权 |
| `v0.11` | Docker 部署 | Dockerfile、Compose 编排、数据库初始化与一键启动 |

## 当前范围

当前版本已经覆盖服务注册发现、网关路由、服务间调用、用户认证、商品缓存、订单消息和容器化部署的基础链路。

以下能力尚未实现：OAuth2、RBAC、单点登录、Refresh Token、Redis Token 状态管理、可靠消息补偿、分布式事务、库存扣减、秒杀、Elasticsearch 搜索和支付。它们属于后续演进范围，不是当前版本的隐式依赖。
