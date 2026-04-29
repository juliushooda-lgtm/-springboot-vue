@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

REM ################################################################################
REM 二手市场一键启动脚本 (Windows版本)
REM 
REM 使用方法:
REM   1. 确保已安装 Node.js、npm 和 Maven
REM   2. 确保 MySQL 和 Redis 服务已启动
REM   3. 双击运行此脚本或在命令行执行: start-market.bat
REM   4. 等待服务启动完成，浏览器会自动打开
REM   5. 按 Ctrl+C 可同时停止所有服务
REM
REM 功能:
REM   - 自动检测端口占用并处理冲突
REM   - 同时启动前后端服务
REM   - 服务就绪后自动打开浏览器
REM   - 统一管理所有进程
REM ################################################################################

REM 配置
set FRONTEND_PORT=3000
set BACKEND_PORT=8080
set FRONTEND_DIR=second-hand-market-frontend
set BACKEND_DIR=second-hand-market-backend
set FRONTEND_URL=http://localhost:%FRONTEND_PORT%

REM 获取脚本所在目录
set SCRIPT_DIR=%~dp0
cd /d "%SCRIPT_DIR%"

echo.
echo ==================================
echo    二手市场一键启动脚本
echo ==================================
echo.

REM 检查环境依赖
echo [1/6] 检查环境依赖...
where node >nul 2>&1
if errorlevel 1 (
    echo [错误] 未找到 Node.js，请先安装
    pause
    exit /b 1
)

where npm >nul 2>&1
if errorlevel 1 (
    echo [错误] 未找到 npm，请先安装
    pause
    exit /b 1
)

where mvn >nul 2>&1
if errorlevel 1 (
    echo [错误] 未找到 Maven，请先安装
    pause
    exit /b 1
)
echo [成功] 环境检查通过
echo.

REM 检查并释放端口
echo [2/6] 检查端口占用...

REM 检查前端端口
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%FRONTEND_PORT%" ^| findstr "LISTENING"') do (
    echo [警告] 端口 %FRONTEND_PORT% 被占用，正在释放...
    taskkill /PID %%a /F >nul 2>&1
    timeout /t 2 /nobreak >nul
)

REM 检查后端端口
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%BACKEND_PORT%" ^| findstr "LISTENING"') do (
    echo [警告] 端口 %BACKEND_PORT% 被占用，正在释放...
    taskkill /PID %%a /F >nul 2>&1
    timeout /t 2 /nobreak >nul
)
echo [成功] 端口检查完成
echo.

REM 启动后端服务
echo [3/6] 启动后端服务...
cd /d "%SCRIPT_DIR%\%BACKEND_DIR%"

if not exist "pom.xml" (
    echo [错误] 未找到后端项目 pom.xml
    pause
    exit /b 1
)

echo [提示] 正在编译并启动 Spring Boot 应用...
start "二手市场-后端服务" /MIN cmd /c "mvn spring-boot:run > ..\backend.log 2>&1"
echo [成功] 后端服务已启动
echo.

REM 启动前端服务
echo [4/6] 启动前端服务...
cd /d "%SCRIPT_DIR%\%FRONTEND_DIR%"

if not exist "package.json" (
    echo [错误] 未找到前端项目 package.json
    pause
    exit /b 1
)

REM 检查是否需要安装依赖
if not exist "node_modules" (
    echo [提示] 首次运行，正在安装前端依赖...
    call npm install
)

echo [提示] 正在启动 Vite 开发服务器...
start "二手市场-前端服务" /MIN cmd /c "npm run dev > ..\frontend.log 2>&1"
echo [成功] 前端服务已启动
echo.

REM 等待服务就绪
echo [5/6] 等待服务就绪...
cd /d "%SCRIPT_DIR%"

echo [提示] 等待后端服务启动 (最多等待120秒)...
set /a count=0
:wait_backend
set /a count+=1
if %count% gtr 60 goto backend_timeout
timeout /t 2 /nobreak >nul
curl -s http://localhost:%BACKEND_PORT%/api/v1/categories >nul 2>&1
if errorlevel 1 (
    <nul set /p=.
    goto wait_backend
)
echo.
echo [成功] 后端服务已就绪
goto backend_ready

:backend_timeout
echo.
echo [警告] 后端服务启动超时，请查看 backend.log

:backend_ready
echo.

echo [提示] 等待前端服务启动 (最多等待60秒)...
set /a count=0
:wait_frontend
set /a count+=1
if %count% gtr 30 goto frontend_timeout
timeout /t 2 /nobreak >nul
curl -s %FRONTEND_URL% >nul 2>&1
if errorlevel 1 (
    <nul set /p=.
    goto wait_frontend
)
echo.
echo [成功] 前端服务已就绪
goto frontend_ready

:frontend_timeout
echo.
echo [警告] 前端服务启动超时，请查看 frontend.log

:frontend_ready
echo.

REM 打开浏览器
echo [6/6] 打开浏览器...
timeout /t 3 /nobreak >nul
start "" "%FRONTEND_URL%"
echo [成功] 浏览器已打开
echo.

REM 显示服务信息
echo ==================================
echo    所有服务启动成功！
echo ==================================
echo.
echo 前端地址: %FRONTEND_URL%
echo 后端地址: http://localhost:%BACKEND_PORT%/api/v1
echo 前端日志: frontend.log
echo 后端日志: backend.log
echo.
echo [提示] 关闭此窗口将停止所有服务
echo [提示] 按任意键退出...
echo.

pause >nul

REM 清理进程
echo.
echo [提示] 正在停止所有服务...
taskkill /FI "WINDOWTITLE eq 二手市场-前端服务*" /F >nul 2>&1
taskkill /FI "WINDOWTITLE eq 二手市场-后端服务*" /F >nul 2>&1

REM 强制清理端口
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%FRONTEND_PORT%" ^| findstr "LISTENING"') do (
    taskkill /PID %%a /F >nul 2>&1
)
for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":%BACKEND_PORT%" ^| findstr "LISTENING"') do (
    taskkill /PID %%a /F >nul 2>&1
)

echo [成功] 所有服务已停止
timeout /t 2 /nobreak >nul
