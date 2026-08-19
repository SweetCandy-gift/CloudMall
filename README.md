# CloudMall

CloudMall 是一个基于 Java 17、Spring Boot 3 和 Spring Cloud 的 Maven 多模块微服务项目。当前版本为 v0.2，已在项目骨架上接入 Nacos 服务注册与发现。

## 为什么拆分微服务

用户、商品和订单属于不同的业务能力，它们的变化频率、资源压力和发布节奏并不相同。拆分后，每个服务可以独立开发、测试、部署和扩容，并通过网关形成统一入口；`cloud-common` 只承载真正通用的代码，避免服务之间直接依赖彼此的实现。

## 为什么需要服务注册发现

微服务实例的地址会随着部署、重启和扩容动态变化。如果由调用方维护固定 IP，配置容易过期且难以扩展。Nacos 作为服务注册中心，负责保存可用实例及其健康状态，使服务和后续网关可以通过服务名发现实例，而不必绑定具体地址。

## 模块

| 模块 | 说明 | 默认端口 |
| --- | --- | --- |
| `cloud-gateway` | API 网关与统一入口 | 8080 |
| `user-service` | 用户领域服务骨架，启动后注册到 Nacos | 8081 |
| `product-service` | 商品领域服务骨架，启动后注册到 Nacos | 8082 |
| `order-service` | 订单领域服务骨架，启动后注册到 Nacos | 8083 |
| `cloud-common` | 跨模块共享的基础类型和工具 | 不启动 |

## Nacos 服务注册

启动业务服务前，需要保证 Nacos Server 可通过 `127.0.0.1:8848` 访问。三个服务默认注册到 `DEFAULT_GROUP`，服务名分别来自各自的 `spring.application.name`。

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

## 构建与测试

```bash
mvn test
```

测试会关闭实际 Nacos 注册，因此执行 `mvn test` 时不要求 Nacos Server 在线。正常启动业务服务时注册功能默认开启。

## 当前阶段边界

当前只实现 Nacos 服务注册与发现基础能力。暂未实现 Nacos 配置中心、Gateway 路由、Feign 远程调用、Redis、消息队列、业务接口和数据库持久化，这些能力将在后续版本按计划逐步加入。
