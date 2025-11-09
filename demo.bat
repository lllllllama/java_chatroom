@echo off
title Java多线程网络聊天室演示
echo.
echo ========================================
echo   Java多线程网络聊天室演示程序
echo ========================================
echo.
echo 请选择要运行的程序:
echo.
echo 1. 启动服务器端
echo 2. 启动命令行客户端
echo 3. 启动GUI图形界面客户端
echo 4. 运行系统测试
echo 5. 退出
echo.
set /p choice="请输入选项 (1-5): "

if "%choice%"=="1" goto server
if "%choice%"=="2" goto console_client
if "%choice%"=="3" goto gui_client
if "%choice%"=="4" goto test
if "%choice%"=="5" goto end
goto invalid

:server
echo.
echo 🚀 启动聊天服务器...
java SimpleChatServer
pause
goto end

:console_client
echo.
echo 💻 启动命令行客户端...
java SimpleChatClient
pause
goto end

:gui_client
echo.
echo 🎨 启动GUI图形界面客户端...
java SimpleChatGUI
goto end

:test
echo.
echo 🧪 运行系统测试...
java TestSystem
pause
goto end

:invalid
echo.
echo ❌ 无效的选项，请重新运行！
pause
goto end

:end
echo.
echo 👋 程序结束！
pause