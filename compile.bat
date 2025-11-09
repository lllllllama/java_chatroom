@echo off
echo ========================================
echo       编译Java聊天室项目
echo ========================================
echo.

echo 正在编译项目...

REM 检查Java环境
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Java编译环境，请先安装JDK 8或更高版本
    pause
    exit /b 1
)

echo Java环境检查通过
echo.

REM 创建lib目录（如果不存在）
if not exist lib mkdir lib

REM 检查MySQL驱动
if not exist lib\mysql-connector-java.jar (
    echo 警告: 未找到MySQL驱动文件 lib\mysql-connector-java.jar
    echo 请从 https://dev.mysql.com/downloads/connector/j/ 下载并放置到lib目录
    echo.
)

REM 设置类路径
set CLASSPATH=.;src;lib\mysql-connector-java.jar

REM 创建输出目录
if not exist build mkdir build

echo 编译Java源文件...
echo.

REM 编译所有Java文件
dir /s /b src\*.java > sources.txt
javac -cp %CLASSPATH% -d build @sources.txt
del sources.txt

if %errorlevel% equ 0 (
    echo.
    echo ========================================
    echo          编译成功完成！
    echo ========================================
    echo.
    echo 编译后的class文件位于 build 目录中
    echo.
    echo 现在可以运行以下命令启动服务：
    echo   start_server.bat  - 启动服务器
    echo   start_client.bat  - 启动客户端
    echo.
) else (
    echo.
    echo ========================================
    echo          编译失败！
    echo ========================================
    echo.
    echo 请检查编译错误信息并修复后重新编译
    echo.
)

pause