# 数据库 ER 设计

## ER 图

```mermaid
erDiagram
    station ||--o{ sys_user : has
    station ||--o{ transfer_order : from_station
    station ||--o{ transfer_order : to_station
    transfer_order ||--o{ package_item : contains
    transfer_order ||--o| transport_task : has
    transfer_order ||--o| sign_record : signed
    transfer_order ||--o{ order_status_log : logs
    transfer_order ||--o{ error_report : errors
    vehicle ||--o{ transport_task : executes
    transport_task ||--o{ trajectory_point : tracks

    station {
        bigint id PK
        varchar name
        decimal latitude
        decimal longitude
    }
    sys_user {
        bigint id PK
        varchar username
        varchar role
        bigint station_id FK
    }
    transfer_order {
        bigint id PK
        varchar order_no UK
        bigint from_station_id FK
        bigint to_station_id FK
        varchar status
        varchar sign_token UK
    }
    vehicle {
        bigint id PK
        varchar code UK
        varchar status
    }
    transport_task {
        bigint id PK
        bigint order_id FK
        bigint vehicle_id FK
        decimal progress
    }
    trajectory_point {
        bigint id PK
        bigint task_id FK
        decimal latitude
        decimal longitude
    }
```

## 表说明

| 表名 | 说明 |
|------|------|
| station | 快递站点及经纬度 |
| sys_user | 系统用户（站点/调度/管理员） |
| vehicle | 无人车及实时位置 |
| transfer_order | 调拨单主表 |
| package_item | 包裹明细（可扩展条码） |
| transport_task | 运输任务，关联单与车 |
| trajectory_point | GPS 轨迹点 |
| sign_record | 签收记录 |
| order_status_log | 状态变更审计日志 |
| error_report | 错发/异常统计 |

初始化脚本：[`sql/init.sql`](../sql/init.sql)

ER 图 PNG：[`images/database-er.png`](images/database-er.png)
