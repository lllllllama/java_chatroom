package util;

import exception.DatabaseException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 数据库工具类
 * 提供数据库连接管理和基本操作功能
 */
public class DatabaseUtil {

    private static String driver;
    private static String url;
    private static String username;
    private static String password;

    // 连接池配置
    private static final int MAX_POOL_SIZE = 20;
    private static final int INITIAL_POOL_SIZE = 5;
    private static final int MAX_IDLE_TIME = 300000; // 5分钟

    private static List<Connection> connectionPool = new ArrayList<>();
    private static List<Connection> usedConnections = new ArrayList<>();

    static {
        loadDatabaseConfig();
        initializeConnectionPool();
    }

    /**
     * 加载数据库配置
     */
    private static void loadDatabaseConfig() {
        try {
            // 尝试从配置文件加载
            ConfigUtil.loadConfig("database/db_config.properties");

            driver = ConfigUtil.getString("db.driver", "com.mysql.cj.jdbc.Driver");
            url = ConfigUtil.getString("db.url", "jdbc:mysql://localhost:3306/java_chatroom?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai");
            username = ConfigUtil.getString("db.username", "root");
            password = ConfigUtil.getString("db.password", "123456");

            // 加载驱动
            Class.forName(driver);
            System.out.println("数据库配置加载成功");

        } catch (ClassNotFoundException e) {
            throw new DatabaseException(2010, "数据库驱动加载失败: " + driver, e);
        } catch (Exception e) {
            System.err.println("加载数据库配置失败，使用默认配置: " + e.getMessage());
            // 使用默认配置
            driver = "com.mysql.cj.jdbc.Driver";
            url = "jdbc:mysql://localhost:3306/java_chatroom?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai";
            username = "root";
            password = "123456";
            try {
                Class.forName(driver);
            } catch (ClassNotFoundException ex) {
                throw new DatabaseException(2010, "默认数据库驱动加载失败", ex);
            }
        }
    }

    /**
     * 初始化连接池
     */
    private static void initializeConnectionPool() {
        try {
            for (int i = 0; i < INITIAL_POOL_SIZE; i++) {
                Connection connection = createNewConnection();
                if (connection != null) {
                    connectionPool.add(connection);
                }
            }
            System.out.println("数据库连接池初始化完成，初始连接数: " + connectionPool.size());
        } catch (Exception e) {
            System.err.println("初始化数据库连接池失败: " + e.getMessage());
        }
    }

