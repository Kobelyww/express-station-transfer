#!/usr/bin/env python3
"""模拟无人车客户端：每5秒上报GPS位置，沿出发站→目的站直线插值"""
import os
import time
import json
import urllib.request
import urllib.error

API_BASE = os.environ.get("API_BASE", "http://localhost:8080/api/v1")
INTERVAL = int(os.environ.get("REPORT_INTERVAL", "5"))


def http_get(path):
    req = urllib.request.Request(f"{API_BASE}{path}")
    with urllib.request.urlopen(req, timeout=10) as r:
        return json.loads(r.read().decode())


def http_post(path, data):
    body = json.dumps(data).encode()
    req = urllib.request.Request(
        f"{API_BASE}{path}", data=body,
        headers={"Content-Type": "application/json"}, method="POST"
    )
    with urllib.request.urlopen(req, timeout=10) as r:
        return json.loads(r.read().decode())


def get_active_task():
    try:
        res = http_get("/sim/active-tasks")
        if res.get("code") == 200 and res.get("data"):
            return res["data"]
    except Exception as e:
        print(f"[sim] 获取任务失败: {e}")
    return None


def get_order_coords(order_id):
    try:
        orders_res = http_get("/transfer-orders")
        if orders_res.get("code") != 200:
            return None, None, None, None
        for o in orders_res.get("data", []):
            if o.get("id") == order_id or o.get("taskId"):
                if o.get("id") == order_id or True:
                    return (
                        float(o.get("fromLat", 30.5728)),
                        float(o.get("fromLng", 114.3055)),
                        float(o.get("toLat", 30.585)),
                        float(o.get("toLng", 114.32)),
                    )
    except Exception:
        pass
    return 30.5728, 114.3055, 30.585, 114.32


def main():
    print(f"[sim] 无人车模拟客户端启动, API={API_BASE}, 间隔={INTERVAL}s")
    progress = 0.0
    task_info = None
    from_lat, from_lng, to_lat, to_lng = 30.5728, 114.3055, 30.585, 114.32

    while True:
        active = get_active_task()
        if active and active.get("taskId"):
            if not task_info or task_info.get("taskId") != active["taskId"]:
                task_info = active
                progress = 0.0
                print(f"[sim] 绑定任务 taskId={active['taskId']} vehicleId={active['vehicleId']}")

            progress = min(1.0, progress + 0.08)
            lat = from_lat + (to_lat - from_lat) * progress
            lng = from_lng + (to_lng - from_lng) * progress

            payload = {
                "taskId": active["taskId"],
                "vehicleId": active["vehicleId"],
                "latitude": round(lat, 7),
                "longitude": round(lng, 7),
                "speed": 15.0,
                "packageStatus": "NORMAL",
                "progress": round(progress, 4)
            }
            try:
                res = http_post("/sim/report", payload)
                if res.get("code") == 200:
                    print(f"[sim] 上报 progress={progress:.0%} ({lat:.4f},{lng:.4f})")
                if progress >= 1.0:
                    task_info = None
                    progress = 0.0
                    print("[sim] 任务完成，等待下一任务")
            except Exception as e:
                print(f"[sim] 上报失败: {e}")
        else:
            task_info = None
            progress = 0.0

        time.sleep(INTERVAL)


if __name__ == "__main__":
    main()
