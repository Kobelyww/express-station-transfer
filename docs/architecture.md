# 系统架构说明

## 总体架构

系统采用前后端分离架构，由 Web 管理平台、移动签收页、模拟无人车客户端、Spring Boot 后端及 MySQL 数据库组成。

```
┌─────────────┐  ┌─────────────┐  ┌─────────────┐
│ Web管理平台  │  │ 移动签收H5  │  │ 模拟无人车   │
│  Vue3+EP    │  │  响应式页面  │  │  Python 5s  │
└──────┬──────┘  └──────┬──────┘  └──────┬──────┘
       │ HTTP/JWT       │ HTTP/JWT       │ HTTP
       └────────────────┼────────────────┘
                        ▼
              ┌─────────────────────┐
              │ Spring Boot 2.7   │
              │ REST + WebSocket    │
              │ MyBatis Plus      │
              └─────────┬───────────┘
                        ▼
              ┌─────────────────────┐
              │ MySQL 8.0         │
              └─────────────────────┘
```

## 分层结构

### 后端 (`backend/`)

| 包 | 职责 |
|---|---|
| `controller` | REST API、模拟车适配接口 |
| `service` | 业务逻辑、状态机流转 |
| `mapper` | MyBatis Plus 数据访问 |
| `entity` | 数据库实体 |
| `dto` | 请求/响应对象 |
| `security` | JWT 鉴权、用户上下文 |
| `websocket` | 轨迹实时推送 |

### 前端 (`frontend/`)

| 目录 | 职责 |
|---|---|
| `views/station` | 站点端：调拨单创建与列表 |
| `views/dispatch` | 调度端：车辆、分配、监控 |
| `views/mobile` | 移动签收 |
| `views/stats` | 台账与 KPI 看板 |
| `api` | Axios 封装 |
| `stores` | Pinia 用户状态 |

## 调拨单状态机

```
PENDING_ASSIGN → ASSIGNED → IN_TRANSIT → ARRIVED → SIGNED
                    ↓                         ↓
                 (分配车辆)              ERROR (异常签收)
```

## 数据流

1. **创建调拨单**：站点操作员 → `POST /transfer-orders` → 生成单号与 signToken
2. **分配任务**：调度员 → `POST /tasks/assign` → 绑定无人车，状态 ASSIGNED
3. **运输上报**：模拟车 → `POST /sim/report` → 写轨迹点 + WebSocket 推送
4. **签收确认**：到达站 → `POST /sign/confirm` → SIGNED，释放车辆
5. **统计台账**：`GET /stats/ledger` / `GET /stats/kpi`

## 部署架构

Docker Compose 启动 4 个服务：`mysql`、`backend`、`frontend`(Nginx)、`sim-vehicle`。

架构图文件（可直接插入论文，**推荐 PNG**）：

| PNG（论文插图） | SVG | 说明 |
|----------------|-----|------|
| [architecture-system.png](images/architecture-system.png) | [architecture-system.svg](images/architecture-system.svg) | 系统总体架构 |
| [architecture-deploy.png](images/architecture-deploy.png) | [architecture-deploy.svg](images/architecture-deploy.svg) | Docker 部署架构 |
| [business-flow.png](images/business-flow.png) | [business-flow.svg](images/business-flow.svg) | 业务流程 |
| [database-er.png](images/database-er.png) | [database-er.svg](images/database-er.svg) | 数据库 ER |
| [state-machine.png](images/state-machine.png) | — | 调拨单状态机 |
| [mod-overview.png](images/mod-overview.png) | — | 功能模块总览 |
| [mod-station.png](images/mod-station.png) | — | 站点端模块 |
| [mod-dispatch.png](images/mod-dispatch.png) | — | 调度端模块 |
| [mod-mobile.png](images/mod-mobile.png) | — | 移动签收模块 |
| [mod-stats.png](images/mod-stats.png) | — | 统计模块 |
| [seq-login.png](images/seq-login.png) | — | 登录认证时序图 |
| [seq-create-order.png](images/seq-create-order.png) | — | 创建调拨单时序图 |
| [seq-assign-task.png](images/seq-assign-task.png) | — | 任务分配时序图 |
| [seq-transport-monitor.png](images/seq-transport-monitor.png) | — | 运输监控时序图 |
| [seq-sign.png](images/seq-sign.png) | — | 移动签收时序图 |
| [seq-stats.png](images/seq-stats.png) | — | 统计查询时序图 |

架构图 PNG 由 AI 生图工具直接生成（论文插图推荐使用 `docs/images/*.png`）。Mermaid 源文件见 `docs/diagrams/*.mmd`，SVG 备份见 `docs/images/*.svg`。
