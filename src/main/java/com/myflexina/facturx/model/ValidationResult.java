package com.myflexina.facturx.model;

import java.util.List;

public record ValidationResult(
        boolean valid,
        List<String> errors,
        List<String> warnings,
        String profile
) {
}
