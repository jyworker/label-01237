package com.material.service.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.material.common.bo.TeachingMaterialBO;
import com.material.common.dto.MaterialAddDTO;
import com.material.common.dto.MaterialUpdateDTO;
import com.material.common.entity.TeachingMaterial;

import java.util.List;

public interface TeachingMaterialService extends IService<TeachingMaterial> {

    TeachingMaterialBO addMaterial(MaterialAddDTO dto);

    void deleteMaterial(Integer id);

    TeachingMaterialBO updateMaterial(MaterialUpdateDTO dto);

    TeachingMaterialBO getMaterialById(Integer id);

    List<TeachingMaterialBO> listAll();

    boolean deductStock(Integer id);

    /**
     * 库存补偿回滚（+1）
     */
    boolean rollbackStock(Integer id);

    /**
     * 将实体对象转换为业务对象
     *
     * @param material 实体对象
     * @return 业务对象
     */
    default TeachingMaterialBO convertToBO(TeachingMaterial material) {
        TeachingMaterialBO bo = new TeachingMaterialBO();
        bo.setId(material.getId());
        bo.setMaterialName(material.getMaterialName());
        bo.setMaterialSubject(material.getMaterialSubject());
        bo.setStockCount(material.getStockCount());
        bo.setMaterialImage(material.getMaterialImage());
        return bo;
    }
}
