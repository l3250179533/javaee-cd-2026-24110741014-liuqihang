package com.lab.borrow.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * 数据库连接工具。
 * 配置加载顺序：环境变量优先，其次 classpath 下的 db.properties。
 * 这样部署环境可以通过环境变量注入连接信息，无需改动仓库内文件。
 */
public class DBUtil {

    private static final String PROP_FILE = "db.properties";

    private static String driver;
    private static String url;
    private static String username;
    private static String password;

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream(PROP_FILE)) {
            if (in == null) {
                throw new IllegalStateException("classpath 下缺少 " + PROP_FILE
                        + "，请复制 db.properties.example 并按本机环境修改");
            }
            Properties props = new Properties();
            props.load(in);
            driver  = pick("DB_DRIVER",  props, "jdbc.driver");
            url     = pick("DB_URL",     props, "jdbc.url");
            username = pick("DB_USER",   props, "jdbc.username");
            password = pick("DB_PASSWORD", props, "jdbc.password");
            Class.forName(driver);
        } catch (IOException | ReflectiveOperationException e) {
            throw new IllegalStateException("初始化数据库配置失败: " + e.getMessage(), e);
        }
    }

    /** 环境变量优先，取不到再读配置文件。 */
    private static String pick(String envKey, Properties props, String propKey) {
        String fromEnv = System.getenv(envKey);
        return (fromEnv != null && !fromEnv.isBlank()) ? fromEnv.trim() : props.getProperty(propKey);
    }

    /** 获取新的数据库连接（每个请求独立连接，用完即关）。 */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /** 统一释放资源，顺序：ResultSet -> Statement -> Connection。 */
    public static void release(ResultSet rs, Statement stmt, Connection conn) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException ignored) { }
        }
        if (stmt != null) {
            try { stmt.close(); } catch (SQLException ignored) { }
        }
        if (conn != null) {
            try { conn.close(); } catch (SQLException ignored) { }
        }
    }

    /** 无结果集时的重载。 */
    public static void release(Statement stmt, Connection conn) {
        release(null, stmt, conn);
    }
}
