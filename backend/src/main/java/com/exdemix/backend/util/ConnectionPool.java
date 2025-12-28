// src/main/java/com/exdemix/backend/util/ConnectionPool.java
package com.exdemix.backend.util;

import javax.sql.DataSource;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 连接池管理
 */
public class ConnectionPool {
    /**
     * 数据库连接池
     */
    private static HikariDataSource dataSource;

    static {
        try {
            Properties props = new Properties();
            try (InputStream input = ConnectionPool.class.getClassLoader()
                    .getResourceAsStream("database.properties")) {
                if (input == null) {
                    throw new RuntimeException("无法找到 database.properties 文件");
                }
                props.load(input);
            }
            
            HikariConfig config = new HikariConfig();
            config.setDriverClassName(props.getProperty("db.driver"));
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.username"));
            config.setPassword(props.getProperty("db.password"));

            config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.maxActive", "20")));
            config.setMinimumIdle(Integer.parseInt(props.getProperty("db.minIdle", "5")));
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);
            
            dataSource = new HikariDataSource(config);
        } catch (IOException e) {
            throw new RuntimeException("初始化数据库连接池失败", e);
        }
    }
    
    public static DataSource getDataSource() {
        return dataSource;
    }

    /**
     * 获取数据库连接
     * @return 数据库连接
     * @throws SQLException 数据库连接获取失败
     */
    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}
