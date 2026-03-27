package com.material.common.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

@Data
public class MaterialAddDTO implements Serializable {

    @NotBlank(message = "资料名称不能为空")
    private String materialName;

    @NotBlank(message = "资料科目不能为空")
    private String materialSubject;

    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能小于0")
    private Integer stockCount;

    @NotBlank(message = "资料图片不能为空")
    private String materialImage;
}
