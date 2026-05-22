package com.zjj.transfer.dto;

import lombok.Data;
import java.math.BigDecimal;
import javax.validation.constraints.NotNull;

@Data
public class VehicleReportRequest {
    @NotNull private Long taskId;
    @NotNull private Long vehicleId;
    @NotNull private BigDecimal latitude;
    @NotNull private BigDecimal longitude;
    private BigDecimal speed;
    private String packageStatus;
    private BigDecimal progress;
}
