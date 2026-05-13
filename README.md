# Video Management System

> 一个从零构建的 Java Web 应用框架 + 完整的视频管理平台

**从零手写实现 Spring 风格 IOC 容器、MyBatis 风格 ORM 框架，并在此基础上构建了一套功能完整的视频管理系统。** 所有核心框架代码均为手写，不依赖 Spring、MyBatis 等第三方框架。

## 项目简介

本项目是一个多模块的 Java Web 应用，包含轻量级数据库 ORM 框架、自研的 Spring 风格 IOC 容器以及完整的视频管理系统。所有核心组件均为手写实现，深入理解 Spring 和 MyBatis 的设计原理。

**核心特性：**

### 自研框架层
- **自研 IOC 容器**：支持 `@Component`/`@Service`/`@Controller` 组件扫描、`@Autowired` 字段注入、`@Bean`/`@Configuration` 配置类管理、循环依赖检测、单例缓存
- **拓扑排序启动**：CONFIG Bean 通过 Kahn 算法自动推导依赖顺序，确保 `@Bean` 方法按正确依赖链执行
- **自研 ORM 框架**：接口代理方式开发 Mapper，注解驱动 SQL（`@Select`/`@Insert`/`@Update`/`@Delete`），动态 SQL Provider，`@Entity`/`@Column` 字段映射，自动结果集映射（支持下划线转驼峰），事务模板方法
- **Web 框架**：基于 JDK HttpServer 实现，支持 RESTful 路由、查询参数/路径参数/JSON Body/multipart-formdata 参数绑定、自动类型转换、过滤器链、静态资源服务
- **定时任务调度**：`@Task` 注解驱动，每个任务独立守护线程循环执行，支持自定义间隔

### 业务功能层
- **用户认证**：手机号+验证码登录（自动注册）、用户名+密码登录、JWT Token 认证、Redis Token 缓存
- **密码安全**：HMAC-SHA256 哈希加密（盐值 + 迭代，BCrypt 风格）
- **视频管理**：MP4 文件上传（手动解析 mvhd box 获取时长）、列表分页（Redis ZSet 按最新/热门/点赞排序）、详情查询（Redis Hash 缓存 + DB 降级）、删除/更新（级联操作）
- **推荐算法**：用户分组 + 排除最近观看 + ZSet 排序 + DB 补全
- **评论系统**：发表/回复/列表分页/点赞/删除，支持嵌套评论，视频评论数联动
- **点赞/收藏**：Redis Set 实现，幂等控制
- **关注系统**：关注/取关/关注列表/粉丝列表/状态查询，Redis RSet 缓存，关注通知
- **观看历史**：Redis RScoredSortedSet 按时间戳排序，30 天 TTL，分页查询
- **优惠券系统**：抢购/库存控制/重复领取拦截/过期检查/用户优惠券列表
- **缓存系统**：Redis Pub/Sub 异步重建 + 分布式锁 + 线程池，分页排序缓存 + 详情 Hash 缓存 + 播放量 Map 计数器
- **播放量统计**：`@Task` 定时任务每 100 秒同步 Redis 计数到 DB，RBatch 保证原子性
- **管理员功能**：全局统计、视频审核、用户角色管理、评论审核

## 快速开始

### 环境要求

- JDK 17 或更高版本
- Maven 3.8+
- MySQL 8.0+
- Redis 5.0+

### 构建步骤

1. 克隆项目并编译
```bash
git clone <repository-url>
cd video-management
mvn clean package
```

2. 创建数据库并执行 [建表语句](docs/reference/schema.md)

3. 修改配置
   - 数据库：`conn-database/src/main/resources/hikari.properties`
   - Redis：`video-server/src/main/java/com/topview/config/RedissonConfig.java`

4. 启动服务
```bash
cd video-server/target
java -jar video-server-1.0-SNAPSHOT.jar
```

服务默认监听 **8086** 端口。

## 模块结构

```
video-management/
├── conn-database/      # 轻量级数据库 ORM 框架
│   ├── 注解层           # @Select/@Insert/@Update/@Delete + Provider 系列
│   ├── 核心层           # SqlSession/SqlExecutor/MapperProxy/DatabaseManager
│   └── 绑定层           # MapperRegistry/MapperMethod/ParamNameResolver
├── my-spring-boot/     # 自研 Spring 风格 IOC 容器
│   ├── 容器层           # ApplicationContext/BeanFactory/DefaultListableBeanFactory
│   ├── Web 层           # AbstractHandler/AbstractController/StaticResourceHandler
│   └── 工具层           # MultipartParser/JsonUtil/RouteFilter
├── video-common/       # 公共工具模块
│   └── Result/PageResult/JwtUtil/CodeUtil/FileUtil/ThreadLocal上下文
├── video-pojo/         # 数据对象模块
│   ├── Entity          # 数据库实体类（@Entity/@Column 标注）
│   ├── DTO             # 数据传输对象
│   └── VO              # 视图展示对象
└── video-server/       # Web 服务模块（主入口）
    ├── Controller      # 8 个控制器，40+ 个 API 接口
    ├── Service         # 11 个服务接口及实现
    ├── Mapper          # 8 个 Mapper 接口及实现
    ├── Provider        # 7 个动态 SQL Provider
    ├── Config          # Redisson/Database/Async 配置
    ├── Filter          # Token 认证过滤器
    ├── Task            # 播放量定时同步任务
    └── Listener        # Redis Pub/Sub 缓存重建监听
```

