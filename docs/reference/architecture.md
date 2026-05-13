# 系统架构

## 启动流程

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

## 请求处理流程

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

## 依赖关系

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
