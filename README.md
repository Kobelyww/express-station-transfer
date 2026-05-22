# 快递站点间无人车包裹分发汇聚管理系统

面向乡镇快递站点的调拨管理平台，覆盖调拨单创建、无人车调度、运输轨迹监控、移动签收与台账统计，形成 **建单 → 派车 → 在途监控 → 到站签收 → 统计分析** 的完整业务闭环。

## 功能概览

| 模块 | 说明 |
|------|------|
| 站点调拨 | 出发站创建调拨单，生成签收码，查看本站相关单据 |
| 任务调度 | 调度员为待分配单据指派空闲无人车 |
| 运输监控 | Leaflet 地图展示实时轨迹，WebSocket 推送坐标与进度 |
| 移动签收 | 到达站通过签收码或单号完成确认（支持异常签收） |
| 统计看板 | KPI 指标与 ECharts 图表，支持台账明细查询 |

**状态机**：`PENDING_ASSIGN` → `ASSIGNED` → `IN_TRANSIT` → `ARRIVED` → `SIGNED`（异常时为 `ERROR`）

## 技术栈

| 层级 | 技术 |
|------|------|
| 前端 | Vue 3、Vite、Element Plus、Leaflet、ECharts |
| 后端 | Spring Boot 2.7、MyBatis Plus、JWT、WebSocket |
| 数据库 | MySQL 8.0 |
| 模拟车 | Python 3（标准库，每 5 秒上报 GPS） |
| 部署 | Docker Compose |
| 测试 | Playwright 端到端自动化 |

## 快速启动（Docker 推荐）

先本地构建产物（避免 Docker 内拉取 Maven/Node 依赖超时）：

```bash
chmod +x scripts/build-all.sh
./scripts/build-all.sh
docker compose up -d --build
```

等待约 1–2 分钟后访问：**http://localhost**

### 演示账号

| 用户名 | 密码 | 角色 |
|--------|------|------|
| `station_a` | `123456` | 中心站操作员（出发站） |
| `station_b` | `123456` | 村级站 B 操作员（签收） |
| `dispatcher` | `123456` | 调度员 |
| `admin` | `123456` | 管理员 |

## 业务流程演示

1. 使用 `station_a` 登录 → **调拨单管理** → 创建调拨单（目的站选村级站 B）
2. 使用 `dispatcher` 登录 → **任务分配** → 选择 `UAV-001` → 分配
3. 模拟车自动上报位置 → **运输监控** 查看地图轨迹
4. 使用 `station_b` 登录 → **移动签收** → 输入签收码或单号确认
5. 使用 `admin` 登录 → **指标看板** 查看完成率、错发率

## 项目结构

```
express-station-transfer/
├── backend/          # Spring Boot：controller → service → mapper
├── frontend/         # Vue3 页面：station / dispatch / mobile / stats
├── sim-vehicle/      # 模拟无人车 GPS 上报客户端
├── sql/              # init.sql 建表与演示数据，fix-charset.sql 字符集修复
├── docs/             # 架构说明、ER、API 文档、架构图源文件
├── agent-test/       # Playwright E2E 测试与截图脚本
├── screenshots/      # 界面测试截图（01–06）
├── scripts/          # 构建与截图辅助脚本
└── docker-compose.yml
```

## 本地开发

### 1. 数据库

```bash
mysql -u root -p < sql/init.sql
# 若界面中文乱码，执行：
mysql -u root -p zjj_transfer < sql/fix-charset.sql
```

### 2. 后端

```bash
cd backend
mvn spring-boot:run
# 默认 http://localhost:8080
```

可选环境变量：`DB_HOST`、`DB_USER`、`DB_PASSWORD`

### 3. 前端

```bash
cd frontend
npm install
npm run dev
# http://localhost:5173
```

### 4. 模拟无人车

```bash
cd sim-vehicle
python simulator.py
```

## 测试

### 手工测试

| 步骤 | 操作 | 预期 |
|------|------|------|
| 1 | 出发站创建调拨单 | 状态为待分配，生成签收码 |
| 2 | 调度分配无人车 | 状态变为已分配/运输中 |
| 3 | 等待模拟车上报 | 监控页出现轨迹与进度 |
| 4 | 到达站签收 | 状态变为已签收，车辆恢复空闲 |
| 5 | 查看台账与 KPI | 数据更新 |

### 自动化测试（Playwright）

```bash
# 确保系统已启动（Docker 或本地 dev）
cd agent-test
npm install
BASE_URL=http://localhost:5173 npm run capture   # 截图采集
# 或
BASE_URL=http://localhost:5173 npm test         # 断言测试
```

截图保存在 `screenshots/`（01–06），详见 [docs/agent-test-report.md](docs/agent-test-report.md)。

## 文档与架构图

| 文档 / 图片 | 说明 |
|-------------|------|
| [docs/architecture.md](docs/architecture.md) | 系统架构与分层说明 |
| [docs/api-overview.md](docs/api-overview.md) | REST / WebSocket 接口概览 |
| [docs/database-er.md](docs/database-er.md) | 数据库 ER 说明 |
| [docs/images/architecture-system.png](docs/images/architecture-system.png) | 系统总体架构图 |
| [docs/images/architecture-deploy.png](docs/images/architecture-deploy.png) | Docker 部署架构图 |
| [docs/images/database-er.png](docs/images/database-er.png) | 数据库 ER 图 |

## 停止服务

```bash
docker compose down
# 清空数据库卷（慎用）
docker compose down -v
```

## 说明

本仓库为毕业设计系统实现代码与文档，**不含论文正文**。论文相关 LaTeX 源文件与 PDF 请保留在本地 `thesis/` 目录。

## License

MIT
