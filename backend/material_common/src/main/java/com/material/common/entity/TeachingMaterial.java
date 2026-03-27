package com.material.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("tb_teaching_material")
public class TeachingMaterial implements Serializable {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private String materialName;

    private String materialSubject;

    private Integer stockCount;

    private String materialImage;
}
