package com.zjj.transfer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("vehicle")
public class Vehicle {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String code;
    private BigDecimal loadCapacity;
    private String status;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Long currentTaskId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
