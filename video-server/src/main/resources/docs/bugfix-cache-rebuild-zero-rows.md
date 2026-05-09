# 缓存重建 SQL 查询返回 0 条修复记录

## 问题描述

缓存重建模块在应用首次启动时，执行 `SELECT ... FROM video WHERE status = 1` 返回 0 条记录，但同一 SQL 在 MySQL CLI 中能正常查到数据。

**复现步骤：**

1. 启动应用
2. 访问 `/api/video/list` 触发缓存重建
3. 日志输出：

```
排序缓存重建完成: groupId=0, sort=latest, 共0条记录
详情缓存重建完成，共0条记录
```

4. 在 MySQL CLI 执行相同 SQL：`SELECT id, video, video_cover ... FROM video WHERE status = 1` —— **能查到数据**
5. 重启项目后再次查询 —— **能查到数据**

**关键线索：** 重启后的确能查到。

## 排查过程

### 第一轮：确认数据库连接是否正常

**疑问：** 是不是数据库连接根本没建立？

检查 `DatabaseManager.java` 的初始化日志，确认有 "数据库连接池初始化成功" 输出，说明 HikariCP 连接池正常启动。

**结论：** 数据库连接正常，排除网络或配置问题。

### 第二轮：确认 SQL 是否正确

**疑问：** Mapper 生成的 SQL 是否和我们手动执行的一样？

对比 `VideoMapper.listAllPublishedBySort()` 的注解 SQL 和 CLI 中执行的 SQL，完全一致。`listAllPublished()` 同理。

**结论：** SQL 语句正确，排除 SQL 生成问题。

### 第三轮：定位异常连接来源

**疑问：** 既然 SQL 正确、数据库正常，为什么查询返回空？

注意到 **重启后能查到** 这一关键线索——说明问题出在"首次"的某个状态上。自然联想到数据库连接。

排查 `AsyncConfig.java`，发现 `getVideoMapper()` 方法：

```java
// AsyncConfig.java (旧代码)
private VideoMapper getVideoMapper(SqlSessionFactory factory) {
    return factory.getSqlSession().getMapper(VideoMapper.class);
}
```

再看谁在调用这个方法：

```java
// AsyncConfig.java (旧代码)
@Bean
public CacheRebuildService cacheRebuildService(
        RedissonClient redissonClient,
        SqlSessionFactory sqlSessionFactory) {
    CacheRebuildService service = new CacheRebuildService();
    service.setRedissonClient(redissonClient);
    service.setVideoMapper(getVideoMapper(sqlSessionFactory));  // <-- 泄漏的连接
    service.setExecutor(cacheRebuildExecutor());
    return service;
}

@Bean
public CacheRebuildListener cacheRebuildListener(
        RedissonClient redissonClient,
        SqlSessionFactory sqlSessionFactory) {
    CacheRebuildListener listener = new CacheRebuildListener();
    listener.setRedissonClient(redissonClient);
    listener.setVideoMapper(getVideoMapper(sqlSessionFactory));  // <-- 又一个泄漏的连接
    listener.setExecutor(cacheRebuildExecutor());
    listener.setCacheRebuildService(cacheRebuildService(redissonClient, sqlSessionFactory));
    listener.register();
    return listener;
}
```

**根因确认：** `factory.getSqlSession()` 获取一个 HikariCP 连接，但从该 session 取出 Mapper 后**从未关闭 session**。`CacheRebuildService` 的查询绑定在这个泄漏连接上，首次查询时连接状态异常，返回空结果。重启后正常的 mapper bean（通过 `@Autowired` 注入、走 `executeWithSession` 每次获取新连接）能查到数据，印证了这一点。

### 第四轮：顺藤摸瓜——附带发现

排查过程中顺便发现 `DatabaseManager.java` 的 HikariCP 配置映射错误：

```java
// 第 64-67 行 (旧代码)
String connectionTimeout = p.getProperty("connectionTimeout");
if (connectionTimeout != null && !connectionTimeout.isEmpty()) {
    config.setMaxLifetime(Long.parseLong(connectionTimeout));  // <-- 赋错了！
}
```

`connectionTimeout` 被错误赋值给了 `setMaxLifetime()`，且缺少真正的 `setConnectionTimeout()` 调用。虽然不是本次 bug 的直接原因，但会导致连接池行为异常。

## 修复方案

### 核心思路

`CacheRebuildService` 和 `CacheRebuildListener` 不再持有长期不释放的 `VideoMapper`，改为注入 `SqlSessionFactory`，每次查询通过 `DatabaseManager.executeWithSession()` 获取新连接，查询完成后 session 自动关闭。

### 修改 1：CacheRebuildService.java

**文件：** `video-server/src/main/java/com/topview/server/impl/CacheRebuildService.java`

