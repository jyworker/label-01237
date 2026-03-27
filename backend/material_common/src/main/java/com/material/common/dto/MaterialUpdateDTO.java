package com.material.common.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class MaterialUpdateDTO implements Serializable {

    @NotNull(message = "资料ID不能为空")
    private Integer id;

    private String materialName;

    private String materialSubject;

    @Min(value = 0, message = "库存数量不能小于0")
    private Integer stockCount;
}
