package com.zjj.transfer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("transport_task")
public class TransportTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long vehicleId;
    private LocalDateTime plannedDeparture;
    private LocalDateTime actualDeparture;
    private LocalDateTime actualArrival;
    private String packageStatus;
    private BigDecimal progress;
    private LocalDateTime createdAt;
}
