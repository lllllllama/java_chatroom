package util;

import model.ChatMessage;
import model.MessageType;

import java.util.regex.Pattern;

/**
 * 消息工具类
 * 提供消息处理、验证、格式化等常用方法
 */
public class MessageUtil {

    // 消息长度限制
    public static final int MAX_MESSAGE_LENGTH = 1000;
    public static final int MAX_USERNAME_LENGTH = 50;
    public static final int MAX_ROOM_NAME_LENGTH = 100;

    // 敏感词过滤器（简单示例）
    private static final String[] SENSITIVE_WORDS = {
        "垃圾", "骗子", "笨蛋", "白痴", "蠢货"
    };

    // URL匹配正则表达式
    private static final Pattern URL_PATTERN = Pattern.compile(
        "https?://[\\w\\-]+(\\.[\\w\\-]+)+([\\w\\-\\.,@?^=%&:/~\\+#]*[\\w\\-\\@?^=%&/~\\+#])?",
        Pattern.CASE_INSENSITIVE
    );

    /**
     * 验证消息内容是否有效
     */
    public static boolean isValidMessage(String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }

        // 检查长度
        if (content.length() > MAX_MESSAGE_LENGTH) {
            return false;
        }

        // 检查是否只包含空白字符
        if (content.trim().isEmpty()) {
            return false;
        }

        return true;
    }

    /**
     * 验证用户名是否有效
     */
    public static boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }

        // 检查长度
        if (username.length() > MAX_USERNAME_LENGTH || username.length() < 3) {
            return false;
        }

        // 检查是否只包含字母、数字、下划线
        return username.matches("^[a-zA-Z0-9_]+$");
    }

    /**
     * 验证聊天室名称是否有效
     */
    public static boolean isValidRoomName(String roomName) {
        if (roomName == null || roomName.trim().isEmpty()) {
            return false;
        }

        // 检查长度
        if (roomName.length() > MAX_ROOM_NAME_LENGTH || roomName.length() < 2) {
            return false;
        }

        // 检查是否包含特殊字符
        return !roomName.matches(".*[<>\"'&].*");
    }

    /**
     * 过滤敏感词
     */
    public static String filterSensitiveWords(String content) {
        if (content == null || content.trim().isEmpty()) {
            return content;
        }

        String filtered = content;
        for (String word : SENSITIVE_WORDS) {
            filtered = filtered.replaceAll(word, "***");
        }
        return filtered;
    }

    /**
     * 检查消息是否包含敏感词
     */
    public static boolean containsSensitiveWords(String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }

        String lowerContent = content.toLowerCase();
        for (String word : SENSITIVE_WORDS) {
            if (lowerContent.contains(word.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 提取消息中的URL
     */
    public static String extractUrls(String content) {
        if (content == null || content.trim().isEmpty()) {
            return "";
        }

        StringBuilder urls = new StringBuilder();
        java.util.regex.Matcher matcher = URL_PATTERN.matcher(content);

        while (matcher.find()) {
            if (urls.length() > 0) {
                urls.append("\n");
            }
            urls.append(matcher.group());
        }

        return urls.toString();
    }

    /**
     * 检查消息是否包含URL
     */
    public static boolean containsUrl(String content) {
        if (content == null || content.trim().isEmpty()) {
            return false;
        }
        return URL_PATTERN.matcher(content).find();
    }

    /**
     * 转义HTML特殊字符
     */
    public static String escapeHtml(String content) {
        if (content == null) {
            return "";
        }

        return content.replace("&", "&amp;")
                     .replace("<", "&lt;")
                     .replace(">", "&gt;")
                     .replace("\"", "&quot;")
                     .replace("'", "&#x27;");
    }

    /**
     * 格式化消息内容用于显示
     */
    public static String formatMessageForDisplay(String content) {
        if (content == null) {
            return "";
        }

        // 转义HTML字符
        String formatted = escapeHtml(content);

        // 处理换行
        formatted = formatted.replace("\n", "<br>");

        // 将URL转换为可点击链接
        formatted = URL_PATTERN.matcher(formatted).replaceAll("<a href=\"$0\">$0</a>");

        return formatted;
    }

    /**
     * 创建系统消息
     */
    public static ChatMessage createSystemMessage(String content) {
        ChatMessage message = new ChatMessage();
        message.setType(MessageType.SYSTEM_MESSAGE);
        message.setContent(content);
        message.setSendTime(new java.sql.Timestamp(System.currentTimeMillis()));
        return message;
    }

    /**
     * 创建用户状态变更消息
     */
    public static ChatMessage createUserStatusMessage(String username, String status) {
        String content = String.format("用户 %s 状态变更为: %s", username, status);
        return createSystemMessage(content);
    }

    /**
     * 创建聊天室系统消息
     */
    public static ChatMessage createRoomSystemMessage(String roomName, String action, String username) {
        String content;
        switch (action.toLowerCase()) {
            case "join":
                content = String.format("用户 %s 加入了聊天室 %s", username, roomName);
                break;
            case "leave":
                content = String.format("用户 %s 离开了聊天室 %s", username, roomName);
                break;
            case "create":
                content = String.format("聊天室 %s 已创建", roomName);
                break;
            case "delete":
                content = String.format("聊天室 %s 已删除", roomName);
                break;
            default:
                content = String.format("聊天室 %s: %s - %s", roomName, action, username);
        }
        return createSystemMessage(content);
    }

    /**
     * 截断消息内容
     */
    public static String truncateMessage(String content, int maxLength) {
        if (content == null) {
            return "";
        }

        if (content.length() <= maxLength) {
            return content;
        }

        return content.substring(0, maxLength - 3) + "...";
    }

    /**
     * 统计消息中的字符数、单词数等
     */
    public static MessageStatistics getMessageStatistics(String content) {
        if (content == null) {
            return new MessageStatistics();
        }

        MessageStatistics stats = new MessageStatistics();
        stats.charCount = content.length();
        stats.charCountWithoutSpaces = content.replaceAll("\\s+", "").length();
        stats.wordCount = content.trim().isEmpty() ? 0 : content.trim().split("\\s+").length;
        stats.lineCount = content.isEmpty() ? 0 : content.split("\n").length;
        stats.containsUrl = containsUrl(content);
        stats.containsSensitiveWords = containsSensitiveWords(content);

        return stats;
    }

    /**
     * 消息统计信息内部类
     */
    public static class MessageStatistics {
        public int charCount;              // 字符数
        public int charCountWithoutSpaces; // 不含空格的字符数
        public int wordCount;              // 单词数
        public int lineCount;              // 行数
        public boolean containsUrl;        // 是否包含URL
        public boolean containsSensitiveWords; // 是否包含敏感词

        @Override
        public String toString() {
            return String.format("字符: %d, 单词: %d, 行数: %d, URL: %s, 敏感词: %s",
                    charCount, wordCount, lineCount, containsUrl, containsSensitiveWords);
        }
    }
}