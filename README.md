# CloudMall

CloudMall 是一个基于 Java 17、Spring Boot 3 和 Spring Cloud 的 Maven 多模块微服务项目。当前版本为 v0.11，已支持使用 Docker Compose 一键构建并启动网关、业务服务及全部依赖环境。

## 为什么拆分微服务

用户、商品和订单属于不同的业务能力，它们的变化频率、资源压力和发布节奏并不相同。拆分后，每个服务可以独立开发、测试、部署和扩容，并通过网关形成统一入口；`cloud-common` 只承载真正通用的代码，避免服务之间直接依赖彼此的实现。

## 为什么需要服务注册发现

微服务实例的地址会随着部署、重启和扩容动态变化。如果由调用方维护固定 IP，配置容易过期且难以扩展。Nacos 作为服务注册中心，负责保存可用实例及其健康状态，使服务和后续网关可以通过服务名发现实例，而不必绑定具体地址。

## 为什么需要 Gateway

微服务拆分后，客户端不应直接维护多个服务的地址。Gateway 为系统提供统一入口，根据请求路径找到对应服务，并集中承载路由、过滤等跨服务能力，从而隔离外部协议与内部服务结构。本阶段只实现路由，不包含认证、限流等高级能力。

Gateway 和 Nginx 的侧重点不同：Spring Cloud Gateway 工作在 Java 应用层，能直接使用 Nacos 服务名、Spring 配置和 Gateway 过滤器；Nginx 是独立的通用反向代理，更擅长静态资源、TLS 终止和高性能流量转发。生产环境中可以由 Nginx 处理入口流量，再将 API 请求交给 Gateway 完成微服务路由，两者不是互斥关系。

## 模块

| 模块 | 说明 | 默认端口 |
| --- | --- | --- |
| `cloud-gateway` | API 统一入口，完成服务路由和 JWT 统一鉴权 | 8080 |
| `user-service` | 管理独立用户库，提供注册、登录与用户查询 | 8081 |
| `product-service` | 管理独立商品库，并使用 Redis 缓存商品详情 | 8082 |
| `order-service` | 管理独立订单库，通过 OpenFeign 同步查询并用 RabbitMQ 发布订单事件 | 8083 |
| `cloud-common` | 跨模块共享的 DTO、基础类型和工具 | 不启动 |

## Docker 化部署

### 环境要求

- Docker Engine 24+ 或 Docker Desktop 4+
- Docker Compose v2（使用 `docker compose`）
- 建议至少提供 4 GB 可用内存
- 首次启动需要联网拉取基础镜像和 Maven 依赖

使用 Docker 部署时，本机不需要单独安装 Java、Maven、MySQL、Redis、RabbitMQ 或 Nacos。

### 启动步骤

在项目根目录执行：

```bash
docker-compose up -d
```

如果本机只提供新版 Compose 子命令，等价命令为：

```bash
docker compose up -d
```

Compose 会构建四个 Spring Boot 服务镜像，启动 MySQL、Redis、RabbitMQ 和 Nacos，并在 MySQL 数据卷首次创建时自动初始化用户库、商品库和订单库。可使用以下命令查看状态与日志：

```bash
docker compose ps
docker compose logs -f
```

停止环境：

```bash
docker compose down
```

如需同时删除 MySQL、Redis 和 RabbitMQ 的持久化数据卷，可显式执行 `docker compose down -v`。

### 服务访问地址

| 服务 | 地址 | 说明 |
| --- | --- | --- |
| Cloud Gateway | `http://localhost:8080` | 对外 API 统一入口 |
| User Service | `http://localhost:8081` | 用户服务直连地址 |
| Product Service | `http://localhost:8082` | 商品服务直连地址 |
| Order Service | `http://localhost:8083` | 订单服务直连地址 |
| Nacos 控制台 | `http://localhost:8848/nacos` | 服务注册与发现控制台 |
| RabbitMQ 管理台 | `http://localhost:15672` | 用户名/密码：`cloudmall` / `cloudmall` |
| MySQL | `localhost:3306` | 用户名/密码：`root` / `root` |
| Redis | `localhost:6379` | 无密码 |

所有容器加入 `cloudmall-network` 桥接网络。服务通过 Compose DNS 使用容器服务名通信：应用连接 `mysql`、`redis`、`rabbitmq` 和 `nacos`，Gateway 与订单服务则通过 Nacos 中注册的服务名发现业务实例，不依赖固定容器 IP。

## Nacos 服务注册

启动网关和业务服务前，需要保证 Nacos Server 可通过 `127.0.0.1:8848` 访问。网关及三个业务服务默认注册到 `DEFAULT_GROUP`，服务名分别来自各自的 `spring.application.name`。

