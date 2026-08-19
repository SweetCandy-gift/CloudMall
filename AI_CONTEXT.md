# CloudMall AI 开发上下文

> 中文说明：本文档是 CloudMall 项目的长期开发上下文。开启新会话时，应先阅读本文档和 `README.md`，再检查实际代码，避免重复实现或超出当前阶段范围。

## 项目概览

- **项目名称：** CloudMall
- **项目定位：** 基于 Spring Cloud 的微服务商城系统 Demo
- **当前版本：** v0.11 Docker 化部署阶段
- **当前状态：** 已通过 Docker Compose 编排四个 Spring Boot 服务及 MySQL、Redis、RabbitMQ、Nacos，支持一键构建、初始化数据库和启动完整环境。

## 一、项目目标

CloudMall 用于演示商城系统从项目骨架逐步演进为 Spring Cloud 微服务系统的过程。项目将用户、商品和订单按业务能力拆分为独立服务，并通过网关提供统一访问入口。

采用微服务设计的主要原因：

1. **业务边界清晰：** 用户、商品、订单分别属于不同业务领域，独立模块能够降低代码耦合。
2. **独立开发和发布：** 各服务可以按照自己的需求迭代、测试和部署，减少一个领域变更对其他领域的影响。
3. **独立扩容：** 商城不同业务的访问压力不同，未来可以针对热点服务单独扩容。
4. **便于技术演进：** 注册发现、网关、缓存和消息队列等能力可以分阶段接入，清楚展示微服务架构的演进过程。

> 中文注释：微服务拆分不是为了增加模块数量，而是为了隔离业务变化。后续开发应保持服务边界，避免把具体业务逻辑放入 `cloud-common`，也不要让服务直接依赖其他服务的内部实现。

## 二、技术栈

- Java 17
- Spring Boot 3（当前使用 3.3.5）
- Spring Cloud（当前使用 2023.0.3）
- Spring Cloud Alibaba（当前使用 2023.0.3.4）
- Nacos Discovery
- Spring Cloud OpenFeign
- Spring Cloud LoadBalancer
- MySQL 8 / MySQL Connector/J
- MyBatis-Plus 3.5.9
- Lombok
- Spring Security Crypto（BCrypt）
- Spring Data Redis（Lettuce 客户端）
- Spring AMQP / RabbitMQ
- JJWT 0.13.0（HS256）
- Maven 3，多模块工程
- Docker、Docker Compose

父工程坐标为：`com.cloudmall:cloud-mall:1.0.0-SNAPSHOT`。

根目录 `pom.xml` 统一管理 Java 版本、Spring Boot BOM、Spring Cloud BOM、Spring Cloud Alibaba BOM、MyBatis-Plus 版本和 Maven 插件版本。`.mvn/maven.config` 将 Maven 本地依赖缓存放在项目的 `.mvn/repository` 中，以适配当前开发环境；该缓存目录已加入 `.gitignore`。

## 三、当前模块

### `cloud-gateway`

当前是独立启动的 Spring Cloud Gateway 应用，默认端口为 `8080`，启动后以 `cloud-gateway` 注册到 Nacos。

已配置路由：

- `/api/user/**` → `lb://user-service`
- `/api/product/**` → `lb://product-service`
- `/api/order/**` → `lb://order-service`

三条路由均使用 `StripPrefix=2`，例如 `/api/user/profile` 转发给用户服务时路径为 `/profile`。`lb://` 目标通过 Nacos Discovery 获取实例，再由 Spring Cloud LoadBalancer 选择实例。

`JwtAuthenticationFilter` 是全局过滤器。`/api/user/users/login` 与 `/api/user/users/register` 允许匿名访问，其他请求必须使用 `Authorization: Bearer <token>`。过滤器先移除客户端传入的 `X-User-Id`，验证 JWT 签名、issuer 和过期时间，成功后解析 `userId` Claim 并重新写入 `X-User-Id`；失败返回 401。

