package com.material.borrow.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.material.borrow.feign.MaterialFeignClient;
import com.material.borrow.mapper.MaterialBorrowMapper;
import com.material.borrow.service.MaterialBorrowService;
import com.material.common.dto.BorrowCreateDTO;
import com.material.common.entity.MaterialBorrow;
import com.material.common.entity.TeachingMaterial;
import com.material.common.exception.BusinessException;
import com.material.common.result.R;
import com.material.common.vo.BorrowDetailVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialBorrowServiceImpl extends ServiceImpl<MaterialBorrowMapper, MaterialBorrow>
        implements MaterialBorrowService {

    private final MaterialFeignClient materialFeignClient;

    @Override
    @Transactional
    public String createBorrow(BorrowCreateDTO dto) {
        // 参数非空校验
        if (dto == null) {
            throw new BusinessException("借阅请求参数不能为空");
        }
        if (dto.getMaterialId() == null) {
            throw new BusinessException("资料ID不能为空");
        }
        if (dto.getBorrower() == null || dto.getBorrower().trim().isEmpty()) {
            throw new BusinessException("借阅人不能为空");
        }
        
        // 1. 远程调用material_service校验库存并扣减
        R<Boolean> deductResult = materialFeignClient.deductStock(dto.getMaterialId());
        if (deductResult.getCode() != 200 || !Boolean.TRUE.equals(deductResult.getData())) {
            throw new BusinessException("库存不足或扣减失败，无法借阅");
        }

        // 2. 插入借阅记录，失败时补偿回滚库存
        try {
            MaterialBorrow borrow = new MaterialBorrow();
            borrow.setMaterialId(dto.getMaterialId());
            borrow.setBorrower(dto.getBorrower());
            borrow.setBorrowDate(LocalDate.now());
            save(borrow);

            log.info("创建借阅记录成功: borrowId={}, materialId={}, borrower={}",
                    borrow.getId(), dto.getMaterialId(), dto.getBorrower());
            return "创建成功";
        } catch (Exception e) {
            // 补偿机制：借阅记录插入失败，回滚已扣减的库存
            log.error("借阅记录插入失败，触发库存补偿回滚: materialId={}", dto.getMaterialId(), e);
            try {
                R<Boolean> rollbackResult = materialFeignClient.rollbackStock(dto.getMaterialId());
                if (rollbackResult.getCode() == 200 && Boolean.TRUE.equals(rollbackResult.getData())) {
                    log.info("库存补偿回滚成功: materialId={}", dto.getMaterialId());
                } else {
                    log.error("库存补偿回滚失败: materialId={}", dto.getMaterialId());
                }
            } catch (Exception ex) {
                log.error("库存补偿回滚调用异常: materialId={}", dto.getMaterialId(), ex);
            }
            throw new BusinessException("创建借阅记录失败，库存已回滚");
        }
    }

    @Override
    public BorrowDetailVO getBorrowDetail(Integer id) {
        MaterialBorrow borrow = getById(id);
        if (borrow == null) {
            throw new BusinessException("借阅记录不存在，id=" + id);
        }

        // 远程调用获取资料信息
        R<TeachingMaterial> materialResult = materialFeignClient.getMaterialById(borrow.getMaterialId());
        if (materialResult.getCode() != 200 || materialResult.getData() == null) {
            throw new BusinessException("获取资料信息失败");
        }

        TeachingMaterial material = materialResult.getData();
        BorrowDetailVO vo = new BorrowDetailVO();
        vo.setBorrowId(borrow.getId());
        vo.setMaterialName(material.getMaterialName());
        vo.setBorrower(borrow.getBorrower());
        vo.setStockCount(material.getStockCount());
        vo.setBorrowDate(borrow.getBorrowDate());
        // 后端直接生成格式化字符串
        vo.buildFormatted();
        return vo;
    }

    @Override
    public List<BorrowDetailVO> listAll() {
        List<MaterialBorrow> borrows = list();
        List<BorrowDetailVO> result = new ArrayList<>();
        for (MaterialBorrow borrow : borrows) {
            try {
                R<TeachingMaterial> materialResult = materialFeignClient.getMaterialById(borrow.getMaterialId());
                BorrowDetailVO vo = new BorrowDetailVO();
                vo.setBorrowId(borrow.getId());
                vo.setBorrower(borrow.getBorrower());
                vo.setBorrowDate(borrow.getBorrowDate());
                if (materialResult.getCode() == 200 && materialResult.getData() != null) {
                    vo.setMaterialName(materialResult.getData().getMaterialName());
                    vo.setStockCount(materialResult.getData().getStockCount());
                } else {
                    vo.setMaterialName("未知资料");
                    vo.setStockCount(0);
                }
                // 后端直接生成格式化字符串
                vo.buildFormatted();
                result.add(vo);
            } catch (Exception e) {
                log.error("获取资料信息失败, borrowId={}", borrow.getId(), e);
            }
        }
        return result;
    }
}
