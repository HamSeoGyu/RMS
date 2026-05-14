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
import com.robot4.rms.file.dto.ManualFileCommandResponse;
import com.robot4.rms.file.dto.ManualFileResponse;
import com.robot4.rms.file.dto.ManualFileUpdateRequest;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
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

    @GetMapping("/list")
    public ApiResponse<PageResponse<ManualFileResponse>> searchManualFiles(
            @RequestParam(required = false) String activeYn,
            @RequestParam(required = false) String searchKeyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        Page<ManualFileResponse> page =
                storedFileService.searchManualFiles(activeYn, searchKeyword, pageable);

        return ApiResponse.ok(PageResponse.from(page));
    }

    @GetMapping("/detail/{manualFileId}")
    public ApiResponse<ManualFileResponse> getManualFileDetail(
            @PathVariable Long manualFileId
    ) {
        return ApiResponse.ok(storedFileService.getManualFileDetail(manualFileId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<ManualFileCommandResponse> uploadManualFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String activeYn
    ) {
        return ApiResponse.ok(storedFileService.uploadManualFile(file, activeYn));
    }

    @PatchMapping("/{manualFileId}")
    public ApiResponse<ManualFileCommandResponse> updateManualFile(
            @PathVariable Long manualFileId,
            @Valid @RequestBody ManualFileUpdateRequest request
    ) {
        return ApiResponse.ok(storedFileService.updateManualFile(manualFileId, request));
    }

    @DeleteMapping("/{manualFileId}")
    public ApiResponse<Void> deleteManualFile(
            @PathVariable Long manualFileId
    ) {
        storedFileService.deleteManualFile(manualFileId);
        return ApiResponse.ok();
    }
}