> 中文注释：微服务需要统一认证，避免每个服务重复实现 Token 解析并产生不一致规则。认证放在 Gateway，是因为它是外部请求统一入口，可以在流量进入业务服务前完成身份验证和可信身份传递。

未来职责：

- 作为系统统一访问入口。
- 根据请求路径将流量转发到各业务服务。
- 后续承载统一认证、跨域、限流、日志追踪等网关层能力。

> 中文注释：Gateway 为多个微服务提供统一 API 入口，并理解服务发现、路由和应用层过滤器。Nginx 是独立的通用反向代理，更侧重静态资源、TLS 和高性能流量转发；二者可以分层配合，而不是互相替代。

### `user-service`

当前是独立启动的 Spring Boot Web 应用，默认端口为 `8081`，启动后以 `user-service` 注册到 Nacos。该服务独占 `cloud_mall_user` MySQL 数据库，使用 MyBatis-Plus 管理 `sys_user` 表。

当前接口：

- `POST /users/register`：校验注册参数与用户名唯一性，使用 BCrypt 哈希密码，返回不含密码的用户 VO。
- `POST /users/login`：按用户名查询用户，使用 BCrypt 比对密码，成功后返回 JWT。
- `GET /users/{id}`：从数据库按主键查询用户基本信息；不存在时返回 404。

当前分层：

- `dto/UserRegisterDTO`：注册请求参数及 Bean Validation 规则。
- `dto/UserLoginDTO`：登录用户名与密码参数。
- `entity/SysUser`：仅供用户服务内部持久化使用。
- `mapper/UserMapper`：MyBatis-Plus `BaseMapper`。
- `service/UserService`、`service/impl/UserServiceImpl`：注册和查询业务规则。
- `web/UserController`、`web/UserExceptionHandler`：HTTP 接口与异常响应。
- `vo/UserVO`：对外用户基本信息，明确排除密码；`displayName` 映射昵称以兼容公共 `UserDTO`。
- `vo/LoginVO`：只包含登录成功后的 `token`。
- `config/JwtConfig`、`config/JwtProperties`：装配共享 JWT 编解码器并管理密钥、issuer 与有效期。

用户名唯一性由业务层预检查与数据库唯一索引 `uk_sys_user_username` 共同保证。建库建表脚本位于 `user-service/src/main/resources/db/schema.sql`。数据源可通过 `MYSQL_URL`、`MYSQL_USERNAME`、`MYSQL_PASSWORD` 配置。

> 中文注释：密码不能明文保存。数据库一旦泄露，明文密码会立即暴露用户凭据；BCrypt 通过随机盐和自适应计算成本生成不可逆哈希，数据库只保存哈希，接口也绝不返回密码。

> 中文注释：每个微服务应独立管理自己的数据库。用户表结构和写入规则只由用户服务维护，其他服务通过 API 使用用户能力，从而避免共享表造成强耦合，并保证服务可以独立演进和发布。

JWT 默认有效期 2 小时，配置项为 `JWT_SECRET_BASE64`、`JWT_ISSUER`、`JWT_EXPIRATION`。用户服务与 Gateway 必须使用相同密钥和 issuer。默认密钥仅供本地 Demo，生产环境必须替换。

未来职责：

- 用户注册、登录和用户资料管理。
- 用户身份及账户相关业务。
- 向其他服务提供明确的用户服务契约。

### `product-service`

当前是独立启动的 Spring Boot Web 应用，默认端口为 `8082`，启动后以 `product-service` 注册到 Nacos。该服务独占 `cloudmall_product` MySQL 数据库，使用 MyBatis-Plus 管理 `product` 表，并使用 Spring Data Redis 缓存商品详情。

当前接口：

- `GET /products/{id}`：先查询 Redis，未命中时查询 MySQL 并回填缓存；不存在时返回 404。
- `GET /products/list`：按 ID 倒序查询全部商品，本阶段不包含分页和搜索。
- `POST /products`：校验名称、价格、库存、分类和状态后新增商品，成功返回 201。

