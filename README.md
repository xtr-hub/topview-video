# Video Management System

视频管理系统 - 基于 Java 的自研 Web 应用框架

## 项目简介

本项目是一个多模块的 Java Web 应用，包含自研的 Lombok 风格注解处理器、轻量级数据库 ORM 框架、自研的 Spring 风格 IOC 容器以及完整的视频管理系统。所有核心组件均为手写实现，深入理解 Spring 和 MyBatis 的设计原理。

**核心特性：**
-  自研 IOC 容器：支持依赖注入、Bean 生命周期管理、配置类、拓扑排序启动
-  自研 ORM 框架：注解驱动 SQL、动态 SQL Provider、自动结果映射、事务管理
-  Web 框架：RESTful 路由、参数绑定、过滤器链、静态资源处理
-  用户认证：JWT Token、Redis 缓存、验证码登录
-  密码安全：HMAC-SHA256 哈希加密
-  缓存系统：Redis Pub/Sub 异步重建、分布式锁、分页排序缓存 + 详情 Hash 缓存
-  定时任务：`@Task` 注解驱动，独立守护线程循环执行
-  视频管理：上传、列表、详情、删除/更新、评论、点赞、收藏、播放量统计
-  社交功能：关注/取关、关注列表、粉丝列表、关注状态查询
-  观看历史：Redis RScoredSortedSet 按时间排序，分页查询
-  优惠券系统：抢购、库存控制、用户优惠券列表

## 开发日志
1. 现在正在尝试直接通过修改AST树开发一个可用的lombok框架
2. 现在@MyData注解大致可用，就是必须借助命令行maven构建，而且ide会报错，但是能运行
3. 尝试写一个数据库链接工具
4. 大概写了出来mybatis的最小可用版
5. 现在写的conn-database基本可用，现在有写一个支持自动依赖注入的ioc容器的想法
6. spring-ioc容器进度50%，目前正在尝试模拟spring的三级缓存机制以构建实例化过程
7. my-lombok大抵是四了，目前我用的jdk版本对于内部api管控十分严格，因此像lombok一样使用TreeMaker是不现实的
8. IOC容器现在实现了单例缓存版本，现在正在封装java的HttpApi到my-spring-boot中
9. spring最小框架完成！现在支持IOC容器管理bean,能自动注入依赖，有一个路由器能自动识别Controller的方法
10. 在实现路由器时需要将Http请求参数解析并传入到Controller层方法的方法参数中，因为要根据不同的Http参数类型（查询参数，路径参数，body请求体）进行适配并且要将字符串参数转为指定类型，代码很繁琐，所以在AbstractHandler类中用了点AI，其他纯手写
11. 因为时间有限，我的spring框架没能适配现有的数据库连接工具与Redis操作数据库,原计划springboot统一管理数据库连接，通过建立全局缓存延迟事务提交从而提高缓存命中率，自动销毁链接，自动根据操作类型调用方法
12. 现在完成了登录功能，支持自动注册，将验证码缓存进redis，降低数据库压力
13. 现在将重复的创建链接对象->执行方法->sqlSession.commit()->catch: sqlSession.rollback()->finally: sqlSession.close()执行sql语句执行流程封装进一个支持函数时调用的方法中提高复用性
14. 实现了 Mapper 接口懒加载注册机制，无需启动时扫描，在调用 getMapper 时自动完成注册
15. 创建了 @Entity 和 @Column 注解系统，支持精确的字段映射，解决参数数量与 SQL 占位符不匹配问题
16. 在 JwtUtil 中添加了密码哈希加密功能，使用 HMAC-SHA256 + 盐值 + 迭代加密，无过期时间
17. 优化了登录功能，将手机号登录和用户名登录拆分为独立的私有方法，保持对外接口简洁
18. 经过了漫长的调试，中间遇到但不限于@Bean配置类必须先实例化、@RequestBody注解没有value属性使用默认参数名导致在解析HttpBody是没能正确封装到Controller方法参数中、Result没有写getter、setter方法导致toJson不能运行方法结果解析失败等等问题，现在终于跑通了第一个登录注册功能
19. 手动解析协议真的坑太多了，不过还是完成了，手动解析文件传输multipart/form-data格式，完成文件上传接口
20. 更新全流程日志，告别手动断点调试！
21. 封装文件解析到springboot现在支持自动解析文件
22. 给conn-database添加动态注解能根据java代码动态拼接sql
23. 正在尝试写一个用户分组逻辑，以实现智能推荐算法；此外将视频本体缓存与不同用户分组的分页排序缓存分离，提高命中率与节约缓存成本
24. 不对缓存完整信任，如果分页数据不够会触发数据库查询；另一方面创建定时任务检查近期审核通过的视频是否被缓存，保证数据库与缓存的强一致
25. 基于 Redisson RTopic 实现了异步缓存重建系统：缓存未命中时发布 Pub/Sub 消息，消费者通过分布式锁 + 线程池异步重建，解决 VideoServerImpl 中 4 个 TODO
26. 完成了评论模块的 5 个接口：发表评论、回复评论、评论列表、点赞评论、删除评论，支持 video 评论数联动更新
27. IOC 容器升级：@Bean 方法支持声明参数，容器自动解析注入依赖，依赖关系显式声明在方法签名上
28. 为 CONFIG Bean 添加了拓扑排序（Kahn 算法），扫描 @Bean 方法返回值与参数类型构建依赖图，确保依赖顺序处理，不再硬编码任何 Bean 优先级
29. 解决了个小问题，以前的框架因为一直拦截根路径导致无论访问啥url都会直接走fliter然后报令牌校验异常，现在通过根过滤器解决了这个问题
30. 现在redis的key不手动拼接了，而是统一管理
31. 调试了个非常离奇的bug，相关过程已经整理在[缓存重建 SQL 查询返回 0 条修复记录](video-server/src/main/resources/docs/bugfix-cache-rebuild-zero-rows.md)
32. 给框架添加了个执行定时任务的功能，实现视频播放量定时从缓存中统计的功能，使用RBatch保证重建过程中的原子性，同时降低网络开销
33. 犯了个低级错误，忘记HashMap与HashSet不保证返回顺序了，我直接在排序查询中使用了，现已修复
34. 实现了收藏点赞关注功能
35. 用户信息更新时视频信息也要跟着更新
36. GetMapping注解里面不能什么都不写，不然我的根过滤器就会拦截请求了

