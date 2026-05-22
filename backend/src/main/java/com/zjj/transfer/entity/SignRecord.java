package com.zjj.transfer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sign_record")
public class SignRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Long signerId;
    private String signMethod;
    private Boolean hasException;
    private String remark;
    private LocalDateTime signedAt;
}
