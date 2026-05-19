package com.myflexina.facturx;

import com.myflexina.facturx.model.FacturXDocument;
import com.myflexina.facturx.model.ValidationResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FacturXProcessorTest {

    @TempDir
    Path tempDir;

    @Test
    void processorCanBeInstantiated() {
        FacturXProcessor p = new FacturXProcessor();
        assertNotNull(p);
    }

    @Test
    void validateWithNonPdfFileReturnsInvalid() {
        FacturXProcessor p = new FacturXProcessor();
        Path dummy = tempDir.resolve("not-a-pdf.txt");
        try {
            Files.write(dummy, "just text".getBytes());
        } catch (IOException e) {
            fail("Could not write temp file");
        }

        ValidationResult r = p.validate(dummy);
        assertNotNull(r);
        assertFalse(r.valid());
        assertFalse(r.errors().isEmpty());
    }

    @Test
    void extractXmlWithNonPdfFileThrows() {
        FacturXProcessor p = new FacturXProcessor();
        Path dummy = tempDir.resolve("not-a-pdf.txt");
        try {
            Files.write(dummy, "just text".getBytes());
        } catch (IOException e) {
            fail("Could not write temp file");
        }

        assertThrows(FacturXException.class, () -> p.extractXml(dummy));
    }

    @Test
    void extractPdfWithNonPdfFileThrows() {
        FacturXProcessor p = new FacturXProcessor();
        Path dummy = tempDir.resolve("not-a-pdf.txt");
        try {
            Files.write(dummy, "just text".getBytes());
        } catch (IOException e) {
            fail("Could not write temp file");
        }

        assertThrows(FacturXException.class, () -> p.extractPdf(dummy));
    }

    @Test
    void extractAttachmentsWithNonPdfFileThrows() {
        FacturXProcessor p = new FacturXProcessor();
        Path dummy = tempDir.resolve("not-a-pdf.txt");
        try {
            Files.write(dummy, "just text".getBytes());
        } catch (IOException e) {
            fail("Could not write temp file");
        }

        assertThrows(FacturXException.class, () -> p.extractAttachments(dummy));
    }

    @Test
    void extractAllWithNonPdfFileThrows() {
        FacturXProcessor p = new FacturXProcessor();
        Path dummy = tempDir.resolve("not-a-pdf.txt");
        Path outDir = tempDir.resolve("out");
        try {
            Files.write(dummy, "just text".getBytes());
        } catch (IOException e) {
            fail("Could not write temp file");
        }

        assertThrows(FacturXException.class, () -> p.extractAll(dummy, outDir));
    }

    @Test
    void validationResultRecordFields() {
        ValidationResult r = new ValidationResult(true, List.of(), List.of(), "EN 16931");
        assertTrue(r.valid());
        assertTrue(r.errors().isEmpty());
        assertTrue(r.warnings().isEmpty());
        assertEquals("EN 16931", r.profile());
    }

    @Test
    void facturXDocumentRecordFields() {
        FacturXDocument doc = new FacturXDocument("<test/>", "Basic", java.util.Map.of("pages", 1), List.of());
        assertEquals("<test/>", doc.xmlContent());
        assertEquals("Basic", doc.profile());
        assertEquals(1, doc.metadata().get("pages"));
        assertTrue(doc.attachments().isEmpty());
    }
}
