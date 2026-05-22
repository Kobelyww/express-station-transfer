package com.zjj.transfer.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDetailVO {
    private Long id;
    private String orderNo;
    private Long fromStationId;
    private String fromStationName;
    private Long toStationId;
    private String toStationName;
    private Integer packageCount;
    private String packageType;
    private String remark;
    private String status;
    private String signToken;
    private String creatorName;
    private LocalDateTime createdAt;
    private Long taskId;
    private String vehicleCode;
    private BigDecimal fromLat;
    private BigDecimal fromLng;
    private BigDecimal toLat;
    private BigDecimal toLng;
}