## 建表语句
```sql
create database video_management;
create table user(
    id bigint unsigned primary key AUTO_INCREMENT,
    username varchar(50) not null unique ,
    password varchar(100) comment "密码哈希",
    phone varchar(18) not null unique ,
    image varchar(255) comment "用户头像url",
    role tinyint unsigned default 0 comment "0-普通用户 1-管理员",
    create_time timestamp default current_timestamp,
    update_time timestamp default current_timestamp on update current_timestamp
);
create table video(
    id bigint unsigned primary key AUTO_INCREMENT,
    video varchar(2048) unique,
    video_cover varchar(2048) comment "视频封面",
    user_id bigint unsigned not null,
    video_name varchar(255) not null,
    video_duration int unsigned not null default 0,
    liked_count bigint unsigned default 0,
    comments_count bigint unsigned default 0,
    status tinyint unsigned default 0 comment "0-审核中，1-已发布，2-已下架",
    play_count bigint unsigned default 0,
    collection_count bigint unsigned default 0,
    forward_count bigint unsigned default 0,
    video_size bigint unsigned not null default 0 comment "视频大小，单位为字节",
    create_time timestamp default current_timestamp,
    update_time timestamp default current_timestamp on update current_timestamp
);
create table comment(
                        id bigint unsigned primary key AUTO_INCREMENT,
                        video_id bigint unsigned not null,
                        user_id bigint unsigned not null,
                        content varchar(500) not null,
                        parent_id bigint unsigned default null,
                        liked_count bigint unsigned default 0,
                        create_time timestamp default current_timestamp,
                        index idx_video (video_id),
                        index idx_user (user_id)
);
create table collection(
                           id bigint unsigned primary key AUTO_INCREMENT,
                           video_id bigint unsigned not null,
                           user_id bigint unsigned not null,
                           create_time timestamp default current_timestamp,
                           unique key uk_video_user (video_id, user_id)
);
create table follow(
    id bigint unsigned primary key AUTO_INCREMENT,
    user_id bigint unsigned not null,
    target_user_id bigint unsigned not null,
    create_time timestamp default current_timestamp,
    unique key uk_user_target (user_id, target_user_id),
    key idx_target_user (target_user_id)
);
create table coupon(
    id bigint unsigned primary key AUTO_INCREMENT,
    name varchar(100) not null,
    discount decimal(10,2) not null,
    discount_type varchar(20) not null,
    min_amount decimal(10,2) default 0.00,
    total_stock int not null default 0,
    remaining_stock int not null default 0,
    video_id bigint default null,
    expire_time timestamp not null,
    create_time timestamp default current_timestamp,
    key idx_video (video_id)
);
create table user_coupon(
    id bigint unsigned primary key AUTO_INCREMENT,
    user_id bigint unsigned not null,
    coupon_id bigint unsigned not null,
    status tinyint not null default 0 comment "0-未使用, 1-已使用, 2-已过期",
    grab_time timestamp default current_timestamp,
    use_time timestamp default null,
    key idx_user_status (user_id, status),
    key idx_coupon (coupon_id)
);
```