当前分层：

- `dto/ProductCreateDTO`：新增商品请求及 Bean Validation 规则。
- `entity/Product`：仅供商品服务内部持久化使用。
- `mapper/ProductMapper`：MyBatis-Plus `BaseMapper`。
- `service/ProductService`、`service/impl/ProductServiceImpl`：商品创建和查询业务。
- `cache/ProductDetailCache`：使用 `StringRedisTemplate` 读写商品详情 JSON，并在 Redis 异常时回退到 MySQL。
- `config/ProductCacheProperties`：管理商品详情缓存 TTL，默认 10 分钟。
- `web/ProductController`、`web/ProductExceptionHandler`：HTTP 接口与异常响应。
- `vo/ProductVO`：商品对外响应模型。

建库建表脚本位于 `product-service/src/main/resources/db/schema.sql`。数据源可通过 `PRODUCT_MYSQL_URL`、`PRODUCT_MYSQL_USERNAME`、`PRODUCT_MYSQL_PASSWORD` 配置。价格使用 `BigDecimal`/`DECIMAL(10,2)`；`stock` 当前只是基础字段，尚无库存扣减业务。

商品详情缓存 Key 为 `product:detail:{id}`，Value 为 `ProductVO` JSON，默认 TTL 为 10 分钟，可通过 `PRODUCT_DETAIL_CACHE_TTL` 覆盖。Redis 连接可通过 `REDIS_HOST`、`REDIS_PORT`、`REDIS_PASSWORD`、`REDIS_DATABASE`、`REDIS_CONNECT_TIMEOUT`、`REDIS_TIMEOUT` 配置。缓存不存在、不可用或内容损坏时查询 MySQL；只有 MySQL 查询成功才回填缓存，不缓存不存在的商品。

> 中文注释：商品详情通常是高频读取数据，Redis 缓存可以减少重复数据库查询并降低 MySQL 压力。Redis 只保存带过期时间的查询副本，MySQL 负责持久化与事务并始终是最终事实来源，不能用缓存替代数据库。

> 中文注释：商品服务独立拆分，是因为商品资料、价格、上下架和库存的变化频率及访问压力与用户账户不同，独立边界支持单独发布与扩容。

> 中文注释：商品数据库不能与用户数据库混合。共享表会使服务绕过 API 依赖其他领域的表结构，导致跨服务耦合；商品数据只能由商品服务维护，其他服务必须通过契约协作。

未来职责：

- 商品信息、分类、上下架和库存相关能力。
- 提供商品查询与维护接口。
- 保持商品领域数据和逻辑的独立性。

### `order-service`

当前是独立启动的 Spring Boot Web 应用，默认端口为 `8083`，启动后以 `order-service` 注册到 Nacos。该服务独占 `cloudmall_order` MySQL 数据库，使用 MyBatis-Plus 管理 `orders` 表，并通过 RabbitMQ 发布和消费订单创建消息。

当前接口：

- `POST /orders`：通过 `UserClient`、`ProductClient` 获取用户和商品，保存订单；事务提交后发布 `ORDER_CREATED` 消息。
- `GET /orders/{id}`：从订单库查询订单详情；不存在时返回 404。
- `GET /remote/users/{id}`：保留 v0.4 的 Feign 通信演示入口，不属于订单业务。

当前分层：

- `dto/OrderCreateDTO`：创建订单请求及校验规则。
- `entity/Order`：订单持久化实体。
- `mapper/OrderMapper`：MyBatis-Plus `BaseMapper`。
- `service/OrderService`、`service/impl/OrderServiceImpl`：远程业务编排、金额计算、创建和查询。
- `client/UserClient`、`client/ProductClient`：分别调用用户服务与商品服务。
- `client/dto/ProductDTO`：订单服务所需的商品远程传输结构。
- `config/RabbitMqConfig`：声明持久化 Direct Exchange、Queue、Binding 和 JSON 转换器。
- `messaging/OrderCreatedEvent`：订单事务内发布的本地事件。
- `messaging/OrderCreatedMessage`：包含 `orderId`、`userId`、`messageType` 的 MQ 消息模型。
- `messaging/OrderMessagePublisher`：事务提交后向 RabbitMQ 发送消息。
- `messaging/OrderMessageConsumer`：监听 `order.queue` 并打印消费结果。
- `web/OrderController`、`web/OrderExceptionHandler`：HTTP 接口与异常响应。
- `vo/OrderVO`：订单响应模型。

