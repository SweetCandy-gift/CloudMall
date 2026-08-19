# CloudMall

CloudMall 是一个基于 Java 17、Spring Boot 3 和 Spring Cloud 的 Maven 多模块微服务项目。当前版本为 v0.4，已接入 Nacos、Gateway 和 OpenFeign 服务间通信。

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
| `cloud-gateway` | API 统一入口，通过 Nacos 发现并路由业务服务 | 8080 |
| `user-service` | 提供演示用户查询接口，启动后注册到 Nacos | 8081 |
| `product-service` | 商品领域服务骨架，启动后注册到 Nacos | 8082 |
| `order-service` | 通过 OpenFeign 调用用户服务，启动后注册到 Nacos | 8083 |
| `cloud-common` | 跨模块共享的 DTO、基础类型和工具 | 不启动 |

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
| `/api/product/**` | `product-service` | `/api/product/list` → `/list` |
| `/api/order/**` | `order-service` | `/api/order/detail` → `/detail` |

启动网关：

```bash
mvn -pl cloud-gateway spring-boot:run
```

商品与订单业务接口仍未实现；当前仅有用户查询和 Feign 通信演示接口。

## OpenFeign 服务间调用

微服务之间通常需要通过 HTTP 协作。OpenFeign 用声明式 Java 接口描述远程契约，减少重复的请求构造、地址拼接和响应解析代码。`UserClient` 只声明服务名 `user-service`，没有固定 URL；OpenFeign 通过 Spring Cloud LoadBalancer 从 Nacos 获取可用用户服务实例。

v0.4 提供以下最小通信链路：

| 入口 | 说明 |
| --- | --- |
| `GET user-service:8081/users/{id}` | 返回无数据库的演示用户 DTO |
| `GET order-service:8083/remote/users/{id}` | 订单服务通过 `UserClient` 调用用户服务 |
| `GET localhost:8080/api/user/users/{id}` | 通过 Gateway 直接访问用户查询接口 |
| `GET localhost:8080/api/order/remote/users/{id}` | 通过 Gateway 触发订单服务的 Feign 调用链路 |

例如，在 Nacos、用户服务、订单服务和网关均启动后访问：

```bash
curl http://localhost:8080/api/order/remote/users/1
```

返回的 `UserDTO` 包含 `id`、`username` 和 `displayName`。当前数据是根据 ID 生成的演示数据，不涉及数据库或真实用户业务。

## 构建与测试

```bash
mvn test
```

测试会关闭实际 Nacos 注册，因此执行 `mvn test` 时不要求 Nacos Server 在线。正常启动业务服务时注册功能默认开启。

## 当前阶段边界

当前已实现 Nacos 服务注册发现、Gateway 服务发现路由和 OpenFeign 服务间通信。暂未实现 Nacos 配置中心、Redis、消息队列、数据库持久化、订单业务和支付业务。
