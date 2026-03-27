package com.material.service.controller;

import com.material.common.result.R;
import com.material.service.service.MinioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class UploadController {

    private final MinioService minioService;

    @PostMapping("/image")
    public R<String> uploadImage(@RequestParam("file") MultipartFile file) {
        log.info("上传图片请求: fileName={}, size={}", file.getOriginalFilename(), file.getSize());
        String url = minioService.uploadFile(file);
        return R.ok("上传成功", url);
    }
}
