package com.sky.controller.user;

import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 本地文件上传（处方图片）
 * 生产环境应换成 OSS，这里为了不依赖云服务，直接落盘到本地目录
 */
@RestController("userUploadController")
@RequestMapping("/user/upload")
@Slf4j
@Api(tags = "C端-文件上传")
public class UploadController {

    @Value("${sky.upload.dir:D:/javachangqiong/yaodian/backend/uploads}")
    private String uploadDir;

    @PostMapping
    @ApiOperation("上传图片，返回可访问的相对路径")
    public Result<String> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return Result.error("文件为空");
        }

        String original = file.getOriginalFilename();
        String ext = ".jpg";
        if (original != null && original.lastIndexOf('.') > 0) {
            ext = original.substring(original.lastIndexOf('.')).toLowerCase();
        }
        if (!".jpg".equals(ext) && !".jpeg".equals(ext) && !".png".equals(ext) && !".webp".equals(ext)) {
            return Result.error("只支持 jpg / png / webp 图片");
        }

        File dir = new File(uploadDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("上传目录创建失败：" + uploadDir);
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        file.transferTo(new File(dir, fileName));

        String url = "/uploads/" + fileName;
        log.info("图片上传成功：{}", url);
        return Result.success(url);
    }
}