订单创建时保存商品名称、单价和总金额快照，历史订单查询不依赖商品服务的当前数据。建表脚本位于 `order-service/src/main/resources/db/schema.sql`，数据源可通过 `ORDER_MYSQL_URL`、`ORDER_MYSQL_USERNAME`、`ORDER_MYSQL_PASSWORD` 配置。

RabbitMQ 拓扑固定为 Direct Exchange `order.exchange`、持久化 Queue `order.queue`、RoutingKey `order.created`。连接可通过 `RABBITMQ_HOST`、`RABBITMQ_PORT`、`RABBITMQ_USERNAME`、`RABBITMQ_PASSWORD`、`RABBITMQ_VIRTUAL_HOST`、`RABBITMQ_CONNECTION_TIMEOUT` 配置。

> 中文注释：订单系统需要消息队列，是因为通知、积分等订单后续动作不应全部阻塞创建接口。同步 Feign 调用需要当场得到用户或商品结果；异步 MQ 调用让生产者发送事件后继续，由消费者稍后独立处理。

> 中文注释：v0.9 不实现分布式事务。消息在订单事务提交后发送，可以避免订单回滚时误发，但暂不保证提交后发送失败的自动补偿；可靠消息、重试和死信队列属于后续范围。

> 中文注释：订单服务需要调用其他微服务，因为用户与商品数据由各自服务拥有；通过 API 协作可以避免订单服务跨库读取并依赖其他领域的表结构。

> 中文注释：当前不实现库存扣减。跨服务扣减必须完整处理并发、幂等、超卖、失败补偿和分布式一致性；v0.7 只保存订单与商品快照，不修改商品库存。

未来职责：

- 订单创建、查询、状态流转和取消。
- 协调用户、商品等服务完成下单流程。
- 后续根据需要通过消息队列处理异步订单事件。

### `cloud-common`

当前是普通 Java 共享库，不包含 Spring Boot 启动类，也不监听端口。已包含公共 `UserDTO` 和 `security/JwtTokenCodec`。JWT 编解码器统一签发、验签及 `userId` Claim 规则，供用户服务与 Gateway 共同使用。

未来职责：

- 存放稳定、通用、与具体业务无关的基础类型或工具。
- 存放各服务共同遵守的基础约定。
- 不存放用户、商品或订单的具体业务实现，防止共享模块演变为新的单体应用。

## 四、当前已完成

### v0.1：项目骨架

- Maven 父工程和统一依赖版本管理。
- `cloud-gateway`、`user-service`、`product-service`、`order-service`、`cloud-common` 模块拆分。
- 网关、用户、商品和订单服务的独立 Spring Boot 启动类。
- 各服务的基础 `application.yml`，包括应用名称和端口。
- 四个可启动服务的最小 Spring 上下文测试。
- `README.md`、`AI_CONTEXT.md` 和 `.gitignore`。

### v0.2：Nacos 服务注册发现

- 父工程引入 Spring Cloud Alibaba 统一依赖管理。
- `user-service`、`product-service`、`order-service` 引入 Nacos Discovery。
- 三个业务服务启用服务注册发现，启动后自动注册到 Nacos。
- 支持通过 `NACOS_SERVER_ADDR`、`NACOS_GROUP`、`NACOS_NAMESPACE` 环境变量覆盖默认注册配置。
- 测试环境关闭实际注册，并验证各服务名称及默认 Nacos 地址配置。
- v0.2 阶段只完成服务发现基础能力，当时尚无跨服务调用。

