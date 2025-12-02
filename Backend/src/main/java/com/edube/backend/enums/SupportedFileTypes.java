package com.edube.backend.enums;

import java.util.Arrays;
import java.util.List;

public enum SupportedFileTypes {
    IMAGE(Arrays.asList("webp", "jpeg", "png", "jpg", "svg")),
    VIDEO(Arrays.asList("mp4", "mov", "avi", "wmv", "flv", "mkv", "webm", "mpeg", "mpg")),
    DOCUMENT(Arrays.asList("pdf", "doc", "docx", "ppt", "pptx", "xls", "xlsx", "txt"))
    ;

    private final List<String> fileTypes;

    SupportedFileTypes(List<String> list) {
        this.fileTypes = list;
    }
    public List<String> getFileTypes() {
        return fileTypes;
    }
}
