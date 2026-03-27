package com.material.borrow.controller;

import com.material.borrow.service.MaterialBorrowService;
import com.material.common.dto.BorrowCreateDTO;
import com.material.common.result.R;
import com.material.common.vo.BorrowDetailVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/borrow")
@RequiredArgsConstructor
public class BorrowController {

    private final MaterialBorrowService materialBorrowService;

    @PostMapping("/create")
    public R<String> create(@Valid @RequestBody BorrowCreateDTO dto) {
        log.info("创建借阅记录请求: {}", dto);
        String result = materialBorrowService.createBorrow(dto);
        return R.ok(result);
    }

    @GetMapping("/detail/{id}")
    public R<String> detail(@PathVariable("id") Integer id) {
        BorrowDetailVO detail = materialBorrowService.getBorrowDetail(id);
        String formatted = detail.toFormatString();
        log.info("查询借阅详情: {}", formatted);
        return R.ok(formatted);
    }

    @GetMapping("/list")
    public R<List<BorrowDetailVO>> list() {
        List<BorrowDetailVO> list = materialBorrowService.listAll();
        return R.ok(list);
    }
}
