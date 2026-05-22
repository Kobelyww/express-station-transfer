package com.zjj.transfer.dto;

import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CreateOrderRequest {
    @NotNull private Long toStationId;
    @Min(1) private Integer packageCount;
    private String packageType;
    private String remark;
    private List<PackageDto> packages;

    @Data
    public static class PackageDto {
        private String barcode;
        private String packageType;
        private Double weight;
    }
}
