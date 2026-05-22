package com.zjj.transfer.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class AssignTaskRequest {
    @NotNull private Long orderId;
    @NotNull private Long vehicleId;
    private LocalDateTime plannedDeparture;
}
