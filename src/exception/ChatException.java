package exception;

/**
 * 聊天系统异常基类
 * 所有聊天系统相关异常的父类
 */
public class ChatException extends Exception {
    private int errorCode;
    private String errorMessage;

    public ChatException() {
        super();
        this.errorCode = -1;
        this.errorMessage = "未知错误";
    }

    public ChatException(String message) {
        super(message);
        this.errorMessage = message;
        this.errorCode = -1;
    }

    public ChatException(String message, Throwable cause) {
        super(message, cause);
        this.errorMessage = message;
        this.errorCode = -1;
    }

    public ChatException(int errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.errorMessage = message;
    }

    public ChatException(int errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.errorMessage = message;
    }

    public int getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(int errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public String toString() {
        return "ChatException{" +
                "errorCode=" + errorCode +
                ", errorMessage='" + errorMessage + '\'' +
                '}';
    }
}