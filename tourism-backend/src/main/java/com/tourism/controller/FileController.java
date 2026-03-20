package com.tourism.controller;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.tourism.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@RestController
@RequestMapping("/file")
@CrossOrigin
public class FileController {

    // 读取 application.yml 里的配置: E:/Projects/ChinaTourism/uploads/
    @Value("${file.upload-path}")
    private String uploadPath;

    @PostMapping("/upload")
    public Result<String> upload(MultipartFile file) throws IOException {
        // 1. 获取原始文件名
        String originalFilename = file.getOriginalFilename();
        // 2. 生成一个唯一的新文件名 (防止重名覆盖)
        // 例如: 123456789.jpg
        String flag = IdUtil.fastSimpleUUID();
        String rootFilePath = uploadPath + flag + "_" + originalFilename;

        // 3. 把文件写入硬盘
        FileUtil.writeBytes(file.getBytes(), rootFilePath);

        // 4. 返回可访问的 URL 路径 (前端用这个路径显示图片)
        // 注意：这里返回的是相对路径，后面我们需要配置资源映射
        return Result.success("/files/" + flag + "_" + originalFilename);
    }
}