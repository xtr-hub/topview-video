# 贡献指南

感谢你关注 Video Management System。本项目不是基于 Spring Boot/MyBatis 的常规业务项目，而是自研了 IOC 容器、ORM 框架、Web 路由和业务服务，因此提交代码时需要同时注意业务逻辑和自研框架约定。

## 1. 项目模块职责

提交改动前，请先确认改动应该放在哪个 Maven 模块中。

```text
video-management/
├── my-spring-boot/     # 自研 IOC 容器、Bean 生命周期、Web 路由、过滤器链、静态资源服务
├── conn-database/      # 自研 ORM、Mapper 代理、SQL 注解、事务模板、数据库连接池配置
├── video-common/       # 通用返回对象、JWT、加密、分页、常量等公共工具
├── video-pojo/         # Entity、DTO、VO 等数据对象
└── video-server/       # 视频平台业务服务、Controller、Service、Mapper、配置、定时任务
```

### 模块改动原则

- 修改业务接口、业务逻辑、缓存逻辑时，优先改 `video-server`。
- 新增实体、请求 DTO、响应 VO 时，放入 `video-pojo`。
- 通用工具、统一响应结构、JWT 或加密逻辑放入 `video-common`。
- 不要把业务逻辑写进 `my-spring-boot` 或 `conn-database`。
- 只有在确实需要扩展框架能力时，才修改 `my-spring-boot` 或 `conn-database`。

## 2. 本地开发与验证

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+
- Redis 5.0+

### 构建项目

```bash
mvn clean package
```

### 本地启动

```bash
cd video-server/target
java -jar video-server-1.0-SNAPSHOT.jar
```

服务默认监听 `8086` 端口。

### 配置位置

- MySQL 连接配置：`conn-database/src/main/resources/hikari.properties`
- Redis 配置：`video-server/src/main/java/com/topview/config/RedissonConfig.java`
- 日志配置：`video-server/src/main/resources/logging.properties`
- Docker Compose 配置：`docker-compose.yml`

修改配置项、环境变量或启动方式时，需要同步更新 `README.md`。

## 3. 接口开发流程

新增或调整业务接口时，请按以下顺序开发，避免遗漏对象和文档。

### 3.1 Controller

Controller 位于：

```text
video-server/src/main/java/com/topview/controller/
```

新增接口时需要注意：

- 路由风格与已有 Controller 保持一致。
- 需要登录态的接口应经过 Token 认证过滤器。
- Controller 只负责参数接收、简单校验和调用 Service，不应直接写 SQL 或 Redis 细节。
- 返回值应使用项目已有的统一响应结构，不要返回零散字符串或裸对象。

### 3.2 Service

Service 位于：

```text
video-server/src/main/java/com/topview/server/
```

Service 负责业务规则，例如：

- 用户登录、注册、权限判断
- 视频上传、审核、分页、推荐
- 评论、点赞、收藏、关注
- 优惠券领取、库存扣减
- 通知创建、读取状态维护

业务逻辑应集中在 Service，Controller 和 Mapper 不应承载复杂业务规则。

### 3.3 Mapper

Mapper 位于：

```text
video-server/src/main/java/com/topview/mapper/
```

使用项目自研 ORM 时，请遵守已有注解 SQL 风格：

- 简单 SQL 直接写在 Mapper 注解中。
- 动态 SQL 使用项目已有 Provider 方式。
- SQL 参数名要和方法参数保持清晰对应。
- 不要在 Service 中拼接未经校验的 SQL 字符串。

### 3.4 DTO / VO / Entity

数据对象位于：

```text
video-pojo/src/main/java/com/topview/entity/
video-pojo/src/main/java/com/topview/dto/
video-pojo/src/main/java/com/topview/vo/
```

约定：

- Entity 对应数据库表结构。
- DTO 用于接收请求参数。
- VO 用于返回前端展示数据。
- 不要直接把包含敏感字段的 Entity 返回给前端，例如密码、加密盐、内部状态字段等。

### 3.5 接口文档

新增或修改接口后，需要同步更新：

```text
docs/api/index.md
docs/api/openapi.yaml
```

如果涉及接口版本 JSON，也需要更新 `docs/api/api_v*.json` 中对应版本。

## 4. 数据库变更规范

数据库建表和字段说明维护在：

```text
docs/reference/schema.md
```

涉及数据库变更时必须同步更新该文件，包括：

- 新增表
- 新增字段
- 修改字段类型
- 新增索引
- 调整默认值
- 调整唯一约束或外键关系

### 数据库设计建议

- 表名、字段名与现有命名风格保持一致。
- 高频查询字段需要考虑索引，例如用户 ID、视频 ID、状态字段、创建时间。
- 金额、库存、优惠券等字段需要明确是否允许为空以及默认值。
- 逻辑删除字段、状态字段要在文档中说明取值含义。
- 修改已有字段时，要考虑已有 Mapper SQL、缓存结构和前端展示是否受影响。