## 模块结构

```
video-management/
├── my-lombok/          # 自研 Lombok 风格注解处理器
├── conn-database/      # 轻量级数据库 ORM 框架
├── my-spring-boot/     # 自研 Spring 风格 IOC 容器
├── video-common/       # 公共工具模块
├── video-pojo/         # 数据对象模块
└── video-server/       # Web 服务模块
```

## 各模块说明

### 1. conn-database

轻量级数据库 ORM 框架，灵感来源于 MyBatis。

**特性：**
- 接口代理方式开发 Mapper
- 注解式 SQL 映射（`@Select`、`@Insert`、`@Update`、`@Delete`）
- 自动结果集映射（支持下划线转驼峰）
- 自定义结果映射（`@Results` 注解）
- 参数名解析（支持 `@Param` 注解）
- HikariCP 连接池集成
- 事务管理（commit/rollback）
- 支持自动解封装
- 支持自动返回主键
- **懒加载注册**：Mapper 接口在首次使用时自动注册，无需启动时扫描
- **注解驱动映射**：`@Entity` 和 `@Column` 注解实现精确的字段映射
- **模板方法模式**：`DatabaseManager.executeWithSession` 封装事务管理逻辑
- **动态 SQL**：`@SelectProvider`/`@UpdateProvider`/`@InsertProvider`/`@DeleteProvider` 支持根据参数动态拼接 SQL

**核心组件：**

| 组件 | 说明 |
|------|------|
| `SqlSession` | 数据库会话接口 |
| `DefaultSqlSession` | 默认实现，管理连接和事务 |
| `SqlExecutor` | SQL 执行器，执行查询和更新 |
| `MapperProxy` | Mapper 接口代理处理器 |
| `MapperRegistry` | Mapper 注册中心，支持懒加载 |
| `DatabaseManager` | 数据库连接管理，提供事务模板 |
| `@Entity` | 实体类标记注解 |
| `@Column` | 字段映射注解 |

### 2. my-spring-boot

自研的 Spring 风格 IOC 容器，支持自动依赖注入、组件扫描、Web 路由和定时任务。

**特性：**
- 基于注解的组件扫描（`@Component`、`@Service`、`@RequestController`）
- 自动依赖注入（`@Autowired`）
- Bean 定义和管理（`@Bean`、`@Configuration`）
- RESTful 路由映射（`@GetMapping`、`@PostMapping`、`@PutMapping`、`@DeleteMapping`）
- 请求参数绑定（`@RequestParam`、`@RequestBody`、`@PathVariable`）
- 过滤器链支持（`@Filters`）
- 内置 HTTP 服务器（基于 JDK HttpServer）
- 类路径扫描器（`ClassPathBeanDefinitionScanner`）
- **定时任务调度**（`@Task` 注解驱动，每个任务独立守护线程循环执行）

**核心组件：**

| 组件 | 说明 |
|------|------|
| `ApplicationContext` | 应用上下文，管理 Bean 生命周期 |
| `BeanFactory` | Bean 工厂接口 |
| `DefaultListableBeanFactory` | 默认 Bean 工厂实现 |
| `BeanDefinition` | Bean 定义元数据 |
| `AbstractController` | Controller 总集，管理所有路由 |
| `AbstractHandler` | HTTP 请求处理器，负责路由分发和参数绑定 |
| `SpringApplication` | 应用启动类 |
| `ClassPathBeanDefinitionScanner` | 类路径扫描器 |
| `SpringApplication` | 应用启动类，负责启动定时任务与 HTTP 服务器 |
| `Filter` | 过滤器接口，支持认证拦截 |
| `@Task` | 定时任务注解，支持自定义执行间隔（毫秒） |

**使用示例：**