### v0.3：Gateway 网关

- `cloud-gateway` 接入 Nacos Discovery，并注册为 `cloud-gateway`。
- 引入 Spring Cloud LoadBalancer，通过 `lb://服务名` 解析 Nacos 中的可用实例。
- 配置用户、商品和订单三条路径路由，并移除公共 API 前缀后转发。
- 添加路由定义与 Nacos Discovery 属性测试，测试期间关闭实际注册网络动作。
- Gateway 网关和服务发现路由基础能力已完成。

### v0.4：OpenFeign 服务间通信

- `cloud-common` 新增公共 `UserDTO`，只表达跨服务传输契约，不包含数据库实体。
- `user-service` 新增 `GET /users/{id}` 演示查询接口。
- `order-service` 引入 OpenFeign 和 LoadBalancer，并启用 Feign 客户端扫描。
- 新增 `UserClient`，使用 `user-service` 服务名经 Nacos 发现实例，没有写死 URL。
- 新增 `GET /remote/users/{id}` 通信演示入口，委托 `UserClient` 查询用户，不包含订单业务。
- 新增用户接口测试、Feign 客户端装配测试和远程调用委托测试。

### v0.5：用户服务业务化

- `user-service` 引入 MyBatis-Plus Spring Boot 3 Starter、MySQL Driver、Lombok 和 Spring Security Crypto。
- 新增 `sys_user` 建库建表脚本，包含用户字段、主键和用户名唯一索引。
- 建立 Entity、Mapper、Service、Controller、DTO、VO 分层结构。
- 实现 `POST /users/register`，包含参数校验、用户名唯一检查和 BCrypt 密码哈希。
- 实现基于 MySQL 的 `GET /users/{id}`，替换 v0.4 的演示数据。
- 统一处理参数错误、用户名冲突和用户不存在响应。
- 保留 `displayName` 输出字段，兼容订单服务现有 OpenFeign `UserDTO` 契约。
- 新增 Service 业务测试、Controller 接口测试；上下文测试使用仅限测试的 H2 内存数据源，不依赖本机 MySQL。

### v0.6：商品服务业务化

- `product-service` 引入 MyBatis-Plus Spring Boot 3 Starter、MySQL Driver、Lombok 和参数校验依赖。
- 新增独立 `cloudmall_product` 数据库和 `product` 表脚本，包含商品字段及分类、状态索引。
- 建立 Entity、Mapper、Service、Controller、DTO、VO 分层结构。
- 实现 `GET /products/{id}` 商品详情查询和商品不存在响应。
- 实现 `GET /products/list` 基础商品列表查询。
- 实现 `POST /products` 新增商品，包含价格、库存、分类、状态等参数校验。
- 新增 Service、Controller 与上下文测试；测试使用 H2，不要求真实 MySQL 在线。

### v0.7：订单服务业务化

- `order-service` 引入 MyBatis-Plus、MySQL Driver、Lombok 和参数校验，保留已有 OpenFeign 能力。
- 新增独立 `cloudmall_order` 数据库与 `orders` 表脚本，订单号具有唯一索引。
- 建立 Entity、Mapper、Service、Controller、DTO、VO、Client 分层结构。
- 新增 `ProductClient`，与 `UserClient` 一起通过 Nacos 服务发现调用商品、用户服务。
- 实现 `POST /orders`：远程获取用户及商品信息、计算总金额、保存商品快照和订单。
- 实现 `GET /orders/{id}` 订单查询及订单不存在响应。
- 明确不执行库存扣减，不调用任何商品写接口。
- 新增 Service、Controller 与双 Feign 客户端装配测试；测试使用 H2 和 Mock 客户端。

### v0.8：商品 Redis 缓存

