package model;

import java.io.Serializable;

/**
 * 消息类型枚举
 * 定义聊天系统中所有可能的消息类型
 */
public enum MessageType implements Serializable {
    // 用户认证相关
    USER_LOGIN,           // 用户登录请求
    USER_LOGOUT,          // 用户登出请求
    USER_REGISTER,        // 用户注册请求
    LOGIN_RESPONSE,       // 登录响应
    LOGOUT_RESPONSE,      // 登出响应
    REGISTER_RESPONSE,    // 注册响应

    // 用户信息相关
    USER_INFO_UPDATE,     // 用户信息更新
    USER_STATUS_CHANGE,   // 用户状态变更
    USER_LIST_REQUEST,    // 获取用户列表请求
    USER_LIST_RESPONSE,   // 用户列表响应
    ONLINE_USERS,         // 在线用户列表

    // 聊天消息相关
    PRIVATE_MESSAGE,      // 私聊消息
    GROUP_MESSAGE,        // 群聊消息
    MESSAGE_DELIVERED,    // 消息送达确认
    MESSAGE_READ,         // 消息已读确认
    MESSAGE_HISTORY_REQUEST,  // 获取历史消息请求
    MESSAGE_HISTORY_RESPONSE, // 历史消息响应
    MESSAGE_DELETE,       // 删除消息
    MESSAGE_RECALL,       // 撤回消息

    // 聊天室相关
    CREATE_ROOM,          // 创建聊天室
    JOIN_ROOM,            // 加入聊天室
    LEAVE_ROOM,           // 离开聊天室
    ROOM_LIST_REQUEST,    // 获取聊天室列表请求
    ROOM_LIST_RESPONSE,   // 聊天室列表响应
    ROOM_INFO_UPDATE,     // 聊天室信息更新
    ROOM_MEMBERS_REQUEST, // 获取聊天室成员请求
    ROOM_MEMBERS_RESPONSE,// 聊天室成员响应
    DELETE_ROOM,          // 删除聊天室

    // 好友相关
    ADD_FRIEND,           // 添加好友请求
    FRIEND_REQUEST,       // 好友请求通知
    FRIEND_RESPONSE,      // 好友请求响应
    DELETE_FRIEND,        // 删除好友
    FRIEND_LIST_REQUEST,  // 获取好友列表请求
    FRIEND_LIST_RESPONSE, // 好友列表响应

    // 文件传输相关
    FILE_TRANSFER_REQUEST,// 文件传输请求
    FILE_TRANSFER_RESPONSE,// 文件传输响应
    FILE_DATA,            // 文件数据
    FILE_COMPLETE,        // 文件传输完成

    // 系统消息相关
    SYSTEM_MESSAGE,       // 系统消息
    NOTIFICATION,         // 通知消息
    ERROR_MESSAGE,        // 错误消息

    // 心跳和连接相关
    HEARTBEAT,            // 心跳消息
    HEARTBEAT_RESPONSE,   // 心跳响应
    CONNECT_REQUEST,      // 连接请求
    CONNECT_RESPONSE,     // 连接响应
    DISCONNECT;           // 断开连接

    /**
     * 判断是否为系统消息
     */
    public boolean isSystemMessage() {
        return this == SYSTEM_MESSAGE || this == NOTIFICATION || this == ERROR_MESSAGE;
    }

    /**
     * 判断是否为认证相关消息
     */
    public boolean isAuthMessage() {
        return this == USER_LOGIN || this == USER_LOGOUT || this == USER_REGISTER ||
               this == LOGIN_RESPONSE || this == LOGOUT_RESPONSE || this == REGISTER_RESPONSE;
    }

    /**
     * 判断是否为聊天消息
     */
    public boolean isChatMessage() {
        return this == PRIVATE_MESSAGE || this == GROUP_MESSAGE || this == MESSAGE_DELIVERED ||
               this == MESSAGE_READ || this == MESSAGE_DELETE || this == MESSAGE_RECALL;
    }

    /**
     * 判断是否为请求类型消息
     */
    public boolean isRequest() {
        return this.name().endsWith("_REQUEST") ||
               this == USER_LOGIN || this == USER_REGISTER ||
               this == MESSAGE_HISTORY_REQUEST || this == ROOM_LIST_REQUEST ||
               this == FRIEND_LIST_REQUEST;
    }

    /**
     * 判断是否为响应类型消息
     */
    public boolean isResponse() {
        return this.name().endsWith("_RESPONSE") ||
               this == LOGIN_RESPONSE || this == LOGOUT_RESPONSE || this == REGISTER_RESPONSE ||
               this == MESSAGE_HISTORY_RESPONSE || this == ROOM_MEMBERS_RESPONSE ||
               this == FRIEND_LIST_RESPONSE;
    }
}