```java
// 定义 Controller
@RequestController("/api/user")
@Component
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/list")
    public String list() {
        return "User List";
    }
    
    @PostMapping("/add")
    public String add() {
        return "User Added";
    }
}

// 启动应用
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

**支持的参数类型：**
- 基本类型：`int`, `long`, `double`, `float`, `boolean`, `short`, `byte`
- 包装类型：`Integer`, `Long`, `Double`, `Float`, `Boolean`, `Short`, `Byte`
- `String` 类型
- `HttpExchange` 对象（直接注入）
- 复杂对象（通过 `@RequestBody` 自动反序列化）

**技术栈：**
- Java 17+
- 反射 API
- 类加载机制
- JDK HttpServer
- Jackson（JSON 序列化/反序列化）

## 技术栈

- **后端框架**: 自研轻量级框架（Spring 风格 IOC + MyBatis 风格 ORM + Web 路由）
- **数据库**: MySQL 8.0.33
- **连接池**: HikariCP 5.0.1
- **缓存**: Redis (Redisson 客户端)
- **Web 服务器**: JDK HttpServer
- **JSON 处理**: Jackson 2.15.2
- **JDK 版本**: 17+
- **构建工具**: Maven 3.9.4

## 快速开始

### 环境要求

- JDK 17 或更高版本
- Maven 3.8+
- MySQL 8.0+

### 构建步骤

1. 克隆项目
```bash
git clone <repository-url>
cd video-management
```

2. 编译整个项目
```bash
mvn clean compile
```

3. 打包运行
```bash
mvn clean package
cd video-server/target
java -jar video-server-1.0-SNAPSHOT.jar
```

### 数据库配置

在 `conn-database/src/main/resources/hikari.properties` 中配置数据库连接：

```properties
jdbcurl=jdbc:mysql://localhost:3306/your_database
username=your_username
password=your_password
maximumPoolSize=10
minimumIdle=5
idleTimeout=600000
connectionTimeout=30000
validationTimeout=5000
```

## 开发说明

### 添加新的 Mapper

1. 创建接口并使用 `@Mapper` 注解
2. 使用 `@Select`/`@Insert`/`@Update`/`@Delete` 定义 SQL
3. 通过 `SqlSession.getMapper()` 获取代理实例（自动注册）

### 使用实体类注解映射

```java
// 定义实体类
@Entity
public class User {
    @Column("username")
    private String username;
    
    @Column("password")
    private String password;
    
    // getters and setters
}

// 使用 DatabaseManager 执行（模板方法模式）
User user = new User();
user.setUsername("admin");
user.setPassword(JwtUtil.hashPassword("123456"));

DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
    UserMapper mapper = session.getMapper(UserMapper.class);
    mapper.insert(user);
});
```

### 自定义结果映射

```java
@Select("SELECT user_id, user_name FROM users")
@Results({
    @Results.Result(column = "user_id", property = "id"),
    @Results.Result(column = "user_name", property = "name")
})
List<User> findAll();
```

### 使用 IOC 容器

1. 在类上添加 `@Component`、`@Service` 或 `@RequestController` 注解
2. 使用 `@Autowired` 注入依赖
3. 通过 `ApplicationContext` 获取 Bean 实例

```java
// 初始化容器，扫描指定包
ApplicationContext context = new AnnotationConfigApplicationContext(Application.class);

// 获取 Bean
UserService userService = context.getBean(UserService.class);
```

### 使用定时任务

```java
@Component
public class CacheCleanTask {

    @Autowired
    private CacheService cacheService;

    @Task(value = "清理过期缓存", interval = 300000) // 每 5 分钟执行一次
    public void cleanExpiredCache() {
        cacheService.clearExpired();
    }
}
```

每个 `@Task` 标注的方法会在应用启动时自动注册为独立的守护线程，按指定间隔循环执行。

### 创建 Web Controller

1. 使用 `@RequestController` 定义 Controller 和基础路径
2. 使用 `@GetMapping`、`@PostMapping` 等定义路由
3. 使用 `@RequestParam`、`@RequestBody`、`@PathVariable` 绑定请求参数
4. 通过 `SpringApplication.run()` 启动 HTTP 服务器

```java
@RequestController("/api/test")
@Component
public class TestController {
    
    @GetMapping("/hello")
    public String hello() {
        return "Hello World";
    }
    
    @GetMapping("/user/{id}")
    public String getUser(@PathVariable("id") int id) {
        return "User ID: " + id;
    }
    
    @PostMapping("/login")
    public Result login(@RequestBody UserDTO userDTO) {
        return userService.login(userDTO);
    }
}

// 启动服务器（默认端口 8086）
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}