可以通过环境变量覆盖本地默认配置：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `NACOS_SERVER_ADDR` | `127.0.0.1:8848` | Nacos Server 地址 |
| `NACOS_GROUP` | `DEFAULT_GROUP` | 服务分组 |
| `NACOS_NAMESPACE` | 空（public） | Nacos 命名空间 ID |

例如，Nacos 启动后运行用户服务：

```bash
mvn -pl user-service spring-boot:run
```

然后可在 Nacos 控制台的服务列表中查看 `user-service`。商品和订单服务可用相同方式启动。

## Gateway 路由

网关使用 `lb://服务名` 从 Nacos 获取可用实例，并由 Spring Cloud LoadBalancer 选择目标。路由转发前会移除两段公共前缀，使业务服务只需处理自己的内部路径。

| 外部路径 | 目标服务 | 下游路径示例 |
| --- | --- | --- |
| `/api/user/**` | `user-service` | `/api/user/profile` → `/profile` |
| `/api/product/**` | `product-service` | `/api/product/products/list` → `/products/list` |
| `/api/order/**` | `order-service` | `/api/order/orders/1` → `/orders/1` |

启动网关：

```bash
mvn -pl cloud-gateway spring-boot:run
```

用户、商品和订单服务均已提供当前阶段的基础业务接口。

## JWT 登录与 Gateway 鉴权

微服务需要统一认证：如果每个服务分别解析 Token，容易出现规则重复、密钥配置不一致和安全策略漂移。Gateway 是外部请求的统一入口，适合在路由前集中完成 Token 提取、签名验证和过期校验；下游服务只接收网关写入的可信用户身份，专注自己的业务逻辑。

匿名路径：

- `POST /api/user/users/register`
- `POST /api/user/users/login`

其他 Gateway 请求必须携带：

```http
Authorization: Bearer <token>
```

鉴权流程：

1. Gateway 先删除客户端可能伪造的 `X-User-Id`。
2. Token 缺失、格式错误、签名非法、issuer 不匹配或过期时返回 401。
3. Token 合法时读取 `userId` Claim。
4. Gateway 写入 `X-User-Id: {userId}`，再将请求转发给目标服务。

JWT 使用 HS256 签名，默认有效期为 2 小时。用户服务与 Gateway 必须使用相同配置：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `JWT_SECRET_BASE64` | 项目演示密钥 | Base64 编码的 HMAC 密钥，生产环境必须替换 |
| `JWT_ISSUER` | `cloud-mall` | Token 签发者 |
| `JWT_EXPIRATION` | `2h` | Token 有效期 |

## OpenFeign 服务间调用

微服务之间通常需要通过 HTTP 协作。OpenFeign 用声明式 Java 接口描述远程契约，减少重复的请求构造、地址拼接和响应解析代码。`UserClient` 和 `ProductClient` 只声明服务名，没有固定 URL；OpenFeign 通过 Spring Cloud LoadBalancer 从 Nacos 获取可用服务实例。

用户查询响应继续提供 `displayName`（值与 `nickname` 相同），因此 v0.4 的 Feign 通信契约保持兼容：

| 入口 | 说明 |
| --- | --- |
| `GET user-service:8081/users/{id}` | 从用户库查询用户基本信息 |
| `GET order-service:8083/remote/users/{id}` | 订单服务通过 `UserClient` 调用用户服务 |
| `GET localhost:8080/api/user/users/{id}` | 通过 Gateway 直接访问用户查询接口 |
| `GET localhost:8080/api/order/remote/users/{id}` | 通过 Gateway 触发订单服务的 Feign 调用链路 |

例如，在 Nacos、用户服务、订单服务和网关均启动后访问：

```bash
curl http://localhost:8080/api/order/remote/users/1
```

Feign 调用方读取的 `UserDTO` 包含 `id`、`username` 和 `displayName`；用户服务不会向调用方暴露持久化实体或密码字段。

## 用户服务与 MySQL

v0.5 在 `user-service` 中采用 `Entity → Mapper → Service → Controller` 分层，并使用 DTO 接收注册参数、VO 输出用户基本信息。MyBatis-Plus 负责 `sys_user` 的基础持久化操作，Lombok 用于减少实体样板代码。

每个微服务独立管理自己的数据库。用户表及写入规则只属于用户服务，商品、订单等服务必须通过 API 或明确的服务契约使用用户数据，不能直接访问用户库。这样可避免共享表造成跨服务耦合，保留独立演进、发布和扩容能力。

先在 MySQL 8 中执行建表脚本：

```bash
mysql -u root -p < user-service/src/main/resources/db/schema.sql
```

