# Java多线程网络聊天室开发文档

## 项目概述

这是一个基于Java的多线程网络聊天室系统，实现了客户端-服务器架构的即时通讯功能。

### 技术栈
- **Java SE**: 核心开发语言
- **Java Swing**: 图形用户界面
- **Java Socket**: 网络通信
- **JDBC**: 数据库操作
- **MySQL**: 数据存储
- **多线程**: 并发处理

### 项目结构
```
java_chatroom/
├── src/                    # 源代码目录
│   ├── server/            # 服务器端代码
│   ├── client/            # 客户端代码
│   ├── ui/                # 用户界面
│   ├── model/             # 数据模型
│   ├── util/              # 工具类
│   └── exception/         # 异常类
├── database/              # 数据库脚本
├── config/                # 配置文件
├── docs/                  # 文档
└── lib/                   # 依赖库
```

## 架构设计

### 服务器端架构

#### 核心组件
1. **ChatServer**: 主服务器类
   - 监听客户端连接
   - 管理线程池
   - 处理服务器生命周期

2. **ClientHandler**: 客户端处理器
   - 处理单个客户端的连接
   - 消息接收和发送
   - 用户认证

3. **MessageRouter**: 消息路由器
   - 消息转发和路由
   - 用户状态管理
   - 聊天室管理

4. **DatabaseManager**: 数据库管理器
   - 用户信息管理
   - 消息存储
   - 聊天室管理

#### 线程模型
```
主线程 (ChatServer)
├── 监听线程 (ServerSocket)
├── 线程池 (ExecutorService)
│   ├── ClientHandler-1
│   ├── ClientHandler-2
│   └── ClientHandler-N
├── 消息路由线程 (MessageRouter)
└── 数据库操作线程 (DatabaseManager)
```

### 客户端架构

#### 核心组件
1. **ChatClient**: 主客户端类
   - 网络连接管理
   - 消息发送和接收
   - 状态管理

2. **MessageSender**: 消息发送器
   - 消息序列化
   - 网络传输
   - 错误处理

3. **MessageReceiver**: 消息接收器
   - 消息反序列化
   - 消息分发
   - 心跳检测

4. **Swing界面**: 图形用户界面
   - 登录界面 (LoginFrame)
   - 注册界面 (RegisterFrame)
   - 主聊天界面 (MainChatFrame)

## 通信协议

### 消息类型
```java
public enum MessageType {
    // 用户认证
    USER_LOGIN, USER_LOGOUT, USER_REGISTER,
    LOGIN_RESPONSE, LOGOUT_RESPONSE, REGISTER_RESPONSE,

    // 聊天消息
    PRIVATE_MESSAGE, GROUP_MESSAGE, MESSAGE_DELIVERED,

    // 聊天室
    CREATE_ROOM, JOIN_ROOM, LEAVE_ROOM,
    ROOM_LIST_REQUEST, ROOM_LIST_RESPONSE,

    // 系统消息
    SYSTEM_MESSAGE, ERROR_MESSAGE, HEARTBEAT
}
```

### 消息格式
```java
public class ChatMessage implements Serializable {
    private MessageType type;      // 消息类型
    private String sender;         // 发送者
    private String receiver;       // 接收者（私聊）
    private String room;           // 聊天室（群聊）
    private String content;        // 消息内容
    private Timestamp sendTime;    // 发送时间
    // ... 其他字段
}
```

### 通信流程
1. **用户登录**
   ```
   客户端 → 服务器: USER_LOGIN (username:password)
   服务器 → 客户端: LOGIN_RESPONSE (SUCCESS/ERROR:message)
   ```

2. **私聊消息**
   ```
   发送者 → 服务器: PRIVATE_MESSAGE (receiver:content)
   服务器 → 接收者: PRIVATE_MESSAGE (sender:content)
   ```

3. **群聊消息**
   ```
   发送者 → 服务器: GROUP_MESSAGE (room:content)
   服务器 → 所有成员: GROUP_MESSAGE (sender:room:content)
   ```

## 数据库设计

### 用户表 (users)
```sql
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(100),
    email VARCHAR(100),
    status ENUM('online', 'offline', 'busy') DEFAULT 'offline',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### 聊天消息表 (chat_messages)
```sql
CREATE TABLE chat_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id INT NOT NULL,
    receiver_id INT DEFAULT NULL,
    room_id VARCHAR(50) DEFAULT NULL,
    message_type ENUM('text', 'image', 'file') DEFAULT 'text',
    content TEXT NOT NULL,
    send_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(id),
    FOREIGN KEY (receiver_id) REFERENCES users(id)
);
```

### 聊天室表 (chat_rooms)
```sql
CREATE TABLE chat_rooms (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    creator_id INT NOT NULL,
    max_members INT DEFAULT 100,
    is_private BOOLEAN DEFAULT FALSE,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## 开发指南

### 环境搭建
1. 安装JDK 8+
2. 安装MySQL 5.7+
3. 导入数据库脚本
4. 配置项目参数
5. 编译和运行

### 编码规范
- 使用驼峰命名法
- 类名首字母大写
- 方法和变量首字母小写
- 常量全大写，下划线分隔
- 添加适当的注释

### 异常处理
- 使用自定义异常类
- 捕获并处理具体异常
- 记录异常日志
- 向用户提供友好的错误信息

### 线程安全
- 使用线程安全的数据结构
- 同步共享资源访问
- 避免死锁
- 合理使用线程池

## 扩展功能

### 计划中的功能
1. **文件传输**: 支持图片和文档文件传输
2. **语音聊天**: 实时语音通话功能
3. **视频聊天**: 视频通话功能
4. **用户权限**: 管理员和普通用户权限
5. **消息加密**: 端到端加密
6. **离线消息**: 离线消息推送
7. **群组管理**: 群组创建和管理
8. **表情包**: 自定义表情包

### 技术改进
1. **连接池优化**: 更高效的数据库连接池
2. **缓存机制**: Redis缓存热点数据
3. **负载均衡**: 支持多服务器部署
4. **消息队列**: 使用消息队列处理高并发
5. **WebSocket**: 替代Socket提升性能

## 测试

### 单元测试
- 测试核心业务逻辑
- 测试数据库操作
- 测试消息处理

### 集成测试
- 测试客户端-服务器通信
- 测试多用户并发
- 测试异常情况处理

### 性能测试
- 测试并发连接数
- 测试消息吞吐量
- 测试内存使用情况

## 部署和维护

### 部署步骤
1. 准备服务器环境
2. 配置数据库
3. 编译项目
4. 配置参数
5. 启动服务

### 监控指标
- 在线用户数
- 消息发送量
- 系统资源使用
- 错误日志

### 维护任务
- 定期备份数据
- 清理过期日志
- 更新安全补丁
- 性能优化