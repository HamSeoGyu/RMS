package com.robot4.rms.file.controller;

import com.robot4.rms.file.service.StoredFileService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/manual-files")
public class ManualFileController {

    private final StoredFileService storedFileService;

    public ManualFileController(StoredFileService storedFileService) {
        this.storedFileService = storedFileService;
    }

    /**
     * 메뉴얼 파일 다운로드
     *
     * 예)
     * GET /api/manual-files/download/1
     */
    @GetMapping("/download/{manualFileId}")
    public ResponseEntity<Resource> downloadManualFile(
            @PathVariable Long manualFileId
    ) {
        StoredFileService.DownloadFile downloadFile =
                storedFileService.getManualFile(manualFileId);

        String encodedFileName = URLEncoder.encode(
                downloadFile.originalFileName(),
                StandardCharsets.UTF_8
        ).replaceAll("\\+", "%20");

        ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(downloadFile.mimeType()))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename*=UTF-8''" + encodedFileName
                );

        if (downloadFile.fileSizeBytes() != null) {
            responseBuilder.contentLength(downloadFile.fileSizeBytes());
        }

        return responseBuilder.body(downloadFile.resource());
    }
}