用户服务数据源支持环境变量：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `MYSQL_URL` | `jdbc:mysql://127.0.0.1:3306/cloud_mall_user?...` | 用户库 JDBC 地址 |
| `MYSQL_USERNAME` | `root` | MySQL 用户名 |
| `MYSQL_PASSWORD` | `root` | MySQL 密码 |

用户接口：

| 方法与路径 | 说明 | 成功状态 |
| --- | --- | --- |
| `POST /users/register` | 检查用户名唯一性，使用 BCrypt 哈希密码后写入 `sys_user` | 201 |
| `POST /users/login` | 查询用户、使用 BCrypt 校验密码并签发 JWT | 200 |
| `GET /users/{id}` | 按主键查询用户基本信息 | 200 |

注册示例：

```bash
curl -X POST http://localhost:8081/users/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"password123","nickname":"Alice","phone":"13800138000"}'
```

密码不能明文保存：数据库泄露时明文会直接暴露用户凭据。注册流程只将 BCrypt 带盐单向哈希写入 `password` 字段，响应 VO 明确排除密码。用户名唯一性由业务层预检查和 `uk_sys_user_username` 数据库唯一索引共同保证。

通过 Gateway 登录并访问受保护接口：

```bash
curl -X POST http://localhost:8080/api/user/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"password123"}'

curl http://localhost:8080/api/product/products/7 \
  -H "Authorization: Bearer <登录返回的token>"
```

## 商品服务与 MySQL

v0.6 在 `product-service` 中采用 `Entity → Mapper → Service → Controller` 分层，使用 DTO 校验新增参数、VO 输出商品详情。价格使用 `BigDecimal` 和 MySQL `DECIMAL(10,2)`，避免使用浮点数造成金额精度误差。

商品服务独立拆分，是因为商品资料、价格、上下架和库存的变化频率及访问压力与用户账户不同，可以独立开发、发布和扩容。商品数据不能与用户数据库混合，否则服务容易绕过 API 直接依赖彼此表结构，破坏领域边界和独立发布能力。

先在 MySQL 8 中执行商品建表脚本：

```bash
mysql -u root -p < product-service/src/main/resources/db/schema.sql
```

商品服务数据源支持环境变量：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `PRODUCT_MYSQL_URL` | `jdbc:mysql://127.0.0.1:3306/cloudmall_product?...` | 商品库 JDBC 地址 |
| `PRODUCT_MYSQL_USERNAME` | `root` | MySQL 用户名 |
| `PRODUCT_MYSQL_PASSWORD` | `root` | MySQL 密码 |

商品接口：

| 方法与路径 | 说明 | 成功状态 |
| --- | --- | --- |
| `GET /products/{id}` | 查询商品详情，不存在时返回 404 | 200 |
| `GET /products/list` | 按 ID 倒序查询全部商品 | 200 |
| `POST /products` | 校验参数并新增商品 | 201 |

新增商品示例：

```bash
curl -X POST http://localhost:8082/products \
  -H "Content-Type: application/json" \
  -d '{"name":"机械键盘","description":"有线键盘","price":199.00,"stock":20,"categoryId":3,"status":1}'
```

本阶段的 `stock` 只是商品基础字段，不包含并发库存扣减、秒杀或订单占库逻辑。

## 商品详情 Redis 缓存

v0.8 为 `GET /products/{id}` 实现 Cache-Aside（旁路缓存）流程：先使用商品 ID 查询 Redis；命中时直接返回，未命中时查询 MySQL，并把成功结果以 JSON 写入 Redis。商品详情通常读取频率高于修改频率，缓存可以缩短热点查询响应时间并降低 MySQL 压力。

Redis 与 MySQL 的职责不同：Redis 保存可丢失、可过期的商品查询副本，负责加速读取；MySQL 负责持久化和事务，是商品数据的最终事实来源。Redis 不可用或缓存内容损坏时，服务会回退到 MySQL，避免缓存故障阻断正常查询。

缓存设计：

| 项目 | 配置 |
| --- | --- |
| Key | `product:detail:{id}` |
| Value | `ProductVO` 的 JSON |
| 默认过期时间 | 10 分钟 |
| 未命中 | 查询 MySQL，成功后回填 Redis |
| Redis 异常 | 记录警告并回退到 MySQL |

Redis 连接和缓存过期时间支持环境变量：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `REDIS_HOST` | `127.0.0.1` | Redis 主机 |
| `REDIS_PORT` | `6379` | Redis 端口 |
| `REDIS_PASSWORD` | 空 | Redis 密码 |
| `REDIS_DATABASE` | `0` | Redis 数据库编号 |
| `REDIS_CONNECT_TIMEOUT` | `2s` | 连接超时 |
| `REDIS_TIMEOUT` | `2s` | 命令超时 |
| `PRODUCT_DETAIL_CACHE_TTL` | `10m` | 商品详情缓存过期时间 |

