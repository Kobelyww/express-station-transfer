package com.zjj.transfer.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MonitoringTaskVO {
    private Long taskId;
    private Long orderId;
    private String orderNo;
    private String vehicleCode;
    private String status;
    private String packageStatus;
    private BigDecimal progress;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private String fromStationName;
    private String toStationName;
    private LocalDateTime actualDeparture;
}
