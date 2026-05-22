package com.zjj.transfer.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class SignConfirmRequest {
    private String orderNo;
    private String signToken;
    @NotBlank private String signMethod;
    private Boolean hasException;
    private String remark;
}
