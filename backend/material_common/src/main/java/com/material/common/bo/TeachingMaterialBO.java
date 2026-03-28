package com.material.common.bo;

import lombok.Data;

import java.io.Serializable;

/**
 * 教材业务对象
 */
@Data
public class TeachingMaterialBO implements Serializable {

    private Integer id;

    private String materialName;

    private String materialSubject;

    private Integer stockCount;

    private String materialImage;
}