## 系统架构

### 启动流程

```
Main.main()
  └─ SpringApplication.run(Main.class, args)
       ├─ AnnotationConfigApplicationContext.refresh()
       │    ├─ ClassPathBeanDefinitionScanner.scanBean()     // 扫描文件系统，发现所有 @Component/@Service/@Controller
       │    └─ DefaultListableBeanFactory.preInstantiateSingletons()
       │         ├─ 拓扑排序 CONFIG Bean（Kahn 算法）         // 确保 @Bean 方法按依赖顺序执行
       │         ├─ 实例化所有 CONFIG Bean                    // 执行 @Bean 方法，注册衍生 Bean
       │         └─ 实例化其他 Bean + @Autowired 字段注入      // 三级缓存解决循环依赖
       ├─ 收集 @Filters 标注的过滤器
       ├─ 启动 @Task 标注的定时任务（独立守护线程）
       └─ 启动 JDK HttpServer（端口 8086）
            ├─ /uploads/* → StaticResourceHandler
            ├─ /static/*  → StaticResourceHandler
            ├─ /image/*   → StaticResourceHandler
            └─ /*         → AbstractHandler + RouteFilter + TokenFilter
```

### 请求处理流程

```
HTTP Request → JDK HttpServer → AbstractHandler
  ├─ RouteFilter: 检查路由是否存在 → 404 直接返回
  ├─ TokenFilter: 检查白名单 → JWT Token 验证 → Redis 校验
  ├─ 路由匹配: HttpUrl(方法 + 路径) → 定位 Controller Method
  ├─ 参数解析:
  │    ├─ Query String → @RequestParam / 基本类型
  │    ├─ Path Variable → @PathVariable
  │    ├─ JSON Body → @RequestBody → Jackson 反序列化
  │    └─ multipart/form-data → MultipartParser 手动解析
  ├─ 类型转换: String → int/long/boolean/...
  ├─ 方法反射调用 → 返回 Result/PageResult
  └─ JSON 序列化 → HTTP Response
```

### 依赖关系

```
video-server (主应用)
  ├── video-common (工具类)
  ├── video-pojo (实体/DTO/VO)
  ├── my-spring-boot (IOC 容器)
  ├── conn-database (ORM)
  ├── Redisson 3.36.0 (Redis 客户端)
  ├── Jackson 2.15.2 (JSON)
  └── SLF4J + Logback (日志)

conn-database
  ├── my-spring-boot
  ├── MySQL Driver 8.0.33
  └── HikariCP 5.0.1
```

## 架构设计亮点

### 缓存架构

系统采用多层次 Redis 缓存策略，在保证性能的同时控制一致性：

| 缓存类型 | Redis 数据结构 | Key 模式 | 说明 |
|---------|---------------|----------|------|
| Token 验证 | RBucket | `token:{token}` → userId | TTL 刷新机制 |
| 视频列表 | RScoredSortedSet | `video:list:{sort}:{groupId}` | 按最新/热门/点赞分组排序 |
| 视频详情 | RMap (Hash) | `video:detail` | 字段级存储，按需加载 |
| 播放计数 | RMap (Hash) | `video:playCount` | 计数器，定时同步到 DB |
| 观看历史 | RScoredSortedSet | `watch:history:{userId}` | 时间戳打分，30 天 TTL |
| 关注关系 | RSet | `following:{userId}` | 集合操作，支持快速判断 |
| 点赞 | RSet | `video:like:{videoId}` | 幂等控制 |
| 收藏 | RSet | `user:collect:{userId}` | 幂等控制 |
| 用户分组 | RBucket | `user:group:{userId}` | 推荐算法分组 |
| 缓存重建 | RTopic (Pub/Sub) | `cache:rebuild` | 异步重建通知 |
| 分布式锁 | RLock | `lock:cache:rebuild:{videoId}` | 防止缓存击穿 |

**缓存重建策略**：
- 缓存未命中时先返回 DB 降级数据，同时通过 Redis Pub/Sub 发布重建消息
- 消费者通过分布式锁确保同一视频不会被并发重建
- 线程池异步执行，不阻塞主请求
- 用户信息变更（用户名/头像）时主动同步视频缓存

### ORM 设计

- **模板方法模式**：`DatabaseManager.executeWithSession()` 封装了 获取连接 → 执行 → commit → rollback → close 的完整生命周期
- **懒加载注册**：Mapper 不在启动时扫描注册，而是在首次 `getMapper()` 调用时才注册，减少启动时间
- **动态 SQL**：通过 `@SelectProvider` 等注解，使用 Java 方法动态拼接 SQL，支持条件查询
- **类型兼容**：自动处理 BigInteger→Long/Integer、Timestamp→LocalDateTime 等类型转换

