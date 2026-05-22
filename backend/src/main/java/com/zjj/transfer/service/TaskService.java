package com.zjj.transfer.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zjj.transfer.common.BusinessException;
import com.zjj.transfer.dto.AssignTaskRequest;
import com.zjj.transfer.dto.MonitoringTaskVO;
import com.zjj.transfer.dto.VehicleReportRequest;
import com.zjj.transfer.entity.*;
import com.zjj.transfer.mapper.*;
import com.zjj.transfer.websocket.TrajectoryWebSocketHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskService {
    private final TransportTaskMapper taskMapper;
    private final TransferOrderMapper orderMapper;
    private final VehicleMapper vehicleMapper;
    private final TrajectoryPointMapper trajectoryMapper;
    private final StationMapper stationMapper;
    private final OrderService orderService;
    private final TrajectoryWebSocketHandler wsHandler;

    public TaskService(TransportTaskMapper taskMapper, TransferOrderMapper orderMapper,
                       VehicleMapper vehicleMapper, TrajectoryPointMapper trajectoryMapper,
                       StationMapper stationMapper, OrderService orderService,
                       TrajectoryWebSocketHandler wsHandler) {
        this.taskMapper = taskMapper;
        this.orderMapper = orderMapper;
        this.vehicleMapper = vehicleMapper;
        this.trajectoryMapper = trajectoryMapper;
        this.stationMapper = stationMapper;
        this.orderService = orderService;
        this.wsHandler = wsHandler;
    }

    @Transactional
    public TransportTask assign(AssignTaskRequest req) {
        TransferOrder order = orderService.getEntity(req.getOrderId());
        if (!"PENDING_ASSIGN".equals(order.getStatus())) {
            throw new BusinessException("仅待分配状态可指派车辆");
        }
        Vehicle vehicle = vehicleMapper.selectById(req.getVehicleId());
        if (vehicle == null) throw new BusinessException("无人车不存在");
        if (!"IDLE".equals(vehicle.getStatus())) throw new BusinessException("车辆非空闲状态");

        TransportTask task = new TransportTask();
        task.setOrderId(order.getId());
        task.setVehicleId(vehicle.getId());
        task.setPlannedDeparture(req.getPlannedDeparture() != null ? req.getPlannedDeparture() : LocalDateTime.now());
        task.setPackageStatus("NORMAL");
        task.setProgress(BigDecimal.ZERO);
        taskMapper.insert(task);

        orderService.updateStatus(order, "ASSIGNED", "分配无人车 " + vehicle.getCode());
        vehicle.setStatus("TRANSPORT");
        vehicle.setCurrentTaskId(task.getId());
        vehicleMapper.updateById(vehicle);
        return task;
    }

    @Transactional
    public void startTransit(Long taskId) {
        TransportTask task = taskMapper.selectById(taskId);
        if (task == null) return;
        TransferOrder order = orderMapper.selectById(task.getOrderId());
        if ("ASSIGNED".equals(order.getStatus())) {
            task.setActualDeparture(LocalDateTime.now());
            taskMapper.updateById(task);
            orderService.updateStatus(order, "IN_TRANSIT", "无人车出发");
        }
    }

    @Transactional
    public void reportLocation(VehicleReportRequest req) {
        TransportTask task = taskMapper.selectById(req.getTaskId());
        if (task == null) throw new BusinessException("运输任务不存在");

        if (task.getActualDeparture() == null) startTransit(task.getId());

        TrajectoryPoint point = new TrajectoryPoint();
        point.setTaskId(req.getTaskId());
        point.setLatitude(req.getLatitude());
        point.setLongitude(req.getLongitude());
        point.setSpeed(req.getSpeed() != null ? req.getSpeed() : BigDecimal.valueOf(15));
        point.setRecordedAt(LocalDateTime.now());
        trajectoryMapper.insert(point);

        if (req.getPackageStatus() != null) {
            task.setPackageStatus(req.getPackageStatus());
        }
        if (req.getProgress() != null) {
            task.setProgress(req.getProgress());
            if (req.getProgress().compareTo(BigDecimal.ONE) >= 0) {
                TransferOrder order = orderMapper.selectById(task.getOrderId());
                if ("IN_TRANSIT".equals(order.getStatus())) {
                    task.setActualArrival(LocalDateTime.now());
                    taskMapper.updateById(task);
                    orderService.updateStatus(order, "ARRIVED", "无人车到达目的站");
                }
            } else {
                taskMapper.updateById(task);
            }
        } else {
            taskMapper.updateById(task);
        }

        Vehicle vehicle = vehicleMapper.selectById(req.getVehicleId());
        if (vehicle != null) {
            vehicle.setLatitude(req.getLatitude());
            vehicle.setLongitude(req.getLongitude());
            vehicleMapper.updateById(vehicle);
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("taskId", req.getTaskId());
        payload.put("latitude", req.getLatitude());
        payload.put("longitude", req.getLongitude());
        payload.put("speed", point.getSpeed());
        payload.put("packageStatus", task.getPackageStatus());
        payload.put("progress", task.getProgress());
        payload.put("recordedAt", point.getRecordedAt().toString());
        wsHandler.broadcast(req.getTaskId(), payload);
    }

    public List<MonitoringTaskVO> listMonitoring() {
        List<TransportTask> tasks = taskMapper.selectList(new LambdaQueryWrapper<TransportTask>()
                .isNotNull(TransportTask::getActualDeparture)
                .isNull(TransportTask::getActualArrival));
        List<MonitoringTaskVO> result = new ArrayList<>();
        for (TransportTask task : tasks) {
            result.add(toMonitoring(task));
        }
        List<TransferOrder> assigned = orderMapper.selectList(new LambdaQueryWrapper<TransferOrder>()
                .eq(TransferOrder::getStatus, "ASSIGNED"));
        for (TransferOrder order : assigned) {
            TransportTask task = taskMapper.selectOne(new LambdaQueryWrapper<TransportTask>()
                    .eq(TransportTask::getOrderId, order.getId()));
            if (task != null) result.add(toMonitoring(task));
        }
        return result.stream().distinct().collect(Collectors.toList());
    }

    public List<TrajectoryPoint> getTrajectory(Long taskId) {
        return trajectoryMapper.selectList(new LambdaQueryWrapper<TrajectoryPoint>()
                .eq(TrajectoryPoint::getTaskId, taskId)
                .orderByAsc(TrajectoryPoint::getRecordedAt));
    }

    public TransportTask getActiveTaskForVehicle(Long vehicleId) {
        return taskMapper.selectOne(new LambdaQueryWrapper<TransportTask>()
                .eq(TransportTask::getVehicleId, vehicleId)
                .isNull(TransportTask::getActualArrival)
                .orderByDesc(TransportTask::getCreatedAt)
                .last("LIMIT 1"));
    }

    public TransportTask getById(Long taskId) {
        return taskMapper.selectById(taskId);
    }

    private MonitoringTaskVO toMonitoring(TransportTask task) {
        MonitoringTaskVO vo = new MonitoringTaskVO();
        vo.setTaskId(task.getId());
        vo.setOrderId(task.getOrderId());
        vo.setPackageStatus(task.getPackageStatus());
        vo.setProgress(task.getProgress());
        vo.setActualDeparture(task.getActualDeparture());

        TransferOrder order = orderMapper.selectById(task.getOrderId());
        if (order != null) {
            vo.setOrderNo(order.getOrderNo());
            vo.setStatus(order.getStatus());
            Station from = stationMapper.selectById(order.getFromStationId());
            Station to = stationMapper.selectById(order.getToStationId());
            if (from != null) vo.setFromStationName(from.getName());
            if (to != null) vo.setToStationName(to.getName());
        }
        Vehicle vehicle = vehicleMapper.selectById(task.getVehicleId());
        if (vehicle != null) {
            vo.setVehicleCode(vehicle.getCode());
            vo.setLatitude(vehicle.getLatitude());
            vo.setLongitude(vehicle.getLongitude());
        }
        return vo;
    }
}
