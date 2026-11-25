package com.windpower.service;

import com.windpower.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件服务 - 处理文件上传
 */
@Service
public class FileService {

    /** 文件上传存储路径 */
    @Value("${file.upload-path}")
    private String uploadPath;

    /** 允许上传的图片类型 */
    private static final List<String> ALLOWED_TYPES = Arrays.asList("jpg", "jpeg", "png");

    /**
     * 上传文件：校验文件类型，生成唯一文件名，保存到指定目录
     * @param file 上传的文件
     * @return 文件的相对访问URL路径
     */
    public String uploadFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        // 获取原始文件名和后缀
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            throw new BusinessException("文件名不能为空");
        }

        // 提取文件后缀并转小写
        String extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();

        // 验证文件类型是否合法
        if (!ALLOWED_TYPES.contains(extension)) {
            throw new BusinessException("仅支持上传 jpg、jpeg、png 格式的图片");
        }

        // 生成唯一文件名(UUID + 原后缀)，避免文件名冲突
        String newFilename = UUID.randomUUID().toString().replace("-", "") + "." + extension;

        // 确保上传目录存在
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 保存文件到磁盘
        try {
            File destFile = new File(uploadPath + newFilename);
            file.transferTo(destFile);
        } catch (IOException e) {
            throw new BusinessException("文件上传失败：" + e.getMessage());
        }

        // 返回相对URL路径，供前端访问
        return "/uploads/" + newFilename;
    }
}