- `product-service` 引入 Spring Data Redis，并配置 Redis 连接参数。
- `GET /products/{id}` 实现 Cache-Aside：Redis 命中直接返回，未命中查询 MySQL 并回填缓存。
- 缓存 Key 固定为 `product:detail:{id}`，Value 为商品 VO 的 JSON，默认 TTL 为 10 分钟。
- Redis 读取、写入或反序列化失败时回退到 MySQL，缓存故障不阻断商品查询。
- 新增缓存读写、TTL、损坏数据清理、缓存命中和未命中测试；测试不依赖真实 Redis。

### v0.9：RabbitMQ 订单异步消息

- `order-service` 引入 Spring AMQP 并配置 RabbitMQ 连接。
- 声明 `order.exchange`、`order.queue` 和 `order.created` 路由绑定。
- 订单事务提交后发送包含 `orderId`、`userId`、`messageType` 的 JSON 消息。
- 消费者监听 `order.queue` 并打印订单创建消息消费结果。
- 新增拓扑、生产者、消费者以及订单创建事件发布测试；测试不依赖真实 RabbitMQ。

### v0.10：JWT 登录与 Gateway 鉴权

- 父工程统一管理 JJWT 0.13.0，用户服务与 Gateway 引入运行时依赖。
- `cloud-common` 新增共享 `JwtTokenCodec`，统一 HS256 签发、验签、issuer、过期时间和 `userId` Claim。
- 用户服务新增 `POST /users/login`，查询用户并使用 BCrypt 校验密码，成功返回 JWT。
- Gateway 新增全局 JWT 过滤器；Token 缺失或非法返回 401，合法时写入可信 `X-User-Id`。
- 登录和注册为匿名路径；受保护请求会移除客户端伪造的身份头。
- 新增登录 Service/Controller 测试以及 Gateway 缺失、非法、合法 Token 和匿名路径测试。

### v0.11：Docker 化部署

- 新增根目录 `docker-compose.yml`，统一编排 MySQL、Redis、RabbitMQ、Nacos 和四个 Spring Boot 服务。
- 为 `cloud-gateway`、`user-service`、`product-service`、`order-service` 分别新增多阶段构建 Dockerfile。
- 四个服务与基础设施统一加入 `cloudmall-network`，通过 Compose 服务名和 Nacos 服务发现完成容器间通信。
- MySQL 首次启动时自动执行三个现有建表脚本，初始化用户、商品和订单独立数据库。
- 新增持久化数据卷、基础设施健康检查和服务启动依赖，支持一键启动环境。
- 更新 README，记录 Docker 环境要求、启动步骤和全部服务访问地址。

> 中文注释：Feign 将远程 HTTP 调用声明为 Java 接口，统一请求映射和 DTO 解析；配合 Nacos 与 LoadBalancer 后，调用方只关心稳定的服务名和契约，不需要管理动态实例地址。

> 中文注释：服务实例地址会随部署、重启和扩容变化。注册中心集中维护实例地址与健康状态，使其他组件未来可以通过稳定的服务名发现可用实例，而不必维护容易失效的固定 IP。

验证命令：

```bash
mvn test
```

最近一次 v0.11 验证结果：Maven Reactor 六个模块全部成功，共四十二个测试通过，失败和错误均为 0；`mvn -DskipTests clean package` 成功生成四个包含 `BOOT-INF` 的 Spring Boot 可执行 JAR；SnakeYAML 成功解析 Compose 文件并识别八个服务（2026-08-20）。当前验证环境未安装 Docker CLI，因此未执行 `docker compose config`、镜像构建和容器联调，需在具备 Docker Compose v2 的环境中补充运行验证。

## 五、当前未实现

- Nacos 配置中心（当前只使用 Discovery，不包含 Config）。
- RabbitMQ 可靠投递、发送重试、死信队列和失败补偿。
- 分布式事务与 Seata。
- 分布式锁。
- OAuth2。
- RBAC 权限模型。
- Redis Token 状态管理。
- 单点登录（SSO）。
- Refresh Token。
- 秒杀业务。
- Elasticsearch 商品搜索。
- 库存扣减与库存预占。
- 支付业务。
- 自动化数据库迁移工具（当前建表脚本需手动执行）。