// 访问示例：
// GET  http://localhost:8086/api/test/hello
// GET  http://localhost:8086/api/test/user/123
// POST http://localhost:8086/api/test/login (Body: {"username":"admin","password":"123456"})
```

**支持的参数类型：**
- 基本类型：`int`, `long`, `double`, `float`, `boolean`, `short`, `byte`
- 包装类型：`Integer`, `Long`, `Double`, `Float`, `Boolean`, `Short`, `Byte`
- `String` 类型
- `HttpExchange` 对象（直接注入）

## 项目状态

### 已完成功能
- [x] 数据库连接管理（HikariCP）
- [x] SQL 执行器与结果集映射
- [x] Mapper 接口代理（懒加载注册）
- [x] 事务管理（模板方法模式）
- [x] IOC 容器（单例缓存、依赖注入）
- [x] 组件扫描与 Bean 定义
- [x] RESTful 路由映射
- [x] HTTP 服务器集成（JDK HttpServer）
- [x] 请求参数绑定（`@RequestParam`、`@RequestBody`、`@PathVariable`）
- [x] 过滤器链（`@Filters`、Token 认证）
- [x] 密码哈希加密（HMAC-SHA256）
- [x] 用户认证系统（手机号/用户名登录，支持自动注册）
- [x] Redis 缓存集成（验证码、Token、分页排序、详情缓存）
- [x] JWT Token 生成与验证
- [x] 统一结果封装（Result）
- [x] 视频上传（multipart/form-data 解析、自动获取时长/大小）
- [x] 视频列表查询（分页、排序：latest/hot/like，按排序顺序返回）
- [x] 视频详情查询（Redis Hash 缓存 + 数据库降级）
- [x] 视频删除/更新（级联操作、事务原子性）
- [x] 异步缓存重建（Redis Pub/Sub + 分布式锁 + 线程池）
- [x] 播放量异步统计（Redis 计数器 + 定时任务批量同步 + RBatch 原子更新）
- [x] 评论系统（发表、回复、列表分页、点赞、删除）
- [x] 收藏系统（收藏/取消收藏、收藏列表、幂等控制）
- [x] 点赞系统（点赞/取消点赞、幂等控制）
- [x] 用户信息修改与头像上传
- [x] 用户视频列表（按 user_id 分页查询）
- [x] 视频缓存中用户信息同步更新（用户名/头像变更时自动刷新）
- [x] 关注/取关系统（不能关注自己、幂等控制、Redis 缓存）
- [x] 关注列表/粉丝列表（分页查询）
- [x] 关注状态查询（Redis 优先 + DB 降级）
- [x] 观看历史（Redis RScoredSortedSet 按时间排序、分页查询）
- [x] 优惠券系统（抢购、库存控制、过期检查、重复领取拦截）
- [x] 用户优惠券列表（分页查询）
- [x] @Bean 方法参数依赖注入（Spring 风格）
- [x] CONFIG Bean 拓扑排序启动（自动推导依赖顺序）
- [x] 定时任务调度（`@Task` 注解，独立守护线程）
- [x] ORM COUNT 查询类型兼容（BigInteger → Long/Integer 自动转换）

### 开发中
- [ ] 搜索功能

## 注意事项

1. IDE 中需要启用注解处理（Annotation Processing）
2. 建议使用命令行 Maven 进行构建
3. 类扫描功能仅支持文件系统下的 class 文件，暂不支持 JAR 包扫描
4. HTTP 服务器默认监听 **8086** 端口
5. 路由匹配采用精确匹配方式，支持路径参数 `{id}`
6. 使用 `@RequestParam` 注解时，建议指定参数名：`@RequestParam("paramName")`
7. Redis 配置在 `RedissonConfig` 中，需确保 Redis 服务正常运行
8. 数据库配置在 `conn-database/src/main/resources/hikari.properties`
9. Token 认证通过 `@Filters` 注解的 Filter 实现，支持白名单配置
10. 定时任务通过 `@Task(interval = 毫秒)` 配置执行间隔，每个任务独立守护线程
11. 新增表 `follow`（关注）、`coupon`（优惠券）、`user_coupon`（用户优惠券），首次部署需执行建表语句
12. 观看历史使用 Redis RScoredSortedSet（`watch:history:{userId}`），TTL 为 30 天，无需建表
13. 关注功能使用 Redis RSet（`following:{userId}`）缓存用户关注关系

## 许可证

内部项目，仅供学习使用
