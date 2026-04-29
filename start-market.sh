#!/bin/bash

################################################################################
# 二手市场一键启动脚本
# 
# 使用方法:
#   1. 确保已安装 Node.js、npm 和 Maven
#   2. 确保 MySQL 和 Redis 服务已启动
#   3. 在项目根目录执行: bash start-market.sh 或 ./start-market.sh
#   4. 等待服务启动完成，浏览器会自动打开
#   5. 按 Ctrl+C 可同时停止所有服务
#
# 功能:
#   - 自动检测端口占用并处理冲突
#   - 同时启动前后端服务
#   - 服务就绪后自动打开浏览器
#   - 统一管理所有进程
################################################################################

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 配置
FRONTEND_PORT=3000
BACKEND_PORT=8080
FRONTEND_DIR="second-hand-market-frontend"
BACKEND_DIR="second-hand-market-backend"
FRONTEND_URL="http://localhost:${FRONTEND_PORT}"

# 进程ID存储
FRONTEND_PID=""
BACKEND_PID=""

# 获取脚本所在目录
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# 清理函数
cleanup() {
    echo -e "\n${YELLOW}正在停止所有服务...${NC}"
    
    if [ ! -z "$FRONTEND_PID" ]; then
        echo -e "${BLUE}停止前端服务 (PID: $FRONTEND_PID)${NC}"
        kill -9 $FRONTEND_PID 2>/dev/null
    fi
    
    if [ ! -z "$BACKEND_PID" ]; then
        echo -e "${BLUE}停止后端服务 (PID: $BACKEND_PID)${NC}"
        kill -9 $BACKEND_PID 2>/dev/null
    fi
    
    echo -e "${GREEN}所有服务已停止${NC}"
    exit 0
}

# 注册清理函数
trap cleanup SIGINT SIGTERM

# 检查端口是否被占用
check_port() {
    local port=$1
    if command -v lsof &> /dev/null; then
        lsof -i:$port -t >/dev/null 2>&1
    elif command -v netstat &> /dev/null; then
        netstat -ano | grep ":$port " | grep "LISTENING" >/dev/null 2>&1
    else
        # Windows Git Bash 环境
        netstat -ano | grep ":$port " | grep "LISTENING" >/dev/null 2>&1
    fi
    return $?
}

# 杀死占用端口的进程
kill_port() {
    local port=$1
    echo -e "${YELLOW}端口 $port 被占用，正在释放...${NC}"
    
    if command -v lsof &> /dev/null; then
        local pid=$(lsof -i:$port -t)
        if [ ! -z "$pid" ]; then
            kill -9 $pid 2>/dev/null
            echo -e "${GREEN}已释放端口 $port${NC}"
        fi
    else
        # Windows 环境
        local pid=$(netstat -ano | grep ":$port " | grep "LISTENING" | awk '{print $5}' | head -1)
        if [ ! -z "$pid" ]; then
            taskkill //PID $pid //F >/dev/null 2>&1
            echo -e "${GREEN}已释放端口 $port${NC}"
        fi
    fi
    
    sleep 2
}

# 检查命令是否存在
check_command() {
    if ! command -v $1 &> /dev/null; then
        echo -e "${RED}错误: 未找到 $1 命令，请先安装 $2${NC}"
        exit 1
    fi
}

# 等待服务启动
wait_for_service() {
    local url=$1
    local name=$2
    local max_attempts=60
    local attempt=0
    
    echo -e "${BLUE}等待 $name 启动...${NC}"
    
    while [ $attempt -lt $max_attempts ]; do
        if curl -s "$url" >/dev/null 2>&1; then
            echo -e "${GREEN}$name 已启动！${NC}"
            return 0
        fi
        attempt=$((attempt + 1))
        sleep 2
        echo -n "."
    done
    
    echo -e "\n${RED}$name 启动超时${NC}"
    return 1
}

# 打印标题
echo -e "${BLUE}"
echo "=================================="
echo "   二手市场一键启动脚本"
echo "=================================="
echo -e "${NC}"