## 5. Redis 与缓存约定

本项目大量使用 Redis 支撑登录态、视频详情、点赞、收藏、关注、观看历史、优惠券库存和异步缓存重建。

改动缓存逻辑时需要检查：

- Redis Key 命名是否与现有常量或工具类一致。
- 缓存过期时间是否合理。
- 数据库更新后是否需要删除或重建缓存。
- 是否存在缓存击穿、缓存穿透或缓存雪崩风险。
- 使用分布式锁时是否有明确释放逻辑。
- Pub/Sub 异步重建逻辑是否会重复消费或漏消费。

### 常见场景处理

- 修改视频详情、审核状态、点赞数等会影响视频展示的数据时，需要处理视频详情缓存。
- 修改用户信息时，需要检查用户信息缓存、Token 解析逻辑和前端展示字段。
- 修改点赞、收藏、关注时，需要同时考虑 Redis 集合/ZSet 和数据库最终一致性。
- 修改优惠券领取逻辑时，需要重点检查库存扣减、重复领取和并发安全。

## 6. 自研框架改动规范

### IOC 容器

`my-spring-boot` 中包含组件扫描、依赖注入、Bean 创建、三级缓存和生命周期相关逻辑。

修改前需要确认：

- 是否会影响已有 `@Component`、`@Autowired`、`@Bean` 使用方式。
- 是否会破坏循环依赖处理。
- 是否会改变 Bean 初始化顺序。
- 是否需要更新 `docs/guides/ioc-guide.md`。

### ORM 框架

`conn-database` 中包含 Mapper 代理、注解 SQL、动态 SQL、结果集映射和事务模板。

修改前需要确认：

- 是否兼容现有 Mapper 注解。
- 是否影响参数绑定规则。
- 是否影响事务提交和回滚。
- 是否需要更新 `docs/guides/orm-guide.md`。

框架层改动必须尽量小，避免为了单个业务接口引入通用框架行为变化。

## 7. 文档维护要求

不同类型改动需要更新对应文档：

| 改动类型 | 需要更新的文档 |
|----------|----------------|
| 新增或修改接口 | `docs/api/index.md`、`docs/api/openapi.yaml` |
| 数据库表结构变化 | `docs/reference/schema.md` |
| IOC 使用方式变化 | `docs/guides/ioc-guide.md` |
| ORM 使用方式变化 | `docs/guides/orm-guide.md` |
| 架构或模块职责变化 | `docs/reference/architecture.md` |
| 前后端联调方式变化 | `docs/guides/frontend-integration.md` |
| 启动、部署、环境变量变化 | `README.md` |

文档应写清楚实际行为，不要只写“优化”“调整”“修复”等模糊描述。

## 8. 提交前检查清单

提交 Pull Request 前，请至少完成以下检查：

- [ ] `mvn clean package` 可以通过。
- [ ] 新增接口已完成 Controller、Service、Mapper、DTO/VO 的必要改动。
- [ ] 数据库变更已同步更新 `docs/reference/schema.md`。
- [ ] 接口变更已同步更新 API 文档。
- [ ] 缓存相关改动已考虑缓存删除、重建或过期策略。
- [ ] 没有提交本地 IDE 配置、临时文件、日志文件、编译产物。
- [ ] 没有提交密码、Token、数据库连接串等敏感信息。

## 9. Commit Message 规范

建议使用语义化提交信息：

```text
<type>(scope): <subject>
```

示例：

```text
feat(video): add video audit endpoint
fix(cache): rebuild video detail cache after update
docs(api): update coupon endpoints
refactor(orm): simplify mapper parameter binding
```

常用类型：

| 类型 | 含义 |
|------|------|
| `feat` | 新增功能 |
| `fix` | 修复问题 |
| `docs` | 文档更新 |
| `refactor` | 重构，不改变外部行为 |
| `test` | 测试相关 |
| `chore` | 构建、依赖、配置等杂项 |

scope 建议使用模块或业务名，例如：

- `ioc`
- `orm`
- `user`
- `video`
- `comment`
- `coupon`
- `cache`
- `api`
- `docker`

## 10. 不建议的改动

以下改动通常不建议直接提交：

- 为了单个接口大范围重构框架层。
- 在 Controller 中直接访问数据库或 Redis。
- 将业务 DTO/VO 混入 Entity。
- 提交 `target/`、日志、临时文件或本地 IDE 配置。
- 在文档中加入无法运行或未经验证的启动命令。
- 在仓库中硬编码真实账号、密码、Token、服务器地址。

如果改动范围较大，建议先开 Issue 说明目标、影响范围和迁移方式，再开始实现。
