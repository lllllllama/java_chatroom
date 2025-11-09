# Java多线程网络聊天室部署指南

## 系统要求

### 服务器环境
- **操作系统**: Windows 10+, Linux, macOS
- **Java版本**: JDK 8 或更高版本
- **内存**: 最少 512MB，推荐 1GB
- **磁盘空间**: 最少 100MB

### 数据库环境
- **数据库**: MySQL 5.7+ 或 MySQL 8.0+
- **内存**: 最少 256MB
- **磁盘空间**: 最少 50MB

## 部署步骤

### 1. 环境准备

#### 安装Java环境
```bash
# 检查Java版本
java -version

# 如果未安装，请安装JDK 8或更高版本
```

#### 安装MySQL数据库
```bash
# Windows: 下载MySQL安装包并安装
# Linux: sudo apt-get install mysql-server
# macOS: brew install mysql

# 启动MySQL服务
# Windows: 在服务管理器中启动MySQL
# Linux: sudo systemctl start mysql
# macOS: brew services start mysql
```

### 2. 数据库配置

#### 创建数据库和用户
```sql
-- 登录MySQL
mysql -u root -p

-- 创建数据库
CREATE DATABASE java_chatroom DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 创建专用用户（可选）
CREATE USER 'chatuser'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON java_chatroom.* TO 'chatuser'@'localhost';
FLUSH PRIVILEGES;
```

#### 执行建表脚本
```bash
# 在MySQL命令行中执行
mysql -u root -p java_chatroom < database/create_tables.sql

# 执行初始化数据
mysql -u root -p java_chatroom < database/init_data.sql
```

### 3. 项目部署

#### 下载项目
```bash
# 解压项目到目标目录
# 或者从Git仓库克隆
```

#### 配置数据库连接
编辑 `database/db_config.properties` 文件：
```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/java_chatroom?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
db.username=root
db.password=your_mysql_password
```

#### 配置服务器参数
编辑 `config/server.properties` 文件：
```properties
# 服务器端口
server.port=8888

# 最大连接数
server.max_connections=100

# 根据需要调整其他参数
```

#### 配置客户端参数
编辑 `config/client.properties` 文件：
```properties
# 服务器地址
client.server_host=localhost
client.server_port=8888

# 根据需要调整其他参数
```

### 4. 编译项目

#### Windows环境
```batch
# 运行编译脚本
compile.bat
```

#### Linux/macOS环境
```bash
# 给脚本执行权限
chmod +x compile.sh

# 运行编译脚本
./compile.sh
```

#### 手动编译
```bash
# 设置类路径
export CLASSPATH=".:src:lib/mysql-connector-java.jar"

# 创建输出目录
mkdir -p build

# 编译
find src -name "*.java" > sources.txt
javac -cp $CLASSPATH -d build @sources.txt
rm sources.txt
```

### 5. 启动服务

#### 启动服务器
```bash
# Windows
start_server.bat

# Linux/macOS
./start_server.sh
```

#### 启动客户端
```bash
# Windows
start_client.bat

# Linux/macOS
./start_client.sh
```

### 6. 验证部署

#### 检查服务器状态
- 服务器启动后应该显示监听端口信息
- 数据库连接状态应该显示为正常
- 线程池应该正常初始化

#### 测试客户端连接
- 启动客户端程序
- 输入服务器地址和端口
- 使用默认账户登录（admin/123456）
- 测试发送消息功能

## 常见问题

### 1. 端口被占用
```bash
# 检查端口占用情况
netstat -an | grep 8888

# 修改配置文件中的端口号
server.port=8889
```

### 2. 数据库连接失败
- 检查MySQL服务是否启动
- 验证数据库用户名和密码
- 确认数据库名称正确
- 检查防火墙设置

### 3. 编译错误
- 确认JDK版本正确
- 检查MySQL驱动是否在lib目录
- 验证源文件路径正确

### 4. 客户端无法连接服务器
- 检查服务器是否启动
- 验证服务器地址和端口
- 检查网络连接和防火墙

## 性能优化

### 服务器优化
```properties
# 调整线程池大小
server.thread_pool.core_size=20
server.thread_pool.max_size=100

# 调整数据库连接池
db.pool.max_active=50
db.pool.max_idle=20
```

### 数据库优化
```sql
-- 添加索引优化查询性能
CREATE INDEX idx_messages_sender_time ON chat_messages(sender_id, send_time);
CREATE INDEX idx_messages_room_time ON chat_messages(room_id, send_time);
```

## 安全建议

### 1. 数据库安全
- 使用专用数据库用户，避免使用root
- 定期备份数据库
- 限制数据库访问权限

### 2. 网络安全
- 在生产环境中启用SSL
- 配置防火墙规则
- 定期更新系统和依赖库

### 3. 应用安全
- 定期更换默认密码
- 监控异常访问
- 记录重要操作日志

## 监控和维护

### 日志管理
- 配置日志轮转
- 定期清理旧日志
- 监控错误日志

### 性能监控
- 监控内存使用情况
- 跟踪连接数变化
- 观察响应时间

### 备份策略
- 定期备份数据库
- 备份配置文件
- 制定灾难恢复计划