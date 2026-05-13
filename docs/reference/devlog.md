# 开发日志

> 标签说明：`[Framework]` 框架开发 / `[Feature]` 业务功能 / `[Refactor]` 代码优化 / `[Bugfix]` Bug 修复

1. `[Framework]` 正在尝试直接通过修改AST树开发一个可用的lombok框架
2. `[Framework]` @MyData注解大致可用，必须借助命令行maven构建，IDE会报错但能运行
3. `[Framework]` 尝试写一个数据库链接工具
4. `[Framework]` 大概写了出来mybatis的最小可用版
5. `[Framework]` conn-database基本可用，有写一个支持自动依赖注入的IOC容器的想法
6. `[Framework]` Spring-IOC容器进度50%，正在尝试模拟三级缓存机制以构建实例化过程
7. `[Framework]` my-lombok大抵是四了，JDK版本对内部API管控严格，像lombok一样使用TreeMaker不现实
8. `[Framework]` IOC容器实现单例缓存版本，正在封装Java的HttpApi到my-spring-boot中
9. `[Framework]` Spring最小框架完成！IOC容器管理Bean、自动注入依赖、路由器自动识别Controller方法
10. `[Bugfix]` 路由器参数解析问题：Http参数类型适配和类型转换代码繁琐，AbstractHandler类中用了点AI，其他纯手写
11. `[Refactor]` Spring框架没能适配现有的数据库连接工具与Redis，原计划SpringBoot统一管理数据库连接
12. `[Feature]` 完成登录功能，支持自动注册，验证码缓存进Redis降低数据库压力
13. `[Refactor]` 将创建链接→执行→commit→rollback→close流程封装进模板方法，提高复用性
14. `[Framework]` 实现Mapper接口懒加载注册，无需启动时扫描，getMapper时自动完成
15. `[Framework]` 创建@Entity和@Column注解系统，支持精确字段映射
16. `[Feature]` JwtUtil中添加密码哈希加密功能，HMAC-SHA256+盐值+迭代
17. `[Refactor]` 将手机号登录和用户名登录拆分为独立私有方法，保持对外接口简洁
18. `[Bugfix]` 漫长调试：@Bean配置类必须先实例化、@RequestBody没有value属性、Result缺少getter/setter等问题，终于跑通登录注册
19. `[Feature]` 手动解析multipart/form-data格式，完成文件上传接口
20. `[Refactor]` 更新全流程日志，告别手动断点调试
21. `[Framework]` 封装文件解析到SpringBoot，现在支持自动解析文件
22. `[Framework]` 给conn-database添加动态注解，能根据Java代码动态拼接SQL
23. `[Feature]` 尝试写用户分组逻辑实现智能推荐，视频本体缓存与分页排序缓存分离
24. `[Feature]` 缓存不降级时触发数据库查询，创建定时任务检查审核通过视频是否被缓存
25. `[Feature]` 基于Redisson RTopic实现异步缓存重建系统：Pub/Sub+分布式锁+线程池
26. `[Feature]` 完成评论模块5个接口：发表、回复、列表、点赞、删除，支持评论数联动
27. `[Framework]` IOC容器升级：@Bean方法支持声明参数，自动解析注入依赖
28. `[Framework]` CONFIG Bean添加拓扑排序（Kahn算法），不再硬编码任何Bean优先级
29. `[Bugfix]` 框架拦截根路径导致所有URL走Filter报令牌校验异常，通过根过滤器解决
30. `[Refactor]` Redis的key改为统一管理，不再手动拼接
31. `[Bugfix]` 缓存重建SQL查询返回0条，排查过程详见[修复记录](bugfix-cache-rebuild-zero-rows.md)
32. `[Feature]` 添加定时任务功能，视频播放量定时从缓存统计，RBatch保证原子性
33. `[Bugfix]` HashMap与HashSet不保证返回顺序，排序查询中误用，已修复
34. `[Feature]` 实现收藏、点赞、关注功能
35. `[Feature]` 用户信息更新时视频信息同步更新
36. `[Bugfix]` GetMapping注解里面不能什么都不写，否则根过滤器会拦截请求