    /**
     * 创建新的数据库连接
     */
    private static Connection createNewConnection() {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            System.err.println("创建数据库连接失败: " + e.getMessage());
            return null;
        }
    }

    /**
     * 从连接池获取连接
     */
    public static synchronized Connection getConnection() throws DatabaseException {
        if (!connectionPool.isEmpty()) {
            Connection connection = connectionPool.remove(connectionPool.size() - 1);
            usedConnections.add(connection);
            return connection;
        } else if (usedConnections.size() < MAX_POOL_SIZE) {
            Connection connection = createNewConnection();
            if (connection != null) {
                usedConnections.add(connection);
                return connection;
            }
        }
        throw new DatabaseException(DatabaseException.CONNECTION_ERROR, "数据库连接池已满");
    }

    /**
     * 释放连接回连接池
     */
    public static synchronized void releaseConnection(Connection connection) {
        if (connection != null && usedConnections.remove(connection)) {
            try {
                if (!connection.isClosed()) {
                    connectionPool.add(connection);
                } else {
                    // 如果连接已关闭，创建新连接替换
                    Connection newConnection = createNewConnection();
                    if (newConnection != null) {
                        connectionPool.add(newConnection);
                    }
                }
            } catch (SQLException e) {
                System.err.println("检查连接状态失败: " + e.getMessage());
                Connection newConnection = createNewConnection();
                if (newConnection != null) {
                    connectionPool.add(newConnection);
                }
            }
        }
    }

    /**
     * 关闭连接
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("关闭数据库连接失败: " + e.getMessage());
            }
        }
    }

    /**
     * 关闭Statement
     */
    public static void closeStatement(Statement statement) {
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException e) {
                System.err.println("关闭Statement失败: " + e.getMessage());
            }
        }
    }

    /**
     * 关闭ResultSet
     */
    public static void closeResultSet(ResultSet resultSet) {
        if (resultSet != null) {
            try {
                resultSet.close();
            } catch (SQLException e) {
                System.err.println("关闭ResultSet失败: " + e.getMessage());
            }
        }
    }

    /**
     * 关闭所有资源
     */
    public static void closeResources(Connection connection, Statement statement, ResultSet resultSet) {
        closeResultSet(resultSet);
        closeStatement(statement);
        releaseConnection(connection); // 使用releaseConnection而不是closeConnection
    }

    /**
     * 执行查询
     */
    public static ResultSet executeQuery(String sql, Object... params) throws DatabaseException {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = getConnection();
            statement = connection.prepareStatement(sql);

            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }

            return statement.executeQuery();
        } catch (SQLException e) {
            closeResources(connection, statement, null);
            throw new DatabaseException(DatabaseException.QUERY_ERROR, sql, e);
        }
    }

    /**
     * 执行更新操作（INSERT, UPDATE, DELETE）
     */
    public static int executeUpdate(String sql, Object... params) throws DatabaseException {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = getConnection();
            statement = connection.prepareStatement(sql);

            for (int i = 0; i < params.length; i++) {
                statement.setObject(i + 1, params[i]);
            }

            return statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.UPDATE_ERROR, sql, e);
        } finally {
            closeResources(connection, statement, null);
        }
    }

    /**
     * 执行批量更新
     */
    public static int[] executeBatch(String sql, List<Object[]> paramsList) throws DatabaseException {
        Connection connection = null;
        PreparedStatement statement = null;

        try {
            connection = getConnection();
            statement = connection.prepareStatement(sql);

            for (Object[] params : paramsList) {
                for (int i = 0; i < params.length; i++) {
                    statement.setObject(i + 1, params[i]);
                }
                statement.addBatch();
            }

            return statement.executeBatch();
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.UPDATE_ERROR, sql, e);
        } finally {
            closeResources(connection, statement, null);
        }
    }

    /**
     * 检查数据库连接是否有效
     */
    public static boolean testConnection() {
        Connection connection = null;
        try {
            connection = getConnection();
            return connection != null && !connection.isClosed();
        } catch (Exception e) {
            System.err.println("测试数据库连接失败: " + e.getMessage());
            return false;
        } finally {
            if (connection != null) {
                releaseConnection(connection);
            }
        }
    }

    /**
     * 获取数据库连接池状态
     */
    public static String getPoolStatus() {
        return String.format("连接池状态 - 可用连接: %d, 使用中连接: %d, 总连接数: %d",
                connectionPool.size(), usedConnections.size(),
                connectionPool.size() + usedConnections.size());
    }

    /**
     * 关闭所有连接
     */
    public static synchronized void shutdown() {
        // 关闭使用中的连接
        for (Connection connection : usedConnections) {
            closeConnection(connection);
        }
        usedConnections.clear();

        // 关闭连接池中的连接
        for (Connection connection : connectionPool) {
            closeConnection(connection);
        }
        connectionPool.clear();

        System.out.println("数据库连接池已关闭");
    }

    /**
     * 开始事务
     */
    public static void beginTransaction(Connection connection) throws DatabaseException {
        try {
            if (connection != null && !connection.getAutoCommit()) {
                connection.setAutoCommit(false);
            }
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.TRANSACTION_ERROR, "开始事务失败", e);
        }
    }

    /**
     * 提交事务
     */
    public static void commitTransaction(Connection connection) throws DatabaseException {
        try {
            if (connection != null && !connection.getAutoCommit()) {
                connection.commit();
            }
        } catch (SQLException e) {
            throw new DatabaseException(DatabaseException.TRANSACTION_ERROR, "提交事务失败", e);
        }
    }

    /**
     * 回滚事务
     */
    public static void rollbackTransaction(Connection connection) {
        try {
            if (connection != null && !connection.getAutoCommit()) {
                connection.rollback();
            }
        } catch (SQLException e) {
            System.err.println("回滚事务失败: " + e.getMessage());
        }
    }
}