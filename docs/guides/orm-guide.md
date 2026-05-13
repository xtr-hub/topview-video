# ORM 框架使用指南

> conn-database 模块：轻量级数据库 ORM 框架，灵感来源于 MyBatis。

## 快速开始

### 1. 定义实体类

使用 `@Entity` 和 `@Column` 注解标注实体类：

```java
@Entity
public class User {
    @Column("id")
    private Long id;

    @Column("username")
    private String username;

    @Column("password")
    private String password;

    // getters and setters
}
```

### 2. 创建 Mapper 接口

使用 `@Mapper` 注解标记接口，使用 SQL 注解定义查询：

```java
@Mapper
public interface UserMapper {

    @Select("SELECT * FROM user WHERE id = #{id}")
    User findById(Long id);

    @Select("SELECT * FROM user WHERE username = #{username}")
    User findByUsername(String username);

    @Insert("INSERT INTO user(username, password, phone) VALUES(#{username}, #{password}, #{phone})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);

    @Update("UPDATE user SET username = #{username}, phone = #{phone} WHERE id = #{id}")
    void update(User user);

    @Delete("DELETE FROM user WHERE id = #{id}")
    void deleteById(Long id);
}
```

### 3. 使用 DatabaseManager 执行

```java
DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
    UserMapper mapper = session.getMapper(UserMapper.class);
    User user = mapper.findById(1L);
    System.out.println(user.getUsername());
});
```

## SQL 映射注解

| 注解 | 说明 |
|------|------|
| `@Select` | 定义 SELECT 查询 |
| `@Insert` | 定义 INSERT 语句 |
| `@Update` | 定义 UPDATE 语句 |
| `@Delete` | 定义 DELETE 语句 |
| `@SelectProvider` | 动态 SELECT（通过 Java 方法拼接） |
| `@InsertProvider` | 动态 INSERT |
| `@UpdateProvider` | 动态 UPDATE |
| `@DeleteProvider` | 动态 DELETE |
| `@Results` | 自定义结果映射 |
| `@Options` | 返回自增主键等选项 |
| `@Param` | 指定方法参数名 |

## 动态 SQL Provider

当需要根据条件动态拼接 SQL 时，使用 Provider 注解：

```java
@SelectProvider(type = VideoProvider.class, method = "findList")
List<Video> findList(@Param("userId") Long userId, @Param("status") Integer status);
```

Provider 方法返回 SQL 字符串：

```java
public class VideoProvider {
    public String findList(Map<String, Object> params) {
        StringBuilder sql = new StringBuilder("SELECT * FROM video WHERE 1=1");
        if (params.get("userId") != null) {
            sql.append(" AND user_id = #{userId}");
        }
        if (params.get("status") != null) {
            sql.append(" AND status = #{status}");
        }
        sql.append(" ORDER BY create_time DESC");
        return sql.toString();
    }
}
```

## 自定义结果映射

```java
@Select("SELECT user_id, user_name FROM users")
@Results({
    @Results.Result(column = "user_id", property = "id"),
    @Results.Result(column = "user_name", property = "name")
})
List<User> findAll();
```

## 事务管理

`DatabaseManager.executeWithSession()` 自动处理 commit/rollback/close：

```java
DatabaseManager.executeWithSession(sqlSessionFactory, session -> {
    UserMapper userMapper = session.getMapper(UserMapper.class);
    VideoMapper videoMapper = session.getMapper(VideoMapper.class);

    // 所有操作在同一个事务中
    userMapper.insert(newUser);
    videoMapper.insert(newVideo);
});
```

如果抛出异常，事务会自动回滚。

## 参数名解析

使用 `@Param` 注解指定参数名：

```java
@Select("SELECT * FROM user WHERE username = #{name} AND role = #{role}")
User findByNameAndRole(@Param("name") String username, @Param("role") Integer role);
```

## 特性清单

- 懒加载注册：Mapper 在首次 `getMapper()` 时自动注册
- 自动类型转换：BigInteger→Long/Integer、Timestamp→LocalDateTime
- 下划线转驼峰：数据库字段 `user_name` 自动映射到 `userName`
- 模板方法模式：`executeWithSession` 封装事务生命周期

## 常见问题

**Q: Mapper 找不到？**
A: 确保接口有 `@Mapper` 注解，且通过 `session.getMapper()` 获取而非 `new`。

**Q: 查询结果为 null 或字段为空？**
A: 检查数据库字段名与 Java 属性名是否匹配，框架支持下划线转驼峰，复杂映射使用 `@Results`。

**Q: COUNT 查询返回值类型不对？**
A: MySQL COUNT 返回 BigInteger，框架已自动转换为 Long/Integer，如需 int 请手动 cast。

**Q: 事务没有生效？**
A: 确保使用 `DatabaseManager.executeWithSession()` 包裹操作，不要手动创建 SqlSession。
