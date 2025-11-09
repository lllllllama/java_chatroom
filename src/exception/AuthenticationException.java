package exception;

/**
 * 认证相关异常
 * 处理用户登录、注册、权限验证等异常
 */
public class AuthenticationException extends ChatException {

    // 认证错误代码
    public static final int INVALID_CREDENTIALS = 3001;
    public static final int USER_NOT_FOUND = 3002;
    public static final int USER_ALREADY_EXISTS = 3003;
    public static final int INVALID_USERNAME = 3004;
    public static final int INVALID_PASSWORD = 3005;
    public static final int ACCOUNT_LOCKED = 3006;
    public static final int ACCOUNT_EXPIRED = 3007;
    public static final int PERMISSION_DENIED = 3008;
    public static final int TOKEN_INVALID = 3009;
    public static final int SESSION_EXPIRED = 3010;

    public AuthenticationException(int errorCode, String message) {
        super(errorCode, message);
    }

    public AuthenticationException(int errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }

    // 静态工厂方法
    public static AuthenticationException invalidCredentials() {
        return new AuthenticationException(INVALID_CREDENTIALS,
            "用户名或密码错误");
    }

    public static AuthenticationException userNotFound(String username) {
        return new AuthenticationException(USER_NOT_FOUND,
            "用户不存在: " + username);
    }

    public static AuthenticationException userAlreadyExists(String username) {
        return new AuthenticationException(USER_ALREADY_EXISTS,
            "用户已存在: " + username);
    }

    public static AuthenticationException invalidUsername(String username) {
        return new AuthenticationException(INVALID_USERNAME,
            "用户名无效: " + username);
    }

    public static AuthenticationException invalidPassword() {
        return new AuthenticationException(INVALID_PASSWORD,
            "密码格式无效");
    }

    public static AuthenticationException accountLocked(String username) {
        return new AuthenticationException(ACCOUNT_LOCKED,
            "账户已被锁定: " + username);
    }

    public static AuthenticationException accountExpired(String username) {
        return new AuthenticationException(ACCOUNT_EXPIRED,
            "账户已过期: " + username);
    }

    public static AuthenticationException permissionDenied(String operation) {
        return new AuthenticationException(PERMISSION_DENIED,
            "权限不足，无法执行操作: " + operation);
    }

    public static AuthenticationException tokenInvalid() {
        return new AuthenticationException(TOKEN_INVALID,
            "认证令牌无效");
    }

    public static AuthenticationException sessionExpired() {
        return new AuthenticationException(SESSION_EXPIRED,
            "会话已过期，请重新登录");
    }
}