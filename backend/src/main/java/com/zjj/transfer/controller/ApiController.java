package com.zjj.transfer.controller;

import com.zjj.transfer.common.Result;
import com.zjj.transfer.dto.*;
import com.zjj.transfer.entity.Station;
import com.zjj.transfer.entity.TrajectoryPoint;
import com.zjj.transfer.entity.TransportTask;
import com.zjj.transfer.entity.Vehicle;
import com.zjj.transfer.mapper.StationMapper;
import com.zjj.transfer.service.*;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ApiController {
    private final AuthService authService;
    private final OrderService orderService;
    private final TaskService taskService;
    private final SignService signService;
    private final StatsService statsService;
    private final VehicleService vehicleService;
    private final StationMapper stationMapper;

    public ApiController(AuthService authService, OrderService orderService, TaskService taskService,
                         SignService signService, StatsService statsService, VehicleService vehicleService,
                         StationMapper stationMapper) {
        this.authService = authService;
        this.orderService = orderService;
        this.taskService = taskService;
        this.signService = signService;
        this.statsService = statsService;
        this.vehicleService = vehicleService;
        this.stationMapper = stationMapper;
    }

    @PostMapping("/auth/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return Result.ok(authService.login(req));
    }

    @GetMapping("/stations")
    public Result<List<Station>> stations() {
        return Result.ok(stationMapper.selectList(null));
    }

    @PostMapping("/transfer-orders")
    public Result<OrderDetailVO> createOrder(@Valid @RequestBody CreateOrderRequest req) {
        return Result.ok(orderService.createOrder(req));
    }

    @GetMapping("/transfer-orders")
    public Result<List<OrderDetailVO>> listOrders(@RequestParam(required = false) String status,
                                                   @RequestParam(required = false) Long stationId) {
        return Result.ok(orderService.listOrders(status, stationId));
    }

    @GetMapping("/transfer-orders/{orderNo}")
    public Result<OrderDetailVO> getOrder(@PathVariable String orderNo) {
        return Result.ok(orderService.getByOrderNo(orderNo));
    }

    @GetMapping("/transfer-orders/token/{signToken}")
    public Result<OrderDetailVO> getByToken(@PathVariable String signToken) {
        return Result.ok(orderService.getBySignToken(signToken));
    }

    @GetMapping("/vehicles")
    public Result<List<Vehicle>> vehicles(@RequestParam(required = false) String status) {
        return Result.ok(vehicleService.list(status));
    }

    @PutMapping("/vehicles")
    public Result<Vehicle> saveVehicle(@RequestBody Vehicle vehicle) {
        return Result.ok(vehicleService.save(vehicle));
    }

    @PostMapping("/tasks/assign")
    public Result<TransportTask> assign(@Valid @RequestBody AssignTaskRequest req) {
        return Result.ok(taskService.assign(req));
    }

    @GetMapping("/tasks/monitoring")
    public Result<List<MonitoringTaskVO>> monitoring() {
        return Result.ok(taskService.listMonitoring());
    }

    @GetMapping("/tasks/{taskId}/trajectory")
    public Result<List<TrajectoryPoint>> trajectory(@PathVariable Long taskId) {
        return Result.ok(taskService.getTrajectory(taskId));
    }

    @PostMapping("/sign/confirm")
    public Result<Void> sign(@Valid @RequestBody SignConfirmRequest req) {
        signService.confirm(req);
        return Result.ok();
    }

    @GetMapping("/stats/ledger")
    public Result<List<OrderDetailVO>> ledger(@RequestParam(required = false) String start,
                                              @RequestParam(required = false) String end,
                                              @RequestParam(required = false) Long stationId) {
        LocalDate s = start != null ? LocalDate.parse(start) : null;
        LocalDate e = end != null ? LocalDate.parse(end) : null;
        return Result.ok(statsService.ledger(s, e, stationId));
    }

    @GetMapping("/stats/kpi")
    public Result<KpiVO> kpi() {
        return Result.ok(statsService.kpi());
    }
}
