package com.material.borrow.feign;

import com.material.common.entity.TeachingMaterial;
import com.material.common.result.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MaterialFeignFallbackFactory implements FallbackFactory<MaterialFeignClient> {

    @Override
    public MaterialFeignClient create(Throwable cause) {
        log.error("调用material-service失败: {}", cause.getMessage());
        return new MaterialFeignClient() {
            @Override
            public R<TeachingMaterial> getMaterialById(Integer id) {
                return R.fail("获取资料信息失败（服务降级）");
            }

            @Override
            public R<Boolean> deductStock(Integer id) {
                return R.fail("库存扣减失败（服务降级）");
            }

            @Override
            public R<Boolean> rollbackStock(Integer id) {
                return R.fail("库存回滚失败（服务降级）");
            }
        };
    }
}