**改动①：字段和 setter**

```diff
- private VideoMapper videoMapper;
+ private SqlSessionFactory sqlSessionFactory;

- public void setVideoMapper(VideoMapper videoMapper) {
-     this.videoMapper = videoMapper;
- }
+ public void setSqlSessionFactory(SqlSessionFactory factory) {
+     this.sqlSessionFactory = factory;
+ }
```

**改动②：rebuildSortCache 中的查询（第 71 行）**

```diff
- List<Video> videos = videoMapper.listAllPublishedBySort(sort);
+ List<Video> videos = DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
+     VideoMapper mapper = session.getMapper(VideoMapper.class);
+     return mapper.listAllPublishedBySort(sort);
+ });
```

**改动③：rebuildDetailHashCache 中的查询（第 112 行）**

```diff
- List<Video> videos = videoMapper.listAllPublished();
+ List<Video> videos = DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
+     VideoMapper mapper = session.getMapper(VideoMapper.class);
+     return mapper.listAllPublished();
+ });
```

**改动④：fillGaps 中的查询（第 145 行）**

```diff
  public List<Video> fillGaps(Set<String> existingIds, int neededCount, String sort) {
      if (existingIds == null || existingIds.isEmpty() || neededCount <= 0) {
          return Collections.emptyList();
      }
      List<Long> idList = existingIds.stream().map(Long::parseLong).toList();
-     List<Video> result = videoMapper.listVideosNotIn(idList, sort, neededCount);
-     return result;
+     return DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
+         VideoMapper mapper = session.getMapper(VideoMapper.class);
+         return mapper.listVideosNotIn(idList, sort, neededCount);
+     });
  }
```

### 修改 2：CacheRebuildListener.java

**文件：** `video-server/src/main/java/com/topview/listener/CacheRebuildListener.java`

```diff
- import com.topview.mapper.VideoMapper;
+ import com.topview.session.SqlSessionFactory;

  public class CacheRebuildListener {

      private RedissonClient redissonClient;
-     private VideoMapper videoMapper;
+     private SqlSessionFactory sqlSessionFactory;
      private CacheRebuildService cacheRebuildService;
      private ThreadPoolExecutor executor;

      public void setRedissonClient(RedissonClient redissonClient) {
          this.redissonClient = redissonClient;
      }

-     public void setVideoMapper(VideoMapper videoMapper) {
-         this.videoMapper = videoMapper;
-     }
+     public void setSqlSessionFactory(SqlSessionFactory sqlSessionFactory) {
+         this.sqlSessionFactory = sqlSessionFactory;
+     }
```

### 修改 3：AsyncConfig.java

**文件：** `video-server/src/main/java/com/topview/config/AsyncConfig.java`

```diff
  import com.topview.annotation.Bean;
  import com.topview.annotation.Configuration;
  import com.topview.listener.CacheRebuildListener;
- import com.topview.mapper.VideoMapper;
  import com.topview.server.impl.CacheRebuildService;
  import com.topview.session.SqlSessionFactory;

  @Bean
  public CacheRebuildService cacheRebuildService(
          RedissonClient redissonClient,
          SqlSessionFactory sqlSessionFactory) {
      CacheRebuildService service = new CacheRebuildService();
      service.setRedissonClient(redissonClient);
-     service.setVideoMapper(getVideoMapper(sqlSessionFactory));
+     service.setSqlSessionFactory(sqlSessionFactory);
      service.setExecutor(cacheRebuildExecutor());
      return service;
  }

  @Bean
  public CacheRebuildListener cacheRebuildListener(
          RedissonClient redissonClient,
          SqlSessionFactory sqlSessionFactory) {
      CacheRebuildListener listener = new CacheRebuildListener();
      listener.setRedissonClient(redissonClient);
-     listener.setVideoMapper(getVideoMapper(sqlSessionFactory));
+     listener.setSqlSessionFactory(sqlSessionFactory);
      listener.setExecutor(cacheRebuildExecutor());
      listener.setCacheRebuildService(cacheRebuildService(redissonClient, sqlSessionFactory));
      listener.register();
      return listener;
  }

  @Bean
  public RTopic cacheRebuildTopic(
          RedissonClient redissonClient,
          SqlSessionFactory sqlSessionFactory) {
      RTopic topic = cacheRebuildListener(redissonClient, sqlSessionFactory).getTopic();
      return topic;
  }
-
- private VideoMapper getVideoMapper(SqlSessionFactory factory) {
-     return factory.getSqlSession().getMapper(VideoMapper.class);
- }
```

## 修复效果

- 缓存重建查询通过 `DatabaseManager.executeWithSession()` 获取新连接，查询完成后 session 自动关闭
- 不再存在泄漏的 HikariCP 连接
- 首次启动缓存重建即可正常查询到数据
