# Java多线程网络聊天室系统

🚀 **一个功能完整的多线程网络聊天室系统，基于Java Socket通信和MySQL数据库存储，提供图形化用户界面**

![Java](https://img.shields.io/badge/Java-8+-orange)
![MySQL](https://img.shields.io/badge/MySQL-5.7+-blue)
![Swing](https://img.shields.io/badge/Swing-GUI-green)
![License](https://img.shields.io/badge/License-Educational-yellow)

## 📋 项目概述

这是一个基于Java多线程技术开发的完整网络聊天室系统，展示了企业级Java应用开发的核心技术。系统采用C/S架构，支持多用户并发聊天，具备完整的用户管理、消息传递和聊天室功能。

### 🎯 项目特色

- **✨ 完整的架构设计** - 采用MVC设计模式，代码结构清晰
- **🔧 多线程并发处理** - 支持多用户同时在线聊天
- **🎨 美观的Swing界面** - 现代化的图形用户界面设计
- **🗄️ MySQL数据持久化** - 完整的数据库设计和操作
- **🛡️ 异常处理机制** - 完善的错误处理和用户友好的提示
- **📦 零配置启动** - 提供完整的启动脚本和配置文件

## 🏗️ 项目结构

```
java_chatroom/
├── 📁 src/                        # 源代码目录
│   ├── 📁 server/                 # 服务器端代码
│   │   ├── 📄 ChatServer.java     # 主服务器类 - 线程池管理
│   │   ├── 📄 ClientHandler.java  # 客户端处理线程 - 消息处理
│   │   ├── 📄 DatabaseManager.java # 数据库管理 - CRUD操作
│   │   ├── 📄 MessageRouter.java  # 消息路由器 - 消息转发
│   │   └── 📄 ServerMain.java     # 服务器启动入口
│   │
│   ├── 📁 client/                 # 客户端代码
│   │   ├── 📄 ChatClient.java     # 主客户端类 - 连接管理
│   │   ├── 📄 MessageReceiver.java # 消息接收线程
│   │   ├── 📄 MessageSender.java  # 消息发送类
│   │   └── 📄 ClientMain.java     # 客户端启动入口
│   │
│   ├── 📁 ui/                     # 用户界面
│   │   ├── 📄 LoginFrame.java     # 登录界面 - 用户认证
│   │   ├── 📄 RegisterFrame.java  # 注册界面 - 新用户注册
│   │   ├── 📄 MainChatFrame.java  # 主聊天界面 - 核心UI
│   │   ├── 📄 ChatRoomDialog.java # 聊天室管理对话框
│   │   └── 📁 components/         # 自定义Swing组件
│   │       ├── 📄 MessagePanel.java  # 消息显示面板
│   │       ├── 📄 UserListPanel.java # 在线用户列表
│   │       └── 📄 ChatRoomPanel.java # 聊天室面板
│   │
│   ├── 📁 model/                  # 数据模型
│   │   ├── 📄 User.java           # 用户实体 - 用户信息管理
│   │   ├── 📄 ChatMessage.java    # 消息实体 - 消息数据结构
│   │   ├── 📄 ChatRoom.java       # 聊天室实体 - 聊天室管理
│   │   └── 📄 MessageType.java    # 消息类型枚举 - 30+消息类型
│   │
│   ├── 📁 util/                   # 工具类
│   │   ├── 📄 DatabaseUtil.java   # 数据库工具 - 连接池管理
│   │   ├── 📄 MessageUtil.java    # 消息工具 - 消息处理
│   │   ├── 📄 DateUtil.java       # 日期工具 - 时间格式化
│   │   └── 📄 ConfigUtil.java     # 配置工具 - 配置文件管理
│   │
│   └── 📁 exception/              # 异常处理
│       ├── 📄 ChatException.java      # 聊天异常基类
│       ├── 📄 NetworkException.java   # 网络异常 - 连接错误
│       ├── 📄 DatabaseException.java  # 数据库异常 - SQL错误
│       └── 📄 AuthenticationException.java # 认证异常
│
├── 📁 database/                   # 数据库相关
│   ├── 📄 create_tables.sql       # 数据库建表脚本
│   ├── 📄 init_data.sql          # 初始化测试数据
│   └── 📄 db_config.properties   # 数据库连接配置
│
├── 📁 config/                     # 配置文件
│   ├── 📄 server.properties      # 服务器配置文件
│   └── 📄 client.properties      # 客户端配置文件
│
├── 📁 lib/                        # 外部依赖
│   └── 📄 mysql-connector-java.jar # MySQL JDBC驱动
│
├── 📁 docs/                       # 项目文档
│   ├── 📄 USAGE.md               # 详细使用指南
│   └── 📄 GUI_GUIDE.md           # GUI界面说明
│
├── 📁 scripts/                    # 启动脚本
│   ├── 📄 compile.bat/.sh        # 编译脚本 (Windows/Linux)
│   ├── 📄 start_server.bat/.sh   # 启动服务器脚本
│   ├── 📄 start_client.bat/.sh   # 启动客户端脚本
│   └── 📄 start_gui.bat/.sh      # 启动GUI客户端脚本
│
├── 📄 TestSystem.java            # 系统测试程序
├── 📄 test_system.sh/.bat        # 测试脚本
└── 📄 README.md                  # 项目说明文档
```

## 🛠️ 技术栈

| 技术类别 | 技术选型 | 版本要求 | 说明 |
|---------|---------|---------|------|
| **核心语言** | Java SE | JDK 8+ | 项目开发语言 |
| **GUI框架** | Java Swing | JDK内置 | 图形用户界面 |
| **网络通信** | Java Socket | JDK内置 | TCP/IP网络编程 |
| **数据库** | MySQL | 5.7+ | 数据存储 |
| **数据库驱动** | JDBC | 8.0+ | MySQL连接器 |
| **并发处理** | Java Thread Pool | JDK内置 | 多线程处理 |
| **数据序列化** | Java Serialization | JDK内置 | 对象传输 |

## ⚡ 核心功能特性

### 👤 用户管理系统
- **🔐 用户认证** - 安全的用户注册和登录机制
- **👥 在线状态** - 实时显示用户在线/离线状态
- **🔍 用户搜索** - 快速查找和添加好友
- **⚙️ 个人资料** - 用户信息维护和更新

### 💬 即时消息系统
- **🎯 私聊功能** - 一对一私人聊天
- **👨‍👩‍👧‍👦 群聊功能** - 多人群组聊天
- **📜 消息历史** - 完整的聊天记录保存和查看
- **📎 消息类型** - 支持文本、表情、系统消息等30+类型
- **⏰ 时间戳** - 精确的消息时间记录

### 🏠 聊天室管理
- **➕ 创建聊天室** - 自定义聊天室名称和描述
- **🚪 加入/离开** - 灵活的聊天室成员管理
- **👑 权限管理** - 聊天室创建者和管理员权限
- **🔇 免打扰** - 聊天室消息通知设置

### 🎨 图形界面特性
- **📱 响应式设计** - 适配不同屏幕尺寸
- **🎨 现代UI** - 美观的界面设计和配色方案
- **⚡ 实时更新** - 消息和用户状态实时显示
- **🖱️ 易于操作** - 直观的用户交互设计
- **🎯 标签页管理** - 多聊天窗口标签页管理

## 🏛️ 系统架构设计

### 🖥️ 服务器端架构
```
┌─────────────────────────────────────────────────────────────┐
│                    ChatServer                              │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────┐ │
│  │  线程池管理      │  │  消息路由器      │  │ 心跳检测器   │ │
│  │ ExecutorService │  │ MessageRouter   │  │ Heartbeat   │ │
│  └─────────────────┘  └─────────────────┘  └─────────────┘ │
├─────────────────────────────────────────────────────────────┤
│                   ClientHandler Pool                       │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │ClientHandler│  │ClientHandler│  │    ClientHandler    │  │
│  │   Thread 1  │  │   Thread 2  │  │      Thread N       │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
├─────────────────────────────────────────────────────────────┤
│                 DatabaseManager                            │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────┐ │
│  │  连接池管理      │  │  CRUD操作       │  │ 事务管理     │ │
│  │ ConnectionPool  │  │ DatabaseOps     │  │ Transaction │ │
│  └─────────────────┘  └─────────────────┘  └─────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

### 💻 客户端架构
```
┌─────────────────────────────────────────────────────────────┐
│                     ChatClient                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────┐ │
│  │  消息发送器      │  │  消息接收器      │  │  连接管理器   │ │
│  │ MessageSender   │  │MessageReceiver  │  │ConnectionMgr│ │
│  └─────────────────┘  └─────────────────┘  └─────────────┘ │
├─────────────────────────────────────────────────────────────┤
│                    Swing GUI Layer                         │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │ LoginFrame  │  │ MainChatFrm │  │   Custom Components │  │
│  │  登录界面    │  │  主聊天界面  │  │    自定义组件        │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
├─────────────────────────────────────────────────────────────┤
│                   Local Cache                             │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────┐ │
│  │  消息缓存       │  │  用户缓存       │  │ 配置缓存     │ │
│  │ MessageCache    │  │  UserCache      │  │ ConfigCache │ │
│  └─────────────────┘  └─────────────────┘  └─────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

## 🚀 快速开始指南

### 📋 环境要求

**必备软件：**
- **Java Development Kit (JDK)** - 版本 8 或更高
- **MySQL Server** - 版本 5.7 或更高
- **IDE (可选)** - IntelliJ IDEA 或 Eclipse

**系统要求：**
- 操作系统：Windows 7+, macOS 10.12+, 或 Linux
- 内存：最少 512MB，推荐 1GB+
- 磁盘空间：最少 100MB

### 🗄️ 数据库配置

1. **安装并启动MySQL服务**
   ```bash
   # Windows
   net start mysql

   # macOS (使用Homebrew)
   brew services start mysql

   # Linux (Ubuntu)
   sudo systemctl start mysql
   ```

2. **创建数据库和用户**
   ```sql
   -- 登录MySQL (root用户)
   mysql -u root -p

   -- 创建聊天室数据库
   CREATE DATABASE java_chatroom CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

   -- 创建专用用户 (可选，推荐)
   CREATE USER 'chatuser'@'localhost' IDENTIFIED BY 'chatpass123';
   GRANT ALL PRIVILEGES ON java_chatroom.* TO 'chatuser'@'localhost';
   FLUSH PRIVILEGES;
   ```

3. **配置数据库连接**

   编辑 `database/db_config.properties` 文件：
   ```properties
   # MySQL数据库配置
   db.driver=com.mysql.cj.jdbc.Driver
   db.url=jdbc:mysql://localhost:3306/java_chatroom?useSSL=false&serverTimezone=UTC&characterEncoding=utf8
   db.username=chatuser
   db.password=chatpass123
   db.maxConnections=20
   db.connectionTimeout=30000
   ```

4. **导入数据库结构**
   ```bash
   # 方式1：使用MySQL命令行
   mysql -u chatuser -p java_chatroom < database/create_tables.sql
   mysql -u chatuser -p java_chatroom < database/init_data.sql

   # 方式2：使用MySQL Workbench或其他GUI工具导入SQL文件
   ```

### 🎯 启动系统

#### Windows用户：
```batch
# 1. 编译项目
compile.bat

# 2. 启动服务器
start_server.bat

# 3. 启动GUI客户端 (新开命令行窗口)
start_gui.bat
```

#### Linux/macOS用户：
```bash
# 1. 给脚本执行权限
chmod +x compile.sh start_server.sh start_gui.sh

# 2. 编译项目
./compile.sh

# 3. 启动服务器
./start_server.sh

# 4. 启动GUI客户端 (新开终端窗口)
./start_gui.sh
```

#### 手动启动 (适用于所有平台)：
```bash
# 1. 编译项目
javac -cp ".:src:lib/mysql-connector-java.jar" src/**/*.java

# 2. 启动服务器
java -cp ".:src:lib/mysql-connector-java.jar" server.ServerMain

# 3. 启动客户端 (新开终端)
java -cp ".:src:lib/mysql-connector-java.jar" client.ClientMain
```

### 🎮 使用说明

1. **首次使用 - 注册账户**
   - 在登录界面点击"注册"按钮
   - 输入用户名、密码和确认密码
   - 注册成功后返回登录界面

2. **登录系统**
   - 输入用户名和密码
   - 默认服务器地址：localhost:8888
   - 点击"登录"按钮

3. **开始聊天**
   - 左侧显示在线用户列表
   - 双击用户名开始私聊
   - 主界面显示群聊消息
   - 支持表情和特殊字符

4. **管理聊天室**
   - 通过菜单创建新聊天室
   - 邀请其他用户加入
   - 管理聊天室成员

## 🔧 高级配置

### 服务器配置 (`config/server.properties`)
```properties
# 服务器端口
server.port=8888

# 线程池配置
thread.pool.size=10
thread.pool.max.size=50

# 心跳检测间隔 (秒)
heartbeat.interval=30

# 消息历史缓存大小
message.history.size=100
```

### 客户端配置 (`config/client.properties`)
```properties
# 默认服务器地址
server.host=localhost
server.port=8888

# 自动重连配置
auto.reconnect=true
reconnect.interval=5000

# 消息显示配置
message.timestamp=true
user.status.update=true
```

## 🧪 系统测试

项目包含完整的测试系统：

```bash
# 运行完整系统测试
java -cp ".;src;lib/mysql-connector-java.jar" TestSystem

# 运行测试脚本
./test_system.sh    # Linux/macOS
test_system.bat     # Windows
```

**测试覆盖范围：**
- ✅ 配置文件完整性检查
- ✅ 数据库连接测试
- ✅ 网络通信测试
- ✅ 多线程并发测试
- ✅ GUI界面功能测试
- ✅ 异常处理机制测试

## 🐛 故障排除

### 常见问题及解决方案

**问题1：数据库连接失败**
```
错误: Communications link failure
解决:
1. 检查MySQL服务是否启动
2. 验证数据库连接配置
3. 确认防火墙设置
```

**问题2：端口被占用**
```
错误: java.net.BindException: Address already in use
解决:
1. 更改服务器端口号 (config/server.properties)
2. 或关闭占用端口的程序
   Windows: netstat -ano | findstr :8888
   Linux: lsof -i :8888
```

**问题3：编译失败**
```
错误: package does not exist
解决:
1. 检查JDK版本 (需要JDK 8+)
2. 确认MySQL驱动包路径正确
3. 检查文件编码 (建议UTF-8)
```

**问题4：GUI界面显示异常**
```
解决:
1. 检查系统DPI设置
2. 更新显卡驱动程序
3. 确认Java Swing支持
```

## 📚 开发文档

详细文档请参考：
- **[使用指南](docs/USAGE.md)** - 详细的功能使用说明
- **[GUI界面说明](docs/GUI_GUIDE.md)** - 图形界面操作指南
- **[API文档](docs/API.md)** - 接口和类说明
- **[开发指南](docs/DEVELOPMENT.md)** - 二次开发指导

## 🤝 贡献指南

欢迎提交Issue和Pull Request来改进项目：

1. **Fork** 本仓库
2. **创建** 功能分支 (`git checkout -b feature/AmazingFeature`)
3. **提交** 更改 (`git commit -m 'Add some AmazingFeature'`)
4. **推送** 到分支 (`git push origin feature/AmazingFeature`)
5. **创建** Pull Request

## 📄 许可证

本项目仅供教育学习使用，请勿用于商业用途。

## 🙏 致谢

感谢以下技术和资源：
- Java官方文档和API
- MySQL数据库技术
- Swing GUI框架
- 开源社区的支持

---

**📞 联系方式**
如有问题或建议，请通过以下方式联系：
- 项目Issues：提交GitHub Issue
- 邮箱：[项目维护者邮箱]

**⭐ 如果这个项目对你有帮助，请给个Star支持一下！**#   j a v a _ c h a t r o o m  
 