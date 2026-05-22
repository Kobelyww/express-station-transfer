# API 接口清单

基础路径：`/api/v1`  
鉴权：除登录与模拟车上报外，请求头需 `Authorization: Bearer <token>`

## 认证

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/auth/login` | 登录，返回 JWT |

## 站点

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/stations` | 站点列表 |
| POST | `/transfer-orders` | 创建调拨单 |
| GET | `/transfer-orders` | 调拨单列表 |
| GET | `/transfer-orders/{orderNo}` | 按单号查询 |
| GET | `/transfer-orders/token/{signToken}` | 按签收码查询 |

## 调度

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/vehicles` | 无人车列表 |
| PUT | `/vehicles` | 新增/编辑车辆 |
| POST | `/tasks/assign` | 分配无人车 |
| GET | `/tasks/monitoring` | 在途任务监控 |
| GET | `/tasks/{taskId}/trajectory` | 历史轨迹 |

## 签收

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/sign/confirm` | 确认签收 |

## 统计

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/stats/ledger` | 调拨台账 |
| GET | `/stats/kpi` | 完成率/错发率/时效 |

## 模拟无人车（无需 JWT）

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/sim/report` | 上报 GPS 与进度 |
| GET | `/sim/active-tasks` | 获取当前运输任务 |

## WebSocket

| 路径 | 说明 |
|------|------|
| `/ws/trajectory/{taskId}` | 订阅任务实时轨迹 |
