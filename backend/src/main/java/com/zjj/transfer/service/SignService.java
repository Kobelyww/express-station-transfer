package com.zjj.transfer.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zjj.transfer.common.BusinessException;
import com.zjj.transfer.dto.SignConfirmRequest;
import com.zjj.transfer.entity.*;
import com.zjj.transfer.mapper.*;
import com.zjj.transfer.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class SignService {
    private final SignRecordMapper signMapper;
    private final TransferOrderMapper orderMapper;
    private final TransportTaskMapper taskMapper;
    private final VehicleMapper vehicleMapper;
    private final ErrorReportMapper errorMapper;
    private final OrderService orderService;

    public SignService(SignRecordMapper signMapper, TransferOrderMapper orderMapper,
                       TransportTaskMapper taskMapper, VehicleMapper vehicleMapper,
                       ErrorReportMapper errorMapper, OrderService orderService) {
        this.signMapper = signMapper;
        this.orderMapper = orderMapper;
        this.taskMapper = taskMapper;
        this.vehicleMapper = vehicleMapper;
        this.errorMapper = errorMapper;
        this.orderService = orderService;
    }

    @Transactional
    public void confirm(SignConfirmRequest req) {
        TransferOrder order;
        if (req.getSignToken() != null && !req.getSignToken().isEmpty()) {
            order = orderMapper.selectOne(new LambdaQueryWrapper<TransferOrder>()
                    .eq(TransferOrder::getSignToken, req.getSignToken()));
        } else if (req.getOrderNo() != null) {
            order = orderMapper.selectOne(new LambdaQueryWrapper<TransferOrder>()
                    .eq(TransferOrder::getOrderNo, req.getOrderNo()));
        } else {
            throw new BusinessException("请提供单号或签收码");
        }
        if (order == null) throw new BusinessException("调拨单不存在");
        if (!"ARRIVED".equals(order.getStatus()) && !"IN_TRANSIT".equals(order.getStatus())) {
            throw new BusinessException("当前状态不可签收: " + order.getStatus());
        }

        UserContext ctx = UserContext.get();
        if (ctx.getStationId() != null && !ctx.getStationId().equals(order.getToStationId())) {
            throw new BusinessException("仅目的站点可签收");
        }

        SignRecord record = new SignRecord();
        record.setOrderId(order.getId());
        record.setSignerId(ctx.getUserId());
        record.setSignMethod(req.getSignMethod());
        record.setHasException(Boolean.TRUE.equals(req.getHasException()));
        record.setRemark(req.getRemark());
        record.setSignedAt(LocalDateTime.now());
        signMapper.insert(record);

        if (Boolean.TRUE.equals(req.getHasException())) {
            ErrorReport err = new ErrorReport();
            err.setOrderId(order.getId());
            err.setErrorType("SIGN_EXCEPTION");
            err.setDescription(req.getRemark());
            err.setReporterId(ctx.getUserId());
            errorMapper.insert(err);
            orderService.updateStatus(order, "ERROR", "签收异常");
        } else {
            orderService.updateStatus(order, "SIGNED", "签收完成");
        }

        TransportTask task = taskMapper.selectOne(new LambdaQueryWrapper<TransportTask>()
                .eq(TransportTask::getOrderId, order.getId()));
        if (task != null && task.getActualArrival() == null) {
            task.setActualArrival(LocalDateTime.now());
            taskMapper.updateById(task);
        }
        if (task != null) {
            Vehicle v = vehicleMapper.selectById(task.getVehicleId());
            if (v != null) {
                v.setStatus("IDLE");
                v.setCurrentTaskId(null);
                vehicleMapper.updateById(v);
            }
        }
    }
}
