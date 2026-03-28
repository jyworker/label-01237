package com.material.service.controller;

import com.material.common.bo.TeachingMaterialBO;
import com.material.common.dto.MaterialAddDTO;
import com.material.common.dto.MaterialUpdateDTO;
import com.material.common.result.R;
import com.material.service.service.TeachingMaterialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/material")
@RequiredArgsConstructor
public class MaterialController {

    private final TeachingMaterialService teachingMaterialService;

    /**
     * 新增教辅资料
     *
     * @param dto 新增教辅资料DTO
     * @return 新增的教辅资料信息
     */
    @PostMapping("/add")
    public R<TeachingMaterialBO> add(@Valid @RequestBody MaterialAddDTO dto) {
        log.info("新增教辅资料请求: {}", dto);
        TeachingMaterialBO materialBO = teachingMaterialService.addMaterial(dto);
        return R.ok("新增成功", materialBO);
    }

    /**
     * 删除教辅资料
     *
     * @param id 教辅资料ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public R<Void> delete(@PathVariable("id") Integer id) {
        log.info("删除教辅资料请求: id={}", id);
        teachingMaterialService.deleteMaterial(id);
        return R.ok("删除成功", null);
    }

    /**
     * 修改教辅资料
     *
     * @param dto 修改教辅资料DTO
     * @return 修改后的教辅资料信息
     */
    @PutMapping("/update")
    public R<TeachingMaterialBO> update(@Valid @RequestBody MaterialUpdateDTO dto) {
        log.info("修改教辅资料请求: {}", dto);
        TeachingMaterialBO materialBO = teachingMaterialService.updateMaterial(dto);
        return R.ok("修改成功", materialBO);
    }

    /**
     * 根据ID获取教辅资料信息
     *
     * @param id 教辅资料ID
     * @return 教辅资料信息
     */
    @GetMapping("/get/{id}")
    public R<TeachingMaterialBO> getById(@PathVariable("id") Integer id) {
        TeachingMaterialBO materialBO = teachingMaterialService.getMaterialById(id);
        return R.ok(materialBO);
    }

    /**
     * 获取所有教辅资料列表
     *
     * @return 教辅资料列表
     */
    @GetMapping("/list")
    public R<List<TeachingMaterialBO>> list() {
        List<TeachingMaterialBO> materialBOS = teachingMaterialService.listAll();
        return R.ok(materialBOS);
    }

    /**
     * 内部接口：扣减库存（供借阅服务调用）
     *
     * @param id 教辅资料ID
     * @return 扣减结果
     */
    @PutMapping("/deductStock/{id}")
    public R<Boolean> deductStock(@PathVariable("id") Integer id) {
        log.info("扣减库存请求: id={}", id);
        boolean result = teachingMaterialService.deductStock(id);
        return R.ok(result);
    }

    /**
     * 内部接口：库存补偿回滚（供借阅服务补偿调用）
     *
     * @param id 教辅资料ID
     * @return 回滚结果
     */
    @PutMapping("/rollbackStock/{id}")
    public R<Boolean> rollbackStock(@PathVariable("id") Integer id) {
        log.info("库存补偿回滚请求: id={}", id);
        boolean result = teachingMaterialService.rollbackStock(id);
        return R.ok(result);
    }
}
