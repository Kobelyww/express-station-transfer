package com.zjj.transfer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("error_report")
public class ErrorReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String errorType;
    private String description;
    private Long reporterId;
    private LocalDateTime createdAt;
}