### IOC 容器设计

- **三级缓存**：singletonObjects（成品） → earlySingletonObjects（半成品） → singletonFactories（工厂）
- **循环依赖**：通过提前暴露半成品引用解决字段注入场景下的循环依赖
- **拓扑排序**：CONFIG Bean 通过 Kahn 算法分析 `@Bean` 方法的参数依赖，确保执行顺序
- **延迟实例化**：非 CONFIG Bean 在扫描完成后统一实例化

### 手动 MP4 解析

不依赖 FFmpeg，通过 `RandomAccessFile` 直接读取 MP4 文件的 mvhd box，解析视频时长。避免了服务器安装额外依赖的复杂度。

## 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 17+ | 开发语言 |
| Maven | 3.9.4 | 构建工具 |
| MySQL | 8.0.33 | 主数据库 |
| HikariCP | 5.0.1 | 数据库连接池 |
| Redis (Redisson) | 3.36.0 | 缓存、Pub/Sub、分布式锁 |
| Jackson | 2.15.2 (+ jsr310) | JSON 序列化/反序列化 |
| SLF4J + Logback | 2.0.9 / 1.4.11 | 日志 |
| JDK HttpServer | 内置 | HTTP 服务器（端口 8086） |
| my-spring-boot (自研) | 1.0-SNAPSHOT | IOC 容器 + Web 框架 |
| conn-database (自研) | 1.0-SNAPSHOT | ORM 框架 |

## 文档

[![ORM](https://img.shields.io/badge/ORM-%E4%BD%BF%E7%94%A8%E6%8C%87%E5%8D%97-blue?style=flat-square)](docs/guides/orm-guide.md)
[![IOC](https://img.shields.io/badge/IOC-%E4%BD%BF%E7%94%A8%E6%8C%87%E5%8D%97-blue?style=flat-square)](docs/guides/ioc-guide.md)
[![API](https://img.shields.io/badge/API-%E6%8E%A5%E5%8F%A3%E6%96%87%E6%A1%A3-green?style=flat-square)](docs/api/index.md)
[![Schema](https://img.shields.io/badge/Schema-%E5%BB%BA%E8%A1%A8%E8%AF%AD%E5%8F%A5-orange?style=flat-square)](docs/reference/schema.md)
[![Guide](https://img.shields.io/badge/Guide-%E5%AF%B9%E6%8E%A5%E6%8C%87%E5%8D%97-purple?style=flat-square)](docs/guides/frontend-integration.md)
[![Bugfix](https://img.shields.io/badge/Bugfix-%E4%BF%AE%E5%A4%8D%E8%AE%B0%E5%BD%95-red?style=flat-square)](docs/reference/bugfix-cache-rebuild-zero-rows.md)
[![DevLog](https://img.shields.io/badge/DevLog-%E5%BC%80%E5%8F%91%E6%97%A5%E5%BF%97-yellow?style=flat-square)](docs/reference/devlog.md)

## 项目状态

| 模块 | 状态 | 说明 |
|------|------|------|
| 自研框架 | ✅ 完成 | IOC 容器、ORM 框架、Web 路由、定时任务 |
| 用户模块 | ✅ 完成 | 登录注册、JWT 认证、用户信息、头像上传 |
| 视频模块 | ✅ 完成 | 上传/列表/详情/删除/更新、推荐算法、播放量统计 |
| 社交功能 | ✅ 完成 | 评论、点赞、收藏、关注系统、观看历史 |
| 缓存系统 | ✅ 完成 | Redis Pub/Sub 重建、分布式锁、多数据结构缓存 |
| 运营功能 | ✅ 完成 | 优惠券抢购、通知系统、管理员后台 |
| 搜索功能 | 🚧 开发中 | — |

## 注意事项

1. 建议使用命令行 Maven 进行构建
2. 类扫描功能仅支持文件系统下的 class 文件，暂不支持 JAR 包扫描
3. HTTP 服务器默认监听 **8086** 端口
4. 路由匹配采用精确匹配方式，支持路径参数 `{id}`
5. Redis 配置在 `RedissonConfig` 中，需确保 Redis 服务正常运行
6. 数据库配置在 `conn-database/src/main/resources/hikari.properties`
7. Token 认证通过 `@Filters` 注解的 Filter 实现，支持白名单配置
8. 定时任务通过 `@Task(interval = 毫秒)` 配置执行间隔，每个任务独立守护线程
9. 新增表 `follow`、`coupon`、`user_coupon` 首次部署需执行 [建表语句](docs/reference/schema.md)
10. 观看历史使用 Redis RScoredSortedSet（`watch:history:{userId}`），TTL 为 30 天，无需建表
11. 关注功能使用 Redis RSet（`following:{userId}`）缓存用户关注关系

## 许可证

内部项目，仅供学习使用
