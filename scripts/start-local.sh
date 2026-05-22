#!/bin/bash
# 本地启动（需 MySQL 已运行并执行 sql/init.sql）
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 21 2>/dev/null || echo "")}"
export DB_HOST="${DB_HOST:-localhost}"
export DB_PASSWORD="${DB_PASSWORD:-zjj123456}"

cd "$ROOT/backend"
java -jar target/transfer-backend-1.0.0.jar &
BACKEND_PID=$!
echo "Backend PID: $BACKEND_PID"

cd "$ROOT/frontend"
npm run dev &
FRONTEND_PID=$!
echo "Frontend PID: $FRONTEND_PID"

cd "$ROOT/sim-vehicle"
python3 simulator.py &
SIM_PID=$!
echo "Sim-vehicle PID: $SIM_PID"

echo "访问 http://localhost:5173"
wait
