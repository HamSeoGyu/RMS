package com.robot4.rms.file.controller;

import com.robot4.rms.file.dto.ManualFileCommandResponse;
import com.robot4.rms.file.dto.ManualFileResponse;
import com.robot4.rms.file.dto.ManualFileUpdateRequest;
import com.robot4.rms.file.service.StoredFileService;
import com.robot4.rms.global.response.ApiResponse;
import com.robot4.rms.global.response.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.springframework.security.access.prepost.PreAuthorize;

import static com.robot4.rms.global.security.RoleExpressions.ADMIN_OR_MANAGEMENT;
import org.springframework.http.HttpStatus;
@RestController
@RequestMapping("/api/manual-files")
@RequiredArgsConstructor
public class ManualFileController {

    private final StoredFileService storedFileService;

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

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ManualFileCommandResponse>> uploadManualFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String activeYn
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(storedFileService.uploadManualFile(file, activeYn)));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @PatchMapping("/{manualFileId}")
    public ApiResponse<ManualFileCommandResponse> updateManualFile(
            @PathVariable Long manualFileId,
            @Valid @RequestBody ManualFileUpdateRequest request
    ) {
        return ApiResponse.ok(storedFileService.updateManualFile(manualFileId, request));
    }

    @PreAuthorize(ADMIN_OR_MANAGEMENT)
    @DeleteMapping("/{manualFileId}")
    public ApiResponse<Void> deleteManualFile(
            @PathVariable Long manualFileId
    ) {
        storedFileService.deleteManualFile(manualFileId);
        return ApiResponse.ok();
    }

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