## 订单服务与 MySQL

v0.7 在 `order-service` 中建立 `Entity → Mapper → Service → Controller` 分层，使用 DTO 接收创建参数、VO 输出订单详情，并通过 `UserClient`、`ProductClient` 编排远程查询。

订单服务必须调用其他微服务，因为用户和商品数据分别由用户服务与商品服务拥有。订单服务不能跨库读取它们的表：创建订单时先查询用户，再查询商品名称与价格，并将商品快照保存到自己的 `cloudmall_order` 数据库。之后查询历史订单不依赖商品当前名称或价格。

先在 MySQL 8 中执行订单建表脚本：

```bash
mysql -u root -p < order-service/src/main/resources/db/schema.sql
```

订单服务数据源支持环境变量：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `ORDER_MYSQL_URL` | `jdbc:mysql://127.0.0.1:3306/cloudmall_order?...` | 订单库 JDBC 地址 |
| `ORDER_MYSQL_USERNAME` | `root` | MySQL 用户名 |
| `ORDER_MYSQL_PASSWORD` | `root` | MySQL 密码 |

订单接口：

| 方法与路径 | 说明 | 成功状态 |
| --- | --- | --- |
| `POST /orders` | 调用用户和商品服务后创建订单 | 201 |
| `GET /orders/{id}` | 从订单库查询订单详情 | 200 |

创建订单示例：

```bash
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":3,"productId":7,"quantity":2}'
```

真实运行创建接口时，Nacos、用户服务、商品服务、三个独立 MySQL 数据库及订单服务都需要可用。当前不会扣减商品库存：跨服务库存扣减需要完整处理并发、幂等、超卖、失败补偿和分布式一致性，本阶段仅保存订单及商品快照。

## RabbitMQ 订单消息

v0.9 在订单数据库事务提交后发布订单创建消息。订单系统通常还需要通知、积分、库存等后续处理；如果全部串行放在订单接口中，下游耗时或故障会直接拖慢创建请求。消息队列让订单服务发布事件后结束当前职责，由消费者按自己的节奏异步处理，从而降低模块耦合。本阶段消费者只打印消费结果。

同步调用与异步调用的职责不同：创建订单前必须立即确认用户和商品，因此继续使用 OpenFeign 同步调用并等待结果；订单保存后的扩展动作使用 RabbitMQ 异步通知，生产者不等待消费者完成业务处理。

MQ 拓扑：

| 项目 | 配置 |
| --- | --- |
| Exchange | `order.exchange`，Direct、持久化 |
| Queue | `order.queue`，持久化 |
| RoutingKey | `order.created` |
| 消息格式 | JSON |
| 消息字段 | `orderId`、`userId`、`messageType` |
| `messageType` | `ORDER_CREATED` |

RabbitMQ 连接支持环境变量：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `RABBITMQ_HOST` | `127.0.0.1` | RabbitMQ 主机 |
| `RABBITMQ_PORT` | `5672` | AMQP 端口 |
| `RABBITMQ_USERNAME` | `guest` | 用户名 |
| `RABBITMQ_PASSWORD` | `guest` | 密码 |
| `RABBITMQ_VIRTUAL_HOST` | `/` | Virtual Host |
| `RABBITMQ_CONNECTION_TIMEOUT` | `3s` | 连接超时 |

v0.9 只提供基础消息链路，不实现数据库与 RabbitMQ 的分布式事务。消息发送安排在数据库事务提交后，订单回滚时不会发送；提交后的发送失败只记录错误日志，可靠投递、重试、死信队列和补偿机制留待后续阶段。

## 构建与测试

```bash
mvn test
```

测试会关闭实际 Nacos 注册和 RabbitMQ 监听容器，并为用户、商品和订单服务上下文使用测试范围的 H2 内存数据源；Feign、Redis 与 RabbitMQ 测试使用 Mock 客户端，JWT 测试使用本地测试密钥，因此执行 `mvn test` 时不要求外部基础设施在线。正常启动服务时会连接相应基础设施。

## 当前阶段边界

当前已实现 Nacos 服务注册发现、Gateway 路由、OpenFeign、用户注册登录与查询、JWT 统一鉴权、商品业务与 Redis 缓存、订单业务及 RabbitMQ 消息通信。暂未实现 OAuth2、RBAC、Redis Token、单点登录、Refresh Token、可靠消息补偿、分布式事务、库存扣减、秒杀、Elasticsearch 搜索和支付业务。