# 检查必要的命令
echo -e "${BLUE}[1/6] 检查环境依赖...${NC}"
check_command "node" "Node.js"
check_command "npm" "Node.js"
check_command "mvn" "Maven"
check_command "curl" "curl"
echo -e "${GREEN}✓ 环境检查通过${NC}\n"

# 检查并处理端口占用
echo -e "${BLUE}[2/6] 检查端口占用...${NC}"
if check_port $FRONTEND_PORT; then
    kill_port $FRONTEND_PORT
fi

if check_port $BACKEND_PORT; then
    kill_port $BACKEND_PORT
fi
echo -e "${GREEN}✓ 端口检查完成${NC}\n"

# 切换到后端目录并启动
echo -e "${BLUE}[3/6] 启动后端服务...${NC}"
cd "$SCRIPT_DIR/$BACKEND_DIR"

if [ ! -f "pom.xml" ]; then
    echo -e "${RED}错误: 未找到后端项目 pom.xml${NC}"
    exit 1
fi

echo -e "${YELLOW}正在编译并启动 Spring Boot 应用...${NC}"
mvn spring-boot:run > ../backend.log 2>&1 &
BACKEND_PID=$!
echo -e "${GREEN}✓ 后端服务已启动 (PID: $BACKEND_PID)${NC}\n"

# 切换到前端目录并启动
echo -e "${BLUE}[4/6] 启动前端服务...${NC}"
cd "$SCRIPT_DIR/$FRONTEND_DIR"

if [ ! -f "package.json" ]; then
    echo -e "${RED}错误: 未找到前端项目 package.json${NC}"
    cleanup
    exit 1
fi

# 检查是否需要安装依赖
if [ ! -d "node_modules" ]; then
    echo -e "${YELLOW}首次运行，正在安装前端依赖...${NC}"
    npm install
fi

echo -e "${YELLOW}正在启动 Vite 开发服务器...${NC}"
npm run dev > ../frontend.log 2>&1 &
FRONTEND_PID=$!
echo -e "${GREEN}✓ 前端服务已启动 (PID: $FRONTEND_PID)${NC}\n"

# 等待服务就绪
echo -e "${BLUE}[5/6] 等待服务就绪...${NC}"
cd "$SCRIPT_DIR"

# 等待后端服务
if ! wait_for_service "http://localhost:$BACKEND_PORT/api/v1/categories" "后端服务"; then
    echo -e "${YELLOW}提示: 后端服务可能需要更长时间启动，请查看 backend.log${NC}"
fi

# 等待前端服务
if ! wait_for_service "$FRONTEND_URL" "前端服务"; then
    echo -e "${YELLOW}提示: 前端服务可能需要更长时间启动，请查看 frontend.log${NC}"
fi

echo ""

# 打开浏览器
echo -e "${BLUE}[6/6] 打开浏览器...${NC}"
sleep 2

if command -v xdg-open &> /dev/null; then
    xdg-open "$FRONTEND_URL" 2>/dev/null
elif command -v open &> /dev/null; then
    open "$FRONTEND_URL" 2>/dev/null
elif command -v start &> /dev/null; then
    start "$FRONTEND_URL" 2>/dev/null
else
    echo -e "${YELLOW}无法自动打开浏览器，请手动访问: $FRONTEND_URL${NC}"
fi

echo -e "${GREEN}✓ 浏览器已打开${NC}\n"

# 显示服务信息
echo -e "${GREEN}"
echo "=================================="
echo "   所有服务启动成功！"
echo "=================================="
echo -e "${NC}"
echo -e "${BLUE}前端地址:${NC} $FRONTEND_URL"
echo -e "${BLUE}后端地址:${NC} http://localhost:$BACKEND_PORT/api/v1"
echo -e "${BLUE}前端日志:${NC} frontend.log"
echo -e "${BLUE}后端日志:${NC} backend.log"
echo ""
echo -e "${YELLOW}按 Ctrl+C 停止所有服务${NC}"
echo ""

# 保持脚本运行
wait
