# CloudMall AI 开发上下文

> 中文说明：本文档是 CloudMall 项目的长期开发上下文。开启新会话时，应先阅读本文档和 `README.md`，再检查实际代码，避免重复实现或超出当前阶段范围。

## 项目概览

- **项目名称：** CloudMall
- **项目定位：** 基于 Spring Cloud 的微服务商城系统 Demo
- **当前版本：** v0.4 OpenFeign 服务间通信阶段
- **当前状态：** 网关和三个业务服务会自动注册到 Nacos；Gateway 已实现服务发现路由；订单服务可通过 OpenFeign 和 Nacos 调用用户查询接口。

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
- Maven 3，多模块工程

父工程坐标为：`com.cloudmall:cloud-mall:1.0.0-SNAPSHOT`。

根目录 `pom.xml` 统一管理 Java 版本、Spring Boot BOM、Spring Cloud BOM、Spring Cloud Alibaba BOM 和 Maven 插件版本。`.mvn/maven.config` 将 Maven 本地依赖缓存放在项目的 `.mvn/repository` 中，以适配当前开发环境；该缓存目录已加入 `.gitignore`。

## 三、当前模块

### `cloud-gateway`

当前是独立启动的 Spring Cloud Gateway 应用，默认端口为 `8080`，启动后以 `cloud-gateway` 注册到 Nacos。

已配置路由：

- `/api/user/**` → `lb://user-service`
- `/api/product/**` → `lb://product-service`
- `/api/order/**` → `lb://order-service`

三条路由均使用 `StripPrefix=2`，例如 `/api/user/profile` 转发给用户服务时路径为 `/profile`。`lb://` 目标通过 Nacos Discovery 获取实例，再由 Spring Cloud LoadBalancer 选择实例。

未来职责：

- 作为系统统一访问入口。
- 根据请求路径将流量转发到各业务服务。
- 后续承载统一认证、跨域、限流、日志追踪等网关层能力。

> 中文注释：Gateway 为多个微服务提供统一 API 入口，并理解服务发现、路由和应用层过滤器。Nginx 是独立的通用反向代理，更侧重静态资源、TLS 和高性能流量转发；二者可以分层配合，而不是互相替代。

### `user-service`

当前是独立启动的 Spring Boot Web 应用，默认端口为 `8081`，启动后以 `user-service` 注册到 Nacos。已提供 `GET /users/{id}`，返回无数据库的演示 `UserDTO`。

未来职责：

- 用户注册、登录和用户资料管理。
- 用户身份及账户相关业务。
- 向其他服务提供明确的用户服务契约。

### `product-service`

当前是独立启动的 Spring Boot Web 应用，默认端口为 `8082`，启动后以 `product-service` 注册到 Nacos。

未来职责：

- 商品信息、分类、上下架和库存相关能力。
- 提供商品查询与维护接口。
- 保持商品领域数据和逻辑的独立性。

### `order-service`

当前是独立启动的 Spring Boot Web 应用，默认端口为 `8083`，启动后以 `order-service` 注册到 Nacos。已启用 OpenFeign，并通过 `UserClient` 按服务名调用 `user-service`。`GET /remote/users/{id}` 仅用于验证远程调用链路，不是订单业务。

未来职责：

- 订单创建、查询、状态流转和取消。
- 协调用户、商品等服务完成下单流程。
- 后续根据需要通过消息队列处理异步订单事件。

### `cloud-common`

当前是普通 Java 共享库，不包含 Spring Boot 启动类，也不监听端口。已包含用户服务与调用方共同使用的 `UserDTO`。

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
- 服务发现基础能力已就绪，但当前没有任何跨服务调用。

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

> 中文注释：Feign 将远程 HTTP 调用声明为 Java 接口，统一请求映射和 DTO 解析；配合 Nacos 与 LoadBalancer 后，调用方只关心稳定的服务名和契约，不需要管理动态实例地址。

> 中文注释：服务实例地址会随部署、重启和扩容变化。注册中心集中维护实例地址与健康状态，使其他组件未来可以通过稳定的服务名发现可用实例，而不必维护容易失效的固定 IP。

验证命令：

```bash
mvn test
```

最近一次 v0.4 验证结果：Maven Reactor 六个模块全部成功，六个测试通过，失败和错误均为 0（2026-08-20）。

## 五、当前未实现

- Nacos 配置中心（当前只使用 Discovery，不包含 Config）。
- 数据库、数据源、表结构和 ORM。
- Redis 缓存。
- 消息队列（MQ）。
- 订单业务与支付业务。
- 商品业务接口与正式用户业务逻辑。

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
- 下游业务接口尚未实现，因此未进行真实业务请求验证。
- 认证、限流等高级能力仍保留到后续阶段。

### v0.4：OpenFeign（已完成）

- 已添加公共用户 DTO 和用户查询演示接口。
- 已由订单服务通过 OpenFeign、LoadBalancer 和 Nacos 调用用户服务。
- 当前没有数据库和订单业务，仅验证服务间通信链路。

### v0.5：商品服务

- 设计商品领域模型和接口契约。
- 实现商品管理与查询的最小业务闭环。
- 根据明确需求再规划库存能力。

### v0.6：订单服务

- 设计订单领域模型、状态和接口契约。
- 实现创建与查询订单的最小业务闭环。
- 明确跨服务调用边界，再评估是否引入 MQ 处理异步事件。

## 新会话接手约定

1. 先阅读本文件、`README.md` 和根目录 `pom.xml`。
2. 检查实际文件与 `mvn test` 结果，不只依赖文档描述。
3. 一次只完成用户明确指定的版本阶段，不提前扩展后续功能。
4. 新增基础设施前先确认版本兼容性，并由父工程统一管理版本。
5. 完成开发后更新本文档中的当前版本、已完成内容、未实现内容和验证结果。
