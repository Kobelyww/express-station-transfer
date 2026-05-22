package com.zjj.transfer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("package_item")
public class PackageItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String barcode;
    private String packageType;
    private BigDecimal weight;
    private LocalDateTime createdAt;
}
