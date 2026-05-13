# IOC 容器使用指南

> my-spring-boot 模块：自研 Spring 风格 IOC 容器 + 轻量级 Web 框架。

## 启动应用

```java
public class Main {
    public static void main(String[] args) {
        SpringApplication.run(Main.class, args);
    }
}
```

启动流程：扫描 Bean → 拓扑排序 CONFIG Bean → 实例化所有 Bean → 启动 @Task 定时任务 → 启动 JDK HttpServer（端口 8086）。

## Bean 管理

### 组件扫描

以下注解标记的类会被自动扫描并注册为 Bean：

| 注解 | 说明 |
|------|------|
| `@Component` | 通用组件 |
| `@Service` | 服务层（元注解为 @Component） |
| `@Controller` | 控制器（元注解为 @Component） |
| `@RequestController` | Web 控制器（元注解为 @Component） |

```java
@Service
public class UserService {
    // 自动注册为 Bean
}
```

### 依赖注入

使用 `@Autowired` 进行字段注入：

```java
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;
}
```

### 配置类 Bean

使用 `@Configuration` + `@Bean` 定义第三方或复杂 Bean：

```java
@Configuration
public class DatabaseConfig {

    @Bean
    public SqlSessionFactory sqlSessionFactory() {
        SqlSessionFactory factory = new SqlSessionFactory();
        // 初始化配置...
        return factory;
    }
}
```

@Bean 方法支持声明参数，容器自动解析注入依赖：

```java
@Bean
public CacheRebuildService cacheRebuildService(ThreadPoolExecutor executor) {
    return new CacheRebuildService(executor);
}
```

CONFIG Bean 通过 Kahn 算法拓扑排序，确保依赖顺序执行。

## Web 路由

### 定义 Controller

```java
@RequestController("/api/test")
@Component
public class TestController {

    @Autowired
    private UserService userService;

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
```

### 路由注解

| 注解 | 说明 |
|------|------|
| `@RequestController` | 定义 Controller 和基础路径 |
| `@GetMapping` | GET 请求路由 |
| `@PostMapping` | POST 请求路由 |
| `@PutMapping` | PUT 请求路由 |
| `@DeleteMapping` | DELETE 请求路由 |
| `@RestMapping` | RESTful 路由 |

### 参数绑定

| 注解 | 说明 | 示例 |
|------|------|------|
| `@RequestParam` | 查询参数 | `@RequestParam("page") int page` |
| `@PathVariable` | 路径参数 | `@PathVariable("id") long id` |
| `@RequestBody` | JSON Body 自动反序列化 | `@RequestBody UserDTO dto` |

支持的参数类型：
- 基本类型：`int`, `long`, `double`, `float`, `boolean`, `short`, `byte`
- 包装类型：`Integer`, `Long`, `Double`, `Float`, `Boolean`, `Short`, `Byte`
- `String` 类型
- `HttpExchange` 对象（直接注入）
- 复杂对象（通过 `@RequestBody` 自动反序列化）

## 过滤器

使用 `@Filters` 注解标记过滤器 Bean：

```java
@Filters
@Component
public class TokenFilter implements Filter {

    @Override
    public void doFilter(HttpExchange exchange) throws IOException {
        // Token 验证逻辑
    }
}
```

系统内置 `RouteFilter` 作为根过滤器，优先检查路由是否存在（返回 404），然后再执行业务过滤器。

## 定时任务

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

每个 `@Task` 标注的方法会在启动时注册为独立的守护线程，按指定间隔循环执行。

## 静态资源

服务器自动提供以下路径的静态资源服务：

| URL 前缀 | 映射目录 |
|---------|---------|
| `/uploads/*` | `uploads/` |
| `/static/*` | `static/` |
| `/image/*` | `image/` |

## 架构说明

### IOC 容器三级缓存

- `singletonObjects`：成品 Bean（已完全初始化）
- `earlySingletonObjects`：半成品 Bean（已实例化但未注入依赖）
- `singletonFactories`：Bean 工厂引用

通过三级缓存解决字段注入场景下的循环依赖问题。

### 类路径扫描

`ClassPathBeanDefinitionScanner` 基于文件系统扫描 class 文件，暂不支持 JAR 包扫描。

## 常见问题

**Q: Bean 注入为 null？**
A: 确保被注入的类有 `@Component`/`@Service`/`@Controller` 等注解，且注入方也有对应注解被扫描到。

**Q: @Bean 方法执行时报错？**
A: CONFIG Bean 会通过拓扑排序确保依赖顺序。如果 `@Bean` 方法参数类型找不到对应 Bean，会抛出异常。

**Q: 出现循环依赖异常？**
A: 框架通过三级缓存支持字段注入的循环依赖，但构造器注入的循环依赖仍会报错。建议改为 `@Autowired` 字段注入。

**Q: 静态资源 404？**
A: 确保文件放在 `uploads/`、`static/` 或 `image/` 目录下，通过对应 URL 前缀访问。

**Q: @GetMapping 里不写路径导致 404？**
A: `@GetMapping` 的 value 不能为空，否则路由匹配失败。