> 中文注释：以上内容是有意保留的后续阶段范围，不是遗漏。在对应版本任务开始前，不应提前添加相关依赖、配置或占位业务接口。

## 六、后续路线

### v0.2：Nacos（已完成）

- 已引入 Spring Cloud Alibaba 依赖管理。
- 已为三个业务服务接入 Nacos 服务注册与发现。
- 已支持通过环境变量配置 Nacos 地址、分组和命名空间。
- `cloud-gateway` 已在 v0.3 接入服务发现能力。

### v0.3：Gateway（已完成）

- 已配置 Gateway 基于服务名的三条路由规则。
- 已验证路由定义、路径匹配、前缀移除和 Nacos 配置加载。
- v0.3 阶段下游业务接口尚未实现，因此当时未进行真实业务请求验证。
- 认证、限流等高级能力仍保留到后续阶段。

### v0.4：OpenFeign（已完成）

- 已添加公共用户 DTO 和用户查询演示接口。
- 已由订单服务通过 OpenFeign、LoadBalancer 和 Nacos 调用用户服务。
- v0.4 阶段尚未接入数据库和订单业务，仅验证服务间通信链路。

### v0.5：用户服务（已完成）

- 已接入 MySQL、MyBatis-Plus、MySQL Driver 和 Lombok。
- 已实现用户注册、用户名唯一校验、BCrypt 密码存储和用户查询。
- 已建立用户服务独立数据库及规范分层。

### v0.6：商品服务（已完成）

- 已接入独立 MySQL 商品库、MyBatis-Plus、MySQL Driver 和 Lombok。
- 已实现商品详情、列表查询和新增商品接口。
- 当前库存仅作为商品字段，缓存、搜索、秒杀和库存扣减仍留待后续阶段。

### v0.7：订单服务（已完成）

- 已接入独立 MySQL 订单库、MyBatis-Plus、MySQL Driver 和 Lombok。
- 已实现订单创建、订单查询及用户/商品 Feign 业务调用。
- 当前只创建状态为 0 的订单，库存、支付和更完整的状态流转留待后续阶段。

### v0.8：商品 Redis 缓存（已完成）

- 已引入 Spring Data Redis 并支持通过环境变量配置连接和 TTL。
- 已实现商品详情 Cache-Aside 查询与 Redis 故障回退。
- 当前没有实现分布式锁、缓存预热或缓存空值，相关并发与缓存治理能力留待后续阶段。

### v0.9：RabbitMQ 订单消息（已完成）

- 已引入 Spring AMQP，完成订单消息 Exchange、Queue 和 RoutingKey 配置。
- 已实现事务提交后的订单创建消息生产，以及 `order.queue` 消费日志。
- 当前只验证异步通信基础，不执行库存扣减、支付或跨资源分布式事务。

### v0.10：JWT 认证（已完成）

- 已实现用户登录、JWT 签发、Gateway 验签和用户身份头传递。
- 当前是无状态单访问令牌方案，不包含 OAuth2、RBAC、Redis Token、单点登录或 Refresh Token。

### v0.11：Docker 部署（已完成）

- 已为四个 Spring Boot 服务提供独立 Dockerfile，并通过多阶段构建生成精简运行镜像。
- 已使用 Docker Compose 编排应用、数据库、缓存、消息队列和注册中心。
- 已通过统一桥接网络、服务名 DNS 和 Nacos 服务发现配置容器间通信。
- 已支持一条命令构建并启动完整环境，且不改变任何业务代码。

## 新会话接手约定

1. 先阅读本文件、`README.md` 和根目录 `pom.xml`。
2. 检查实际文件与 `mvn test` 结果，不只依赖文档描述。
3. 一次只完成用户明确指定的版本阶段，不提前扩展后续功能。
4. 新增基础设施前先确认版本兼容性，并由父工程统一管理版本。
5. 完成开发后更新本文档中的当前版本、已完成内容、未实现内容和验证结果。
