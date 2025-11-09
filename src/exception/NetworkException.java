package exception;

/**
 * 网络相关异常
 * 处理网络连接、通信等异常
 */
public class NetworkException extends ChatException {

    // 网络错误代码
    public static final int CONNECTION_FAILED = 1001;
    public static final int CONNECTION_LOST = 1002;
    public static final int SEND_FAILED = 1003;
    public static final int RECEIVE_FAILED = 1004;
    public static final int TIMEOUT = 1005;
    public static final int SERVER_UNAVAILABLE = 1006;
    public static final int INVALID_PROTOCOL = 1007;

    public NetworkException(int errorCode, String message) {
        super(errorCode, message);
    }

    public NetworkException(int errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }

    public NetworkException(String message) {
        super(message);
    }

    public NetworkException(String message, Throwable cause) {
        super(message, cause);
    }

    // 静态工厂方法
    public static NetworkException connectionFailed(String serverAddress, Throwable cause) {
        return new NetworkException(CONNECTION_FAILED,
            "连接服务器失败: " + serverAddress, cause);
    }

    public static NetworkException connectionLost(String reason) {
        return new NetworkException(CONNECTION_LOST,
            "连接已断开: " + reason);
    }

    public static NetworkException sendFailed(String message, Throwable cause) {
        return new NetworkException(SEND_FAILED,
            "发送消息失败: " + message, cause);
    }

    public static NetworkException receiveFailed(Throwable cause) {
        return new NetworkException(RECEIVE_FAILED,
            "接收消息失败", cause);
    }

    public static NetworkException timeout(String operation) {
        return new NetworkException(TIMEOUT,
            "操作超时: " + operation);
    }

    public static NetworkException serverUnavailable() {
        return new NetworkException(SERVER_UNAVAILABLE,
            "服务器不可用");
    }

    public static NetworkException invalidProtocol(String protocol) {
        return new NetworkException(INVALID_PROTOCOL,
            "无效的协议: " + protocol);
    }
}