package com.zjj.transfer.controller;

import com.zjj.transfer.common.Result;
import com.zjj.transfer.dto.VehicleReportRequest;
import com.zjj.transfer.entity.TransportTask;
import com.zjj.transfer.entity.Vehicle;
import com.zjj.transfer.service.TaskService;
import com.zjj.transfer.service.VehicleService;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sim")
public class SimVehicleController {
    private final TaskService taskService;
    private final VehicleService vehicleService;

    public SimVehicleController(TaskService taskService, VehicleService vehicleService) {
        this.taskService = taskService;
        this.vehicleService = vehicleService;
    }

    @PostMapping("/report")
    public Result<Void> report(@Valid @RequestBody VehicleReportRequest req) {
        taskService.reportLocation(req);
        return Result.ok();
    }

    @GetMapping("/active-tasks")
    public Result<Map<String, Object>> activeTasks() {
        List<Vehicle> vehicles = vehicleService.list(null);
        for (Vehicle v : vehicles) {
            if (v.getCurrentTaskId() == null && !"TRANSPORT".equals(v.getStatus())) continue;
            TransportTask task = v.getCurrentTaskId() != null
                    ? taskService.getById(v.getCurrentTaskId())
                    : taskService.getActiveTaskForVehicle(v.getId());
            if (task != null && task.getActualArrival() == null) {
                Map<String, Object> result = new HashMap<>();
                result.put("vehicleId", v.getId());
                result.put("taskId", task.getId());
                result.put("orderId", task.getOrderId());
                return Result.ok(result);
            }
        }
        return Result.ok(null);
    }
}
