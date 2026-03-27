package com.material.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class BorrowCreateDTO implements Serializable {

    @NotNull(message = "资料ID不能为空")
    private Integer materialId;

    @NotBlank(message = "借阅人姓名不能为空")
    private String borrower;
}
