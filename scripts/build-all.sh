#!/bin/bash
set -e
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 21 2>/dev/null || echo "")}"

echo "==> 构建后端"
cd "$ROOT/backend" && mvn package -DskipTests -q

echo "==> 构建前端"
cd "$ROOT/frontend" && npm install && npm run build

echo "==> 构建完成，可执行 docker compose up -d --build"
