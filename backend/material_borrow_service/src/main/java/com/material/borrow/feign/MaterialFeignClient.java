package com.material.borrow.feign;

import com.material.common.bo.TeachingMaterialBO;
import com.material.common.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "material-service", fallbackFactory = MaterialFeignFallbackFactory.class)
public interface MaterialFeignClient {

    /**
     * 根据ID获取教材信息
     *
     * @param id 教材ID
     * @return 教材信息
     */
    @GetMapping("/material/get/{id}")
    R<TeachingMaterialBO> getMaterialById(@PathVariable("id") Integer id);

    /**
     * 扣减教材库存
     *
     * @param id 教材ID
     * @return 扣减结果
     */
    @PutMapping("/material/deductStock/{id}")
    R<Boolean> deductStock(@PathVariable("id") Integer id);

    /**
     * 库存补偿回滚接口
     *
     * @param id 教材ID
     * @return 回滚结果
     */
    @PutMapping("/material/rollbackStock/{id}")
    R<Boolean> rollbackStock(@PathVariable("id") Integer id);
}
