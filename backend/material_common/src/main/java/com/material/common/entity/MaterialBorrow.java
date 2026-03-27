package com.material.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@TableName("tb_material_borrow")
public class MaterialBorrow implements Serializable {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer materialId;

    private String borrower;

    private LocalDate borrowDate;
}
