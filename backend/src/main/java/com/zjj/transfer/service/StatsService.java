package com.zjj.transfer.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zjj.transfer.dto.KpiVO;
import com.zjj.transfer.dto.OrderDetailVO;
import com.zjj.transfer.entity.ErrorReport;
import com.zjj.transfer.entity.SignRecord;
import com.zjj.transfer.entity.TransferOrder;
import com.zjj.transfer.mapper.ErrorReportMapper;
import com.zjj.transfer.mapper.SignRecordMapper;
import com.zjj.transfer.mapper.TransferOrderMapper;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StatsService {
    private final TransferOrderMapper orderMapper;
    private final SignRecordMapper signMapper;
    private final ErrorReportMapper errorMapper;
    private final OrderService orderService;

    public StatsService(TransferOrderMapper orderMapper, SignRecordMapper signMapper,
                        ErrorReportMapper errorMapper, OrderService orderService) {
        this.orderMapper = orderMapper;
        this.signMapper = signMapper;
        this.errorMapper = errorMapper;
        this.orderService = orderService;
    }

    public List<OrderDetailVO> ledger(LocalDate start, LocalDate end, Long stationId) {
        LambdaQueryWrapper<TransferOrder> q = new LambdaQueryWrapper<>();
        if (start != null) q.ge(TransferOrder::getCreatedAt, start.atStartOfDay());
        if (end != null) q.le(TransferOrder::getCreatedAt, end.plusDays(1).atStartOfDay());
        if (stationId != null) {
            q.and(w -> w.eq(TransferOrder::getFromStationId, stationId)
                    .or().eq(TransferOrder::getToStationId, stationId));
        }
        q.orderByDesc(TransferOrder::getCreatedAt);
        return orderMapper.selectList(q).stream().map(orderService::toDetail).collect(Collectors.toList());
    }

    public KpiVO kpi() {
        List<TransferOrder> all = orderMapper.selectList(null);
        long total = all.size();
        long signed = all.stream().filter(o -> "SIGNED".equals(o.getStatus())).count();
        long errors = errorMapper.selectCount(null);
        KpiVO vo = new KpiVO();
        vo.setTotalOrders(total);
        vo.setSignedOrders(signed);
        vo.setErrorOrders(errors);
        vo.setCompletionRate(total == 0 ? 0 : (signed * 100.0 / total));
        vo.setErrorRate(total == 0 ? 0 : (errors * 100.0 / total));

        double totalHours = 0;
        int count = 0;
        for (TransferOrder o : all) {
            if ("SIGNED".equals(o.getStatus())) {
                SignRecord sr = signMapper.selectOne(new LambdaQueryWrapper<SignRecord>()
                        .eq(SignRecord::getOrderId, o.getId()));
                if (sr != null && o.getCreatedAt() != null) {
                    totalHours += ChronoUnit.MINUTES.between(o.getCreatedAt(), sr.getSignedAt()) / 60.0;
                    count++;
                }
            }
        }
        vo.setAvgHours(count == 0 ? 0 : totalHours / count);
        return vo;
    }
}
