package com.windpower.controller;

import com.windpower.common.Result;
import com.windpower.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件控制器 - 处理文件上传
 */
@RestController
@RequestMapping("/api/file")
@RequiredArgsConstructor
public class FileController {

    /** 文件服务 */
    private final FileService fileService;

    /**
     * 上传文件（图片）
     * @param file 上传的文件
     * @return 文件访问URL路径
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        // 调用文件服务上传并返回URL
        String url = fileService.uploadFile(file);
        return Result.success(url);
    }
}
