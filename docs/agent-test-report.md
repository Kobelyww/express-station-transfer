# 智能体自动化测试报告

## 测试工具

使用 **Playwright** 作为端到端测试智能体，模拟真实用户操作 Web 界面并自动截图，用于论文「系统测试」章节配图。

## 执行命令

```bash
# 1. 启动 MySQL、后端、前端（见 README）
# 2. 采集截图（推荐，使用系统 Chrome，无需下载 Chromium）
cd agent-test
npm install
BASE_URL=http://localhost:5173 npm run capture

# 或运行 Playwright 测试套件
BASE_URL=http://localhost:5173 npm test
```

## 测试路径

覆盖论文核心业务流程：登录 → 创建调拨单 → 分配无人车 → 监控轨迹 → 移动签收页 → 统计看板。

## 截图说明

| 文件 | 业务含义 |
|------|----------|
| `screenshots/01-login.png` | 中心站操作员登录成功，进入调拨单管理页，验证 JWT 鉴权与角色路由 |
| `screenshots/02-create-order.png` | 出发站创建调拨单，填写目的站与包裹数量，系统生成待分配单 |
| `screenshots/03-assign-vehicle.png` | 调度员为调拨单分配无人车 UAV，任务与车辆绑定 |
| `screenshots/04-monitor-map.png` | 运输监控页展示 Leaflet 地图与无人车轨迹（模拟车 5 秒上报） |
| `screenshots/05-mobile-sign.png` | 移动签收响应式页面，支持签收码/单号输入（现场扫码场景） |
| `screenshots/06-stats-dashboard.png` | 统计看板展示完成率、错发率及 ECharts 图表 |

## 断言要点

- 登录后 URL 跳转到角色对应首页
- 创建调拨单后列表出现新记录
- 分配后调度页可操作完成
- 监控页地图容器渲染成功
- 统计页 KPI 数字区域可见

## 与论文测试章对应

| 论文测试项 | 自动化覆盖 |
|------------|------------|
| 功能测试-调拨单创建 | 02-create-order |
| 功能测试-任务分配 | 03-assign-vehicle |
| 功能测试-轨迹监控 | 04-monitor-map |
| 功能测试-移动签收 | 05-mobile-sign |
| 功能测试-统计分析 | 06-stats-dashboard |

## 智能体含义说明

本项目的「智能体」指 **Playwright 自动化测试代理**：它代替人工重复点击、填表、切换账号，在固定流程下采集界面截图，保证答辩演示与论文插图的一致性、可复现性。Cursor Agent 或 CI 均可调用同一套脚本执行。
