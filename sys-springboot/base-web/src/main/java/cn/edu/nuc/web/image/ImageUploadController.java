package cn.edu.nuc.web.image;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class ImageUploadController {

    @Value("${web.uploadpath}")
    private String webUploadpath;

    @RequestMapping("/uploadImage")
    public ResultVo uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            // 取原文件扩展名，如 .png
            String fileName = file.getOriginalFilename();
            String fileExtensionName = fileName.substring(fileName.lastIndexOf("."));
            // UUID 重命名，避免重名覆盖
            String newName = UUID.randomUUID().toString() + fileExtensionName;
            File fileDir = new File(webUploadpath);
            if (!fileDir.exists()) {
                fileDir.mkdirs();
                fileDir.setWritable(true);
            }
            File targetFile = new File(webUploadpath, newName);
            file.transferTo(targetFile);
            // 返回访问地址 /images/xxx.png
            return ResultUtils.success("上传成功", "/images/" + newName);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultUtils.error("上传失败");
        }
    }
}