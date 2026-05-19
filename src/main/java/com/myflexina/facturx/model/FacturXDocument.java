package com.myflexina.facturx.model;

import java.util.List;
import java.util.Map;

public record FacturXDocument(
        String xmlContent,
        String profile,
        Map<String, Object> metadata,
        List<Attachment> attachments
) {
}
