package model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

/**
 * 聊天消息实体类
 * 表示聊天系统中的各种消息
 */
public class ChatMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    private long id;                   // 消息ID
    private MessageType type;          // 消息类型
    private String sender;             // 发送者用户名
    private String receiver;           // 接收者用户名（私聊时使用）
    private String room;               // 聊天室ID（群聊时使用）
    private String content;            // 消息内容
    private MessageContentType contentType; // 消息内容类型
    private String fileUrl;            // 文件URL（文件消息时使用）
    private Timestamp sendTime;        // 发送时间
    private Timestamp readTime;        // 阅读时间
    private long replyToId;            // 回复的消息ID
    private boolean isDeleted;         // 是否已删除
    private Map<String, Object> extraData; // 额外数据

    // 消息内容类型枚举
    public enum MessageContentType {
        TEXT("文本"),
        IMAGE("图片"),
        FILE("文件"),
        VOICE("语音"),
        VIDEO("视频"),
        SYSTEM("系统");

        private final String description;

        MessageContentType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // 默认构造函数
    public ChatMessage() {
        this.type = MessageType.PRIVATE_MESSAGE;
        this.contentType = MessageContentType.TEXT;
        this.sendTime = new Timestamp(System.currentTimeMillis());
        this.isDeleted = false;
        this.extraData = new HashMap<>();
    }

    // 构造函数 - 私聊消息
    public ChatMessage(String sender, String receiver, String content) {
        this();
        this.type = MessageType.PRIVATE_MESSAGE;
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
    }

    // 构造函数 - 群聊消息
    public ChatMessage(String sender, String room, String content, boolean isGroupMessage) {
        this();
        this.type = MessageType.GROUP_MESSAGE;
        this.sender = sender;
        this.room = room;
        this.content = content;
    }

    // 构造函数 - 系统消息
    public ChatMessage(String content) {
        this();
        this.type = MessageType.SYSTEM_MESSAGE;
        this.content = content;
        this.contentType = MessageContentType.SYSTEM;
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public MessageContentType getContentType() {
        return contentType;
    }

    public void setContentType(MessageContentType contentType) {
        this.contentType = contentType;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public Timestamp getSendTime() {
        return sendTime;
    }

    public void setSendTime(Timestamp sendTime) {
        this.sendTime = sendTime;
    }

    public Timestamp getReadTime() {
        return readTime;
    }

    public void setReadTime(Timestamp readTime) {
        this.readTime = readTime;
    }

    public long getReplyToId() {
        return replyToId;
    }

    public void setReplyToId(long replyToId) {
        this.replyToId = replyToId;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }

    public Map<String, Object> getExtraData() {
        return extraData;
    }

    public void setExtraData(Map<String, Object> extraData) {
        this.extraData = extraData;
    }

    // 便捷方法：添加额外数据
    public void addExtraData(String key, Object value) {
        if (this.extraData == null) {
            this.extraData = new HashMap<>();
        }
        this.extraData.put(key, value);
    }

    // 便捷方法：获取额外数据
    public Object getExtraData(String key) {
        return extraData != null ? extraData.get(key) : null;
    }

    // 判断是否为私聊消息
    public boolean isPrivateMessage() {
        return type == MessageType.PRIVATE_MESSAGE && receiver != null;
    }

    // 判断是否为群聊消息
    public boolean isGroupMessage() {
        return type == MessageType.GROUP_MESSAGE && room != null;
    }

    // 判断是否为系统消息
    public boolean isSystemMessage() {
        return type.isSystemMessage() || contentType == MessageContentType.SYSTEM;
    }

    // 判断是否为文件消息
    public boolean isFileMessage() {
        return contentType == MessageContentType.IMAGE ||
               contentType == MessageContentType.FILE ||
               contentType == MessageContentType.VOICE ||
               contentType == MessageContentType.VIDEO;
    }

    // 获取消息的目标（用于路由）
    public String getTarget() {
        if (isPrivateMessage()) {
            return receiver;
        } else if (isGroupMessage()) {
            return room;
        }
        return null;
    }

    // 创建回复消息
    public ChatMessage createReply(String replyContent) {
        ChatMessage reply = new ChatMessage();
        reply.setType(this.type);
        reply.setSender(this.sender);
        reply.setReceiver(this.receiver);
        reply.setRoom(this.room);
        reply.setContent(replyContent);
        reply.setReplyToId(this.id);
        reply.setContentType(MessageContentType.TEXT);
        return reply;
    }

    @Override
    public String toString() {
        return "ChatMessage{" +
                "id=" + id +
                ", type=" + type +
                ", sender='" + sender + '\'' +
                ", receiver='" + receiver + '\'' +
                ", room='" + room + '\'' +
                ", content='" + content + '\'' +
                ", sendTime=" + sendTime +
                '}';
    }
}