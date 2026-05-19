package com.myflexina.facturx;

import com.myflexina.facturx.model.Attachment;
import com.myflexina.facturx.model.FacturXDocument;
import com.myflexina.facturx.model.ValidationResult;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentNameDictionary;
import org.apache.pdfbox.pdmodel.PDEmbeddedFilesNameTreeNode;
import org.apache.pdfbox.pdmodel.common.filespecification.PDComplexFileSpecification;
import org.apache.pdfbox.pdmodel.common.filespecification.PDEmbeddedFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FacturXProcessor {

    public ValidationResult validate(Path pdfFile) {
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        String profile = null;

        byte[] data;
        try {
            data = Files.readAllBytes(pdfFile);
        } catch (IOException e) {
            return new ValidationResult(false, List.of("Cannot read file: " + e.getMessage()), List.of(), null);
        }

        if (!isPdf(data)) {
            errors.add("Not a valid PDF file");
            return new ValidationResult(false, errors, warnings, null);
        }

        Optional<Attachment> xmlAtt = findFacturXAttachment(pdfFile);
        if (xmlAtt.isEmpty()) {
            errors.add("No Factur-X/ZUGFeRD XML attachment found in PDF");
            return new ValidationResult(false, errors, warnings, null);
        }

        String xmlContent = new String(xmlAtt.get().data(), StandardCharsets.UTF_8);
        profile = detectProfile(xmlContent);
        ValidationResult xmlCheck = validateXmlContent(xmlContent);
        if (!xmlCheck.valid()) {
            errors.addAll(xmlCheck.errors());
        }

        return new ValidationResult(errors.isEmpty(), errors, warnings, profile);
    }

    public FacturXDocument extractXml(Path pdfFile) {
        byte[] data;
        try {
            data = Files.readAllBytes(pdfFile);
        } catch (IOException e) {
            throw new FacturXException("Cannot read PDF", e);
        }
        if (!isPdf(data)) {
            throw new FacturXException("Not a valid PDF file");
        }

        Optional<Attachment> xmlAtt = findFacturXAttachment(pdfFile);
        if (xmlAtt.isEmpty()) {
            throw new FacturXException("No Factur-X XML attachment found in PDF");
        }

        String xmlContent = new String(xmlAtt.get().data(), StandardCharsets.UTF_8);
        String profile = detectProfile(xmlContent);

        return new FacturXDocument(xmlContent, profile, Map.of(), List.of());
    }

    public byte[] extractPdf(Path pdfFile) {
        byte[] data;
        try {
            data = Files.readAllBytes(pdfFile);
        } catch (IOException e) {
            throw new FacturXException("Cannot read PDF", e);
        }
        if (!isPdf(data)) {
            throw new FacturXException("Not a valid PDF file");
        }

        try (PDDocument pdf = Loader.loadPDF(pdfFile.toFile())) {
            removeFacturXAttachment(pdf);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            pdf.save(baos);
            return baos.toByteArray();
        } catch (IOException e) {
            throw new FacturXException("Cannot extract clean PDF", e);
        }
    }

    public List<Attachment> extractAttachments(Path pdfFile) {
        byte[] data;
        try {
            data = Files.readAllBytes(pdfFile);
        } catch (IOException e) {
            throw new FacturXException("Cannot read PDF", e);
        }
        if (!isPdf(data)) {
            throw new FacturXException("Not a valid PDF file");
        }

        try (PDDocument pdf = Loader.loadPDF(pdfFile.toFile())) {
            return readAttachments(pdf);
        } catch (IOException e) {
            throw new FacturXException("Cannot read attachments", e);
        }
    }

    public void extractAll(Path pdfFile, Path outputDir) {
        List<Attachment> attachments = extractAttachments(pdfFile);
        if (!attachments.isEmpty()) {
            try {
                Files.createDirectories(outputDir);
                for (Attachment att : attachments) {
                    Files.write(outputDir.resolve(att.filename()), att.data());
                }
            } catch (IOException e) {
                throw new FacturXException("Cannot write attachments", e);
            }
        }
    }

    private Optional<Attachment> findFacturXAttachment(Path pdfFile) {
        try (PDDocument pdf = Loader.loadPDF(pdfFile.toFile())) {
            List<Attachment> all = readAttachments(pdf);
            for (Attachment att : all) {
                String fn = att.filename().toLowerCase();
                if (fn.contains("factur") || fn.contains("zugferd")) {
                    return Optional.of(att);
                }
            }
        } catch (IOException e) {
        }
        return Optional.empty();
    }

    private List<Attachment> readAttachments(PDDocument pdf) throws IOException {
        List<Attachment> list = new ArrayList<>();
        PDDocumentNameDictionary names = pdf.getDocumentCatalog().getNames();
        if (names == null) return list;

        PDEmbeddedFilesNameTreeNode files = names.getEmbeddedFiles();
        if (files == null) return list;

        for (var entry : files.getNames().entrySet()) {
            String filename = entry.getKey();
            PDComplexFileSpecification spec = entry.getValue();
            PDEmbeddedFile embedded = spec.getEmbeddedFile();
            if (embedded != null) {
                try (InputStream is = embedded.createInputStream(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    is.transferTo(baos);
                    String ct = embedded.getSubtype() != null ? embedded.getSubtype() : "application/octet-stream";
                    list.add(new Attachment(filename, ct, baos.toByteArray()));
                }
            }
        }
        return list;
    }

    private void removeFacturXAttachment(PDDocument pdf) throws IOException {
        PDDocumentNameDictionary names = pdf.getDocumentCatalog().getNames();
        if (names == null) return;

        PDEmbeddedFilesNameTreeNode files = names.getEmbeddedFiles();
        if (files == null) return;

        Map<String, PDComplexFileSpecification> kept = new java.util.HashMap<>();
        for (var entry : files.getNames().entrySet()) {
            String fn = entry.getKey().toLowerCase();
            if (!fn.contains("factur") && !fn.contains("zugferd")) {
                kept.put(entry.getKey(), entry.getValue());
            }
        }
        files.setNames(kept);
    }

    private static boolean isPdf(byte[] data) {
        if (data.length < 8) return false;
        return new String(data, 0, 8, StandardCharsets.US_ASCII).startsWith("%PDF-");
    }

    private ValidationResult validateXmlContent(String xml) {
        List<String> errors = new ArrayList<>();
        if (!xml.contains("CrossIndustryInvoice")) {
            errors.add("Missing CrossIndustryInvoice root element");
        }
        if (!xml.contains("ExchangedDocument")) {
            errors.add("Missing ExchangedDocument");
        }
        if (!xml.contains("SupplyChainTradeTransaction")) {
            errors.add("Missing SupplyChainTradeTransaction");
        }
        return new ValidationResult(errors.isEmpty(), errors, List.of(), null);
    }

    static String detectProfile(String xml) {
        if (xml == null || xml.isEmpty()) return "Unknown";

        String guidelineTag = "GuidelineSpecifiedDocumentContextParameter";
        int gIdx = xml.indexOf(guidelineTag);
        if (gIdx >= 0) {
            int idTag = xml.indexOf("ram:ID", gIdx);
            if (idTag >= 0) {
                int after = xml.indexOf(">", idTag);
                if (after >= 0) {
                    int close = xml.indexOf("</", after);
                    String val = close > 0 ? xml.substring(after + 1, close).trim() : xml.substring(after + 1).trim();
                    String profile = matchProfile(val);
                    if (profile != null) return profile;
                }
            }
        }

        for (int idx = xml.indexOf("ram:ID"); idx >= 0; idx = xml.indexOf("ram:ID", idx + 1)) {
            int after = xml.indexOf(">", idx);
            if (after >= 0) {
                int close = xml.indexOf("</", after);
                String val = close > 0 ? xml.substring(after + 1, close).trim() : xml.substring(after + 1).trim();
                String profile = matchProfile(val);
                if (profile != null) return profile;
            }
        }

        return "Unknown";
    }

    private static String matchProfile(String urn) {
        if (urn.contains("factur-x.eu:1p08")) return "Factur-X 1.08 (EN 16931)";
        if (urn.contains("en16931")) return "EN 16931";
        if (urn.contains("minimum")) return "Minimum";
        if (urn.contains("basicwl")) return "Basic WL";
        if (urn.contains("basic")) return "Basic";
        if (urn.contains("xrechnung")) return "XRechnung";
        if (urn.contains("zugferd")) return "ZUGFeRD";
        return null;
    }
}
