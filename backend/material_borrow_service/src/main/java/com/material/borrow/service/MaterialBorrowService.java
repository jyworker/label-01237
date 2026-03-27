package com.material.borrow.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.material.common.dto.BorrowCreateDTO;
import com.material.common.entity.MaterialBorrow;
import com.material.common.vo.BorrowDetailVO;

import java.util.List;

public interface MaterialBorrowService extends IService<MaterialBorrow> {

    String createBorrow(BorrowCreateDTO dto);

    BorrowDetailVO getBorrowDetail(Integer id);

    List<BorrowDetailVO> listAll();
}
