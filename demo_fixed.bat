@echo off
title Java Multi-threaded Chatroom Demo
chcp 65001 >nul
echo.
echo ========================================
echo   Java Multi-threaded Chatroom Demo
echo ========================================
echo.
echo Please select the program to run:
echo.
echo 1. Start Server
echo 2. Start Console Client
echo 3. Start GUI Client
echo 4. Run System Test
echo 5. Exit
echo.
set /p choice="Please enter option (1-5): "

if "%choice%"=="1" goto server
if "%choice%"=="2" goto console_client
if "%choice%"=="3" goto gui_client
if "%choice%"=="4" goto test
if "%choice%"=="5" goto end
goto invalid

:server
echo.
echo Starting chat server...
java SimpleChatServer
pause
goto end

:console_client
echo.
echo Starting console client...
java SimpleChatClient
pause
goto end

:gui_client
echo.
echo Starting GUI client...
java SimpleChatGUI
goto end

:test
echo.
echo Running system test...
java TestSystem
pause
goto end

:invalid
echo.
echo Invalid option, please run again!
pause
goto end

:end
echo.
echo Program ended!
pause