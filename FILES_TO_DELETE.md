# 📋 可以删除的文件列表

## ✅ 必需文件 (demo.ps1 直接依赖)
- `SimpleChatServer.java` - 服务器端程序
- `SimpleChatClient.java` - 命令行客户端
- `SimpleChatGUI.java` - GUI客户端
- `TestSystem.java` - 系统测试程序

## ❌ 可以安全删除的文件

### 1. 完整项目源代码 (简化演示不需要)
- `src/` 整个目录及其子目录
  - `src/server/` - 完整服务器端代码
  - `src/client/` - 完整客户端代码
  - `src/ui/` - 完整GUI代码
  - `src/model/` - 数据模型
  - `src/util/` - 工具类
  - `src/exception/` - 异常类

### 2. 数据库相关文件 (简化版不使用)
- `database/` 整个目录
  - `create_tables.sql`
  - `init_data.sql`
  - `db_config.properties`

### 3. 配置文件 (简化版不使用)
- `config/` 整个目录
  - `server.properties`
  - `client.properties`
- `config.properties`

### 4. 旧的启动脚本 (有更好的替代)
- `demo.bat` (有编码问题)
- `compile.bat`
- `start_server.bat`
- `start_client.bat`
- `start_gui.bat`
- Linux脚本: `*.sh`

### 5. 测试和编译文件 (有更好的替代)
- `TestCompilation.java`
- `test_core_functionality.java`
- `test_system.sh`
- `test_compile.sh`

### 6. 编译后的class文件 (可以重新生成)
- 所有 `.class` 文件

### 7. 其他临时文件
- `sources.txt`

## 📊 精简后保留的文件结构

```
java_chatroom/
├── SimpleChatServer.java      # ✅ 服务器端
├── SimpleChatClient.java      # ✅ 命令行客户端
├── SimpleChatGUI.java         # ✅ GUI客户端
├── TestSystem.java            # ✅ 系统测试
├── demo.ps1                   # ✅ PowerShell启动脚本
├── demo_fixed.bat             # ✅ Windows批处理脚本
├── README.md                  # ✅ 项目说明
├── DEMO.md                    # ✅ 演示指南
├── TROUBLESHOOTING.md         # ✅ 故障排除
└── lib/                       # 可选依赖目录 (可为空)
```

## 💾 空间节省估算

- **删除前**: ~200KB+ (包含完整源代码和配置)
- **删除后**: ~50KB (仅保留演示文件)
- **节省空间**: ~75%

## 🎯 精简的好处

1. **更清晰的项目结构** - 只保留演示必需的文件
2. **更快的编译速度** - 只编译4个核心文件
3. **更容易理解** - 专注于核心功能演示
4. **更小的项目体积** - 便于分享和部署

## ⚠️ 注意事项

- 删除前请确认您不需要完整项目的源代码
- 建议先备份原始项目
- 删除编译后的 `.class` 文件可以重新生成