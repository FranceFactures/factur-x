package com.myflexina.facturx.model;

import java.util.List;
import java.util.Objects;

public record Attachment(
        String filename,
        String contentType,
        byte[] data
) {
    public Attachment(String filename, String contentType, byte[] data) {
        Objects.requireNonNull(filename);
        this.filename = filename;
        this.contentType = contentType != null ? contentType : "application/octet-stream";
        this.data = data != null ? data : new byte[0];
    }
}
