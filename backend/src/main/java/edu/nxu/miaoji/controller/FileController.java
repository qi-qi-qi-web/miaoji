package edu.nxu.miaoji.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import edu.nxu.miaoji.common.Result;
import edu.nxu.miaoji.dto.ImageUploadResponse;
import edu.nxu.miaoji.service.FileStorageService;

/** API-09：唯一文件写入入口，只接收登录用户上传的图片。 */
@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileStorageService fileStorageService;

    public FileController(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
    }

    @PostMapping(value = "/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<ImageUploadResponse> upload(@RequestParam("file") MultipartFile file) {
        return Result.ok(new ImageUploadResponse(fileStorageService.storeImage(file)));
    }
}
