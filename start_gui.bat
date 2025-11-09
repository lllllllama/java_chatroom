@echo off
echo ========================================
echo    Java多线程网络聊天室 (GUI版)
echo ========================================
echo.

echo 正在启动GUI版客户端...

REM 检查Java环境
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Java运行环境，请先安装Java 8或更高版本
    pause
    exit /b 1
)

echo Java环境检查通过
echo.

REM 设置类路径
set CLASSPATH=.;src;lib\mysql-connector-java.jar

REM 创建日志目录
if not exist logs mkdir logs

echo 启动GUI版客户端...
echo.

REM 启动GUI客户端
java -cp %CLASSPATH% ui.ChatApplication

echo.
echo 客户端已关闭
pause