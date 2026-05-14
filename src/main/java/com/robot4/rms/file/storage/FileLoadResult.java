package com.robot4.rms.file.storage;

import org.springframework.core.io.Resource;

public record FileLoadResult(
        Resource resource,
        String mimeType
) {
}