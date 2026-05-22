package com.zjj.transfer.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zjj.transfer.common.BusinessException;
import com.zjj.transfer.dto.*;
import com.zjj.transfer.entity.*;
import com.zjj.transfer.mapper.*;
import com.zjj.transfer.security.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final TransferOrderMapper orderMapper;
    private final PackageItemMapper packageMapper;
    private final StationMapper stationMapper;
    private final OrderStatusLogMapper logMapper;
    private final TransportTaskMapper taskMapper;
    private final SysUserMapper userMapper;
    private final VehicleMapper vehicleMapper;

    public OrderService(TransferOrderMapper orderMapper, PackageItemMapper packageMapper,
                        StationMapper stationMapper, OrderStatusLogMapper logMapper,
                        TransportTaskMapper taskMapper, SysUserMapper userMapper,
                        VehicleMapper vehicleMapper) {
        this.orderMapper = orderMapper;
        this.packageMapper = packageMapper;
        this.stationMapper = stationMapper;
        this.logMapper = logMapper;
        this.taskMapper = taskMapper;
        this.userMapper = userMapper;
        this.vehicleMapper = vehicleMapper;
    }

    @Transactional
    public OrderDetailVO createOrder(CreateOrderRequest req) {
        UserContext ctx = UserContext.get();
        if (ctx.getStationId() == null) throw new BusinessException("仅站点操作员可创建调拨单");
        String orderNo = "TB" + LocalDate.now().toString().replace("-", "") +
                String.format("%04d", (int) (System.currentTimeMillis() % 10000));
        String signToken = UUID.randomUUID().toString().replace("-", "");

        TransferOrder order = new TransferOrder();
        order.setOrderNo(orderNo);
        order.setFromStationId(ctx.getStationId());
        order.setToStationId(req.getToStationId());
        order.setPackageCount(req.getPackageCount());
        order.setPackageType(req.getPackageType());
        order.setRemark(req.getRemark());
        order.setStatus("PENDING_ASSIGN");
        order.setSignToken(signToken);
        order.setCreatorId(ctx.getUserId());
        orderMapper.insert(order);

        if (req.getPackages() != null) {
            for (CreateOrderRequest.PackageDto p : req.getPackages()) {
                PackageItem item = new PackageItem();
                item.setOrderId(order.getId());
                item.setBarcode(p.getBarcode());
                item.setPackageType(p.getPackageType());
                if (p.getWeight() != null) item.setWeight(java.math.BigDecimal.valueOf(p.getWeight()));
                packageMapper.insert(item);
            }
        }
        logStatus(order.getId(), null, "PENDING_ASSIGN", "创建调拨单");
        return toDetail(order);
    }

    public List<OrderDetailVO> listOrders(String status, Long stationId) {
        LambdaQueryWrapper<TransferOrder> q = new LambdaQueryWrapper<>();
        UserContext ctx = UserContext.get();
        if ("STATION".equals(ctx.getRole()) && ctx.getStationId() != null) {
            q.and(w -> w.eq(TransferOrder::getFromStationId, ctx.getStationId())
                    .or().eq(TransferOrder::getToStationId, ctx.getStationId()));
        }
        if (status != null && !status.isEmpty()) q.eq(TransferOrder::getStatus, status);
        if (stationId != null) q.and(w -> w.eq(TransferOrder::getFromStationId, stationId)
                .or().eq(TransferOrder::getToStationId, stationId));
        q.orderByDesc(TransferOrder::getCreatedAt);
        return orderMapper.selectList(q).stream().map(this::toDetail).collect(Collectors.toList());
    }

    public OrderDetailVO getByOrderNo(String orderNo) {
        TransferOrder order = orderMapper.selectOne(new LambdaQueryWrapper<TransferOrder>()
                .eq(TransferOrder::getOrderNo, orderNo));
        if (order == null) throw new BusinessException("调拨单不存在");
        return toDetail(order);
    }

    public OrderDetailVO getBySignToken(String signToken) {
        TransferOrder order = orderMapper.selectOne(new LambdaQueryWrapper<TransferOrder>()
                .eq(TransferOrder::getSignToken, signToken));
        if (order == null) throw new BusinessException("签收码无效");
        return toDetail(order);
    }

    public void logStatus(Long orderId, String from, String to, String remark) {
        OrderStatusLog log = new OrderStatusLog();
        log.setOrderId(orderId);
        log.setFromStatus(from);
        log.setToStatus(to);
        log.setOperatorId(UserContext.get() != null ? UserContext.get().getUserId() : null);
        log.setRemark(remark);
        logMapper.insert(log);
    }

    public OrderDetailVO toDetail(TransferOrder order) {
        OrderDetailVO vo = new OrderDetailVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setFromStationId(order.getFromStationId());
        vo.setToStationId(order.getToStationId());
        vo.setPackageCount(order.getPackageCount());
        vo.setPackageType(order.getPackageType());
        vo.setRemark(order.getRemark());
        vo.setStatus(order.getStatus());
        vo.setSignToken(order.getSignToken());
        vo.setCreatedAt(order.getCreatedAt());

        Station from = stationMapper.selectById(order.getFromStationId());
        Station to = stationMapper.selectById(order.getToStationId());
        if (from != null) {
            vo.setFromStationName(from.getName());
            vo.setFromLat(from.getLatitude());
            vo.setFromLng(from.getLongitude());
        }
        if (to != null) {
            vo.setToStationName(to.getName());
            vo.setToLat(to.getLatitude());
            vo.setToLng(to.getLongitude());
        }
        if (order.getCreatorId() != null) {
            SysUser u = userMapper.selectById(order.getCreatorId());
            if (u != null) vo.setCreatorName(u.getRealName());
        }
        TransportTask task = taskMapper.selectOne(new LambdaQueryWrapper<TransportTask>()
                .eq(TransportTask::getOrderId, order.getId()));
        if (task != null) {
            vo.setTaskId(task.getId());
            Vehicle vehicle = vehicleMapper.selectById(task.getVehicleId());
            if (vehicle != null) vo.setVehicleCode(vehicle.getCode());
        }
        return vo;
    }

    public TransferOrder getEntity(Long id) {
        TransferOrder o = orderMapper.selectById(id);
        if (o == null) throw new BusinessException("调拨单不存在");
        return o;
    }

    public void updateStatus(TransferOrder order, String newStatus, String remark) {
        String old = order.getStatus();
        order.setStatus(newStatus);
        orderMapper.updateById(order);
        logStatus(order.getId(), old, newStatus, remark);
    }
}
