package com.myflexina.facturx;

import com.myflexina.facturx.model.Attachment;
import com.myflexina.facturx.model.FacturXDocument;
import com.myflexina.facturx.model.ValidationResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ModelTest {

    @Test
    void attachment_validConstructor() {
        byte[] data = new byte[]{1, 2, 3};
        Attachment a = new Attachment("test.pdf", "application/pdf", data);
        assertEquals("test.pdf", a.filename());
        assertEquals("application/pdf", a.contentType());
        assertArrayEquals(data, a.data());
    }

    @Test
    void attachment_nullContentDefaults() {
        Attachment a = new Attachment("test.xml", null, new byte[0]);
        assertEquals("test.xml", a.filename());
        assertEquals("application/octet-stream", a.contentType());
        assertEquals(0, a.data().length);
    }

    @Test
    void attachment_nullDataDefaults() {
        Attachment a = new Attachment("file.xml", "application/xml", null);
        assertArrayEquals(new byte[0], a.data());
    }

    @Test
    void attachment_nullFilenameThrows() {
        assertThrows(NullPointerException.class, () -> new Attachment(null, "text", new byte[0]));
    }

    @Test
    void validationResult_validResult() {
        ValidationResult r = new ValidationResult(true, List.of(), List.of(), "EN 16931");
        assertTrue(r.valid());
        assertTrue(r.errors().isEmpty());
        assertTrue(r.warnings().isEmpty());
        assertEquals("EN 16931", r.profile());
    }

    @Test
    void validationResult_invalidResultWithErrors() {
        List<String> errors = List.of("Error 1", "Error 2");
        ValidationResult r = new ValidationResult(false, errors, List.of(), null);
        assertFalse(r.valid());
        assertEquals(2, r.errors().size());
        assertEquals("Error 1", r.errors().getFirst());
    }

    @Test
    void validationResult_withWarnings() {
        List<String> warnings = List.of("Warning 1");
        ValidationResult r = new ValidationResult(true, List.of(), warnings, "Basic");
        assertEquals("Basic", r.profile());
        assertEquals(1, r.warnings().size());
    }

    @Test
    void facturXDocument_withContent() {
        String xml = "<invoice></invoice>";
        Map<String, Object> meta = Map.of("pages", 3, "author", "Test");
        FacturXDocument doc = new FacturXDocument(xml, "EN 16931", meta, List.of());

        assertEquals(xml, doc.xmlContent());
        assertEquals("EN 16931", doc.profile());
        assertEquals(3, doc.metadata().get("pages"));
        assertTrue(doc.attachments().isEmpty());
    }

    @Test
    void facturXDocument_withAttachments() {
        Attachment att = new Attachment("factur-x.xml", "application/xml", new byte[]{1});
        FacturXDocument doc = new FacturXDocument("", "Minimum", Map.of(), List.of(att));
        assertEquals(1, doc.attachments().size());
        assertEquals("factur-x.xml", doc.attachments().get(0).filename());
    }
}
