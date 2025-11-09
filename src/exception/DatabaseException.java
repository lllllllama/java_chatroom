package exception;

/**
 * 数据库相关异常
 * 处理数据库连接、查询等异常
 */
public class DatabaseException extends ChatException {

    // 数据库错误代码
    public static final int CONNECTION_ERROR = 2001;
    public static final int QUERY_ERROR = 2002;
    public static final int UPDATE_ERROR = 2003;
    public static final int INSERT_ERROR = 2004;
    public static final int DELETE_ERROR = 2005;
    public static final int DUPLICATE_KEY = 2006;
    public static final int FOREIGN_KEY_VIOLATION = 2007;
    public static final int DATA_NOT_FOUND = 2008;
    public static final int TRANSACTION_ERROR = 2009;
    public static final int CONFIGURATION_ERROR = 2010;

    public DatabaseException(int errorCode, String message) {
        super(errorCode, message);
    }

    public DatabaseException(int errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }

    // 静态工厂方法
    public static DatabaseException connectionError(String connectionString, Throwable cause) {
        return new DatabaseException(CONNECTION_ERROR,
            "数据库连接失败: " + connectionString, cause);
    }

    public static DatabaseException queryError(String sql, Throwable cause) {
        return new DatabaseException(QUERY_ERROR,
            "查询执行失败: " + sql, cause);
    }

    public static DatabaseException updateError(String table, Object id, Throwable cause) {
        return new DatabaseException(UPDATE_ERROR,
            "更新数据失败: " + table + " (ID: " + id + ")", cause);
    }

    public static DatabaseException insertError(String table, Throwable cause) {
        return new DatabaseException(INSERT_ERROR,
            "插入数据失败: " + table, cause);
    }

    public static DatabaseException deleteError(String table, Object id, Throwable cause) {
        return new DatabaseException(DELETE_ERROR,
            "删除数据失败: " + table + " (ID: " + id + ")", cause);
    }

    public static DatabaseException duplicateKey(String key, String table) {
        return new DatabaseException(DUPLICATE_KEY,
            "重复键值: " + key + " (表: " + table + ")");
    }

    public static DatabaseException foreignKeyViolation(String table, String key) {
        return new DatabaseException(FOREIGN_KEY_VIOLATION,
            "外键约束违反: " + table + "." + key);
    }

    public static DatabaseException dataNotFound(String table, String key) {
        return new DatabaseException(DATA_NOT_FOUND,
            "数据未找到: " + table + " (" + key + ")");
    }

    public static DatabaseException transactionError(Throwable cause) {
        return new DatabaseException(TRANSACTION_ERROR,
            "事务执行失败", cause);
    }

    public static DatabaseException configurationError(String config) {
        return new DatabaseException(CONFIGURATION_ERROR,
            "数据库配置错误: " + config);
    }
}