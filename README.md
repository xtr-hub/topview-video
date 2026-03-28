# Video Management System

视频管理系统 - 基于 Java 的 Web 应用框架

## 开发日志
1. 现在正在尝试直接通过修改AST树开发一个可用的lombok框架
2. 现在@MyData注解大致可用，就是必须借助命令行maven构建，而且ide会报错，但是能运行
3. 尝试写一个数据库链接工具
4. 大概写了出来mybatis的最小可用版
5. 现在写的conn-database基本可用，现在有写一个支持自动依赖注入的ioc容器的想法

## 项目简介

本项目是一个多模块的 Java Web 应用，包含自研的 Lombok 风格注解处理器和轻量级数据库 ORM 框架。

## 模块结构

```
video-management/
├── my-lombok/          # 自研 Lombok 风格注解处理器
├── conn-database/      # 轻量级数据库 ORM 框架
├── video-common/       # 公共工具模块
├── video-pojo/         # 数据对象模块
└── video-server/       # Web 服务模块
```

## 各模块说明

### 1. my-lombok

自研的 Lombok 风格注解处理器，通过修改 Java 编译器 AST 树自动生成代码。

**特性：**
- `@MyData` 注解：自动生成 getter/setter、toString、equals、hashCode 方法
- 支持无参构造和全参构造注入

**技术栈：**
- Java 21
- Java Compiler Tree API

### 2. conn-database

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

**核心组件：**

| 组件 | 说明 |
|------|------|
| `SqlSession` | 数据库会话接口 |
| `DefaultSqlSession` | 默认实现，管理连接和事务 |
| `SqlExecutor` | SQL 执行器，执行查询和更新 |
| `MapperProxy` | Mapper 接口代理处理器 |
| `MapperRegistry` | Mapper 注册中心 |
| `DatabaseManager` | 数据库连接管理 |

**使用示例：**

```java
// 定义 Mapper 接口
@Mapper
public interface UserMapper {
    @Select("SELECT * FROM users WHERE id = #{id}")
    User findById(Long id);

    @Select("SELECT * FROM users")
    List<User> findAll();

    @Insert("INSERT INTO users(name, email) VALUES(#{name}, #{email})")
    int insert(@Param("name") String name, @Param("email") String email);
}

// 使用
SqlSession session = new DefaultSqlSession();
UserMapper mapper = session.getMapper(UserMapper.class);

// 查询
User user = mapper.findById(1L);
List<User> users = mapper.findAll();

// 插入
int rows = mapper.insert("张三", "zhangsan@example.com");
session.commit();

// 事务回滚
try {
    // 业务操作
    session.rollback();
} catch (Exception e) {
    session.rollback();
}
```

## 技术栈

- **后端框架**: 自研轻量级框架
- **数据库**: MySQL 8.0.33
- **连接池**: HikariCP 5.0.1
- **JDK 版本**: 17/21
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

2. 安装 my-lombok 到本地仓库
```bash
mvn clean install -pl my-lombok
```

3. 编译整个项目
```bash
mvn clean compile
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
3. 通过 `SqlSession.getMapper()` 获取代理实例

### 自定义结果映射

```java
@Select("SELECT user_id, user_name FROM users")
@Results({
    @Results.Result(column = "user_id", property = "id"),
    @Results.Result(column = "user_name", property = "name")
})
List<User> findAll();
```

## 项目状态

- [x] 数据库连接管理
- [x] SQL 执行器
- [x] Mapper 接口代理
- [x] 结果集自动映射
- [x] 事务管理
- [ ] 视频管理业务功能开发中

## 注意事项

1. `my-lombok` 模块需要特殊的编译器参数才能正常工作
2. IDE 中可能需要启用注解处理（Annotation Processing）
3. 建议使用命令行 Maven 进行构建

## 许可证

内部项目，仅供学习使用
