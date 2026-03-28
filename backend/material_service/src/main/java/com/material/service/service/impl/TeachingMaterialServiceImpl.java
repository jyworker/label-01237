package com.material.service.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.material.common.bo.TeachingMaterialBO;
import com.material.common.dto.MaterialAddDTO;
import com.material.common.dto.MaterialUpdateDTO;
import com.material.common.entity.TeachingMaterial;
import com.material.common.exception.BusinessException;
import com.material.service.mapper.TeachingMaterialMapper;
import com.material.service.service.TeachingMaterialService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeachingMaterialServiceImpl extends ServiceImpl<TeachingMaterialMapper, TeachingMaterial>
        implements TeachingMaterialService {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String REDIS_KEY_PREFIX = "material:";

    @Override
    @Transactional
    public TeachingMaterialBO addMaterial(MaterialAddDTO dto) {
        TeachingMaterial material = new TeachingMaterial();
        material.setMaterialName(dto.getMaterialName());
        material.setMaterialSubject(dto.getMaterialSubject());
        material.setStockCount(dto.getStockCount());
        material.setMaterialImage(dto.getMaterialImage());
        save(material);
        log.info("新增教辅资料: id={}, name={}", material.getId(), material.getMaterialName());
        syncToRedis(material);
        return toBO(material);
    }

    @Override
    @Transactional
    public void deleteMaterial(Integer id) {
        TeachingMaterial material = getById(id);
        if (material == null) {
            throw new BusinessException("资料不存在，id=" + id);
        }
        removeById(id);
        log.info("删除教辅资料: id={}, name={}", id, material.getMaterialName());
        // 按题干要求：删除时将资料信息格式化后写入 Redis，而非直接删除键
        String formatted = String.format("已删除资料 -> id: %d, 名称: %s, 科目: %s, 库存: %d",
                material.getId(), material.getMaterialName(), material.getMaterialSubject(), material.getStockCount());
        redisTemplate.opsForValue().set(REDIS_KEY_PREFIX + id, formatted);
        log.info("Redis已写入格式化删除记录: key={}, value={}", REDIS_KEY_PREFIX + id, formatted);
    }

    @Override
    @Transactional
    public TeachingMaterialBO updateMaterial(MaterialUpdateDTO dto) {
        TeachingMaterial material = getById(dto.getId());
        if (material == null) {
            throw new BusinessException("资料不存在，id=" + dto.getId());
        }
        if (dto.getMaterialName() != null) {
            material.setMaterialName(dto.getMaterialName());
        }
        if (dto.getMaterialSubject() != null) {
            material.setMaterialSubject(dto.getMaterialSubject());
        }
        if (dto.getStockCount() != null) {
            material.setStockCount(dto.getStockCount());
        }
        updateById(material);
        log.info("修改教辅资料: id={}, name={}", material.getId(), material.getMaterialName());
        syncToRedis(material);
        return toBO(material);
    }

    @Override
    public TeachingMaterialBO getMaterialById(Integer id) {
        TeachingMaterial material = getById(id);
        if (material == null) {
            throw new BusinessException("资料不存在，id=" + id);
        }
        return toBO(material);
    }

    @Override
    public List<TeachingMaterialBO> listAll() {
        return list().stream()
                .map(this::toBO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean deductStock(Integer id) {
        TeachingMaterial material = getById(id);
        if (material == null) {
            throw new BusinessException("资料不存在，id=" + id);
        }
        if (material.getStockCount() <= 0) {
            return false;
        }
        material.setStockCount(material.getStockCount() - 1);
        updateById(material);
        log.info("库存扣减: id={}, 剩余库存={}", id, material.getStockCount());
        syncToRedis(material);
        return true;
    }

    @Override
    @Transactional
    public boolean rollbackStock(Integer id) {
        TeachingMaterial material = getById(id);
        if (material == null) {
            throw new BusinessException("资料不存在，id=" + id);
        }
        material.setStockCount(material.getStockCount() + 1);
        updateById(material);
        log.info("库存补偿回滚: id={}, 恢复后库存={}", id, material.getStockCount());
        syncToRedis(material);
        return true;
    }

    private void syncToRedis(TeachingMaterial material) {
        try {
            String json = objectMapper.writeValueAsString(material);
            redisTemplate.opsForValue().set(REDIS_KEY_PREFIX + material.getId(), json);
            log.info("Redis缓存已同步: key={}, value={}", REDIS_KEY_PREFIX + material.getId(), json);
        } catch (JsonProcessingException e) {
            log.error("序列化教辅资料失败", e);
        }
    }

    private TeachingMaterialBO toBO(TeachingMaterial material) {
        TeachingMaterialBO bo = new TeachingMaterialBO();
        bo.setId(material.getId());
        bo.setMaterialName(material.getMaterialName());
        bo.setMaterialSubject(material.getMaterialSubject());
        bo.setStockCount(material.getStockCount());
        bo.setMaterialImage(material.getMaterialImage());
        return bo;
    }
}
