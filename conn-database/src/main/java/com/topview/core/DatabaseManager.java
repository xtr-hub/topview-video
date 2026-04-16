package com.topview.core;

import com.topview.session.SqlSession;
import com.topview.session.SqlSessionFactory;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.function.Function;

// 数据库管理类，负责数据库的连接、断开、执行SQL语句等
public class DatabaseManager {

    private static final String CONFIG_FILE = "hikari.properties";
    private static HikariDataSource dataSource;

    static {
        try {
            Properties p = new Properties();

            try (InputStream is = DatabaseManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                if (is != null) {
                    p.load(is);
                } else {
                    throw new RuntimeException("配置文件不存在");
                }
            }

            String jdbcUrl = p.getProperty("jdbcUrl");
            if (jdbcUrl == null || jdbcUrl.isEmpty()) {
                throw new RuntimeException("配置文件中缺少 jdbcurl");
            }

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(jdbcUrl);
            config.setUsername(p.getProperty("username"));
            config.setPassword(p.getProperty("password"));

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
        } catch (Exception e) {
            System.err.println("警告: 数据库连接池初始化失败 - " + e.getMessage());
        }
    }

    // 从连接池获取连接
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    //关闭连接池
    public static void closeDataSource() {
        if (dataSource != null || !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    //释放连接
    public static void releaseConnection(Connection connection) throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    public static <T> T executeWithSession(SqlSessionFactory factory, Function<SqlSession, T> action) {
        SqlSession sqlSession = factory.getSqlSession();
        try {
            T result = action.apply(sqlSession);
            sqlSession.commit();
            return result;
        } catch (Exception e) {
            sqlSession.rollback();
            throw new RuntimeException("数据库操作失败", e);
        } finally {
            sqlSession.close();
        }
    }

    public static void executeWithSession(SqlSessionFactory factory, Consumer<SqlSession> action) {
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
