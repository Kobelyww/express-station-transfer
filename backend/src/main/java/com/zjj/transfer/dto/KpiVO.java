package com.zjj.transfer.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class KpiVO {
    private long totalOrders;
    private long signedOrders;
    private long errorOrders;
    private double completionRate;
    private double errorRate;
    private double avgHours;
}
