package com.topview.core;

import com.topview.session.SqlSession;
import com.topview.session.SqlSessionFactory;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.function.Function;

// 数据库管理类，负责数据库的连接、断开、执行SQL语句等
public class DatabaseManager {
    
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);

    private static final String CONFIG_FILE = "hikari.properties";
    private static HikariDataSource dataSource;

    static {
        try {
            logger.info("正在初始化数据库连接池...");
            Properties p = new Properties();

            try (InputStream is = DatabaseManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                if (is != null) {
                    p.load(is);
                    logger.debug("成功加载配置文件: {}", CONFIG_FILE);
                } else {
                    throw new RuntimeException("配置文件不存在");
                }
            }

            // 支持环境变量覆盖配置文件
            String dbHost = System.getenv("DB_HOST");
            String dbPort = System.getenv("DB_PORT");
            String dbName = System.getenv("DB_NAME");
            String dbUser = System.getenv("DB_USER");
            String dbPassword = System.getenv("DB_PASSWORD");

            String jdbcUrl;
            if (dbHost != null && !dbHost.isEmpty()) {
                // 使用环境变量构建 JDBC URL
                jdbcUrl = "jdbc:mysql://" + dbHost + ":" + 
                         (dbPort != null ? dbPort : "3306") + "/" + 
                         (dbName != null ? dbName : "video_management") + 
                         "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai";
                logger.info("使用环境变量配置数据库连接: {}", dbHost);
            } else {
                // 使用配置文件中的 jdbcUrl
                jdbcUrl = p.getProperty("jdbcUrl");
            }

            if (jdbcUrl == null || jdbcUrl.isEmpty()) {
                throw new RuntimeException("配置文件中缺少 jdbcUrl");
            }

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(jdbcUrl);
            config.setUsername(dbUser != null ? dbUser : p.getProperty("username"));
            config.setPassword(dbPassword != null ? dbPassword : p.getProperty("password"));

            String maxPoolSize = p.getProperty("maximumPoolSize");
            if (maxPoolSize != null && !maxPoolSize.isEmpty()) {
                config.setMaximumPoolSize(Integer.parseInt(maxPoolSize));
            }

            String minIdle = p.getProperty("minimumIdle");
            if (minIdle != null && !minIdle.isEmpty()) {
                config.setMinimumIdle(Integer.parseInt(minIdle));
            }

            String idleTimeout = p.getProperty("idleTimeout");
            if (idleTimeout != null && !idleTimeout.isEmpty()) {
                config.setIdleTimeout(Integer.parseInt(idleTimeout));
            }

            String connectionTimeout = p.getProperty("connectionTimeout");
            if (connectionTimeout != null && !connectionTimeout.isEmpty()) {
                config.setMaxLifetime(Long.parseLong(connectionTimeout));
            }

            String validationTimeout = p.getProperty("validationTimeout");
            if (validationTimeout != null && !validationTimeout.isEmpty()) {
                config.setValidationTimeout(Long.parseLong(validationTimeout));
            }

            dataSource = new HikariDataSource(config);
            logger.info("数据库连接池初始化成功");
        } catch (Exception e) {
            logger.error("数据库连接池初始化失败", e);
        }
    }

    // 从连接池获取连接
    public static Connection getConnection() throws SQLException {
        logger.debug("从连接池获取数据库连接");
        return dataSource.getConnection();
    }

    //关闭连接池
    public static void closeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            logger.info("关闭数据库连接池");
            dataSource.close();
        }
    }

    //释放连接
    public static void releaseConnection(Connection connection) throws SQLException {
        if (connection != null && !connection.isClosed()) {
            logger.debug("释放数据库连接");
            connection.close();
        }
    }

    public static <T> T executeWithSession(SqlSessionFactory factory, Function<SqlSession, T> action) {
        logger.debug("开始执行数据库操作（带返回值）");
        SqlSession sqlSession = factory.getSqlSession();
        try {
            T result = action.apply(sqlSession);
            sqlSession.commit();
            logger.debug("数据库操作成功，已提交事务");
            return result;
        } catch (Exception e) {
            logger.error("数据库操作失败，回滚事务", e);
            sqlSession.rollback();
            throw new RuntimeException("数据库操作失败", e);
        } finally {
            sqlSession.close();
            logger.debug("数据库会话已关闭");
        }
    }

    public static void executeWithSession(SqlSessionFactory factory, Consumer<SqlSession> action) {
        logger.debug("开始执行数据库操作（无返回值）");
        executeWithSession(factory, session -> {
            action.accept(session);
            return null;
        });
    }

    // //执行查询
    // public static ResultSet query(String sql, Object... params) throws SQLException {
    //     Connection connection = getConnection();
    //     PreparedStatement statement = connection.prepareStatement(sql);
    //     for(int i = 0; i < params.length; i++){
    //         statement.setObject(i + 1, params[i]);
    //     }
    //     ResultSet resultSet = statement.executeQuery();
    //     return resultSet;
    // }
}
