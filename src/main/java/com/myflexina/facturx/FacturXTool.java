package com.myflexina.facturx;

import com.myflexina.facturx.model.Attachment;
import com.myflexina.facturx.model.FacturXDocument;
import com.myflexina.facturx.model.ValidationResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FacturXTool {

    private static final String USAGE = """
            Factur-X Tool — Validate, extract XML, PDF, and attachments from Factur-X invoices.
            Sponsored by France-Factures (https://www.france-factures.fr) and MyFlexina (https://www.myflexina.com/fr-fr).

            Usage: factur-x-tool <command> <file.pdf> [options]

            Commands:
              validate <file.pdf>               Validate a Factur-X PDF
              extract-xml <file.pdf> [out.xml]  Extract the embedded factur-x.xml
              extract-pdf <file.pdf> [out.pdf]  Extract the clean PDF (without XML attachment)
              extract-attachments <file.pdf> dir/  Extract all attachments to a directory

              --help, -h                         Show this message
            """;

    public static void main(String[] args) {
        if (args.length == 0 || "--help".equals(args[0]) || "-h".equals(args[0])) {
            System.out.println(USAGE);
            return;
        }

        String command = args[0];
        if (args.length < 2) {
            System.err.println("Error: missing PDF file argument.");
            System.err.println(USAGE);
            System.exit(2);
        }

        Path pdfPath = Path.of(args[1]);
        FacturXProcessor processor = new FacturXProcessor();

        try {
            switch (command) {
                case "validate" -> handleValidate(processor, pdfPath);
                case "extract-xml" -> handleExtractXml(processor, pdfPath, args);
                case "extract-pdf" -> handleExtractPdf(processor, pdfPath, args);
                case "extract-attachments" -> handleExtractAttachments(processor, pdfPath, args);
                default -> {
                    System.err.println("Unknown command: " + command);
                    System.err.println(USAGE);
                    System.exit(2);
                }
            }
        } catch (FacturXException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        }
    }

    private static void handleValidate(FacturXProcessor p, Path pdf) {
        ValidationResult result = p.validate(pdf);
        System.out.println("Valid: " + result.valid());
        if (result.profile() != null) {
            System.out.println("Profile: " + result.profile());
        }
        if (!result.errors().isEmpty()) {
            System.out.println("Errors:");
            for (String err : result.errors()) {
                System.out.println("  - " + err);
            }
        }
        if (!result.warnings().isEmpty()) {
            System.out.println("Warnings:");
            for (String w : result.warnings()) {
                System.out.println("  - " + w);
            }
        }
        System.exit(result.valid() ? 0 : 1);
    }

    private static void handleExtractXml(FacturXProcessor p, Path pdf, String[] args) {
        FacturXDocument doc = p.extractXml(pdf);
        String profile = doc.profile() != null ? doc.profile() : "Unknown";
        System.out.println("Profile: " + profile);

        if (args.length >= 3) {
            try {
                Path out = Path.of(args[2]);
                Files.write(out, doc.xmlContent().getBytes());
                System.out.println("Written to: " + out);
            } catch (IOException e) {
                System.err.println("Error writing output: " + e.getMessage());
                System.exit(2);
            }
        } else {
            System.out.println(doc.xmlContent());
        }
    }

    private static void handleExtractPdf(FacturXProcessor p, Path pdf, String[] args) {
        byte[] pdfBytes = p.extractPdf(pdf);

        if (args.length >= 3) {
            try {
                Path out = Path.of(args[2]);
                Files.write(out, pdfBytes);
                System.out.println("Written to: " + out);
            } catch (IOException e) {
                System.err.println("Error writing output: " + e.getMessage());
                System.exit(2);
            }
        } else {
            try {
                System.out.write(pdfBytes);
            } catch (IOException e) {
                System.err.println("Error writing output: " + e.getMessage());
                System.exit(2);
            }
        }
        System.out.println();
    }

    private static void handleExtractAttachments(FacturXProcessor p, Path pdf, String[] args) {
        if (args.length < 3) {
            System.err.println("Error: output directory required.");
            System.err.println("Usage: extract-attachments <file.pdf> <output-dir>");
            System.exit(2);
            return;
        }

        Path outDir = Path.of(args[2]);
        p.extractAll(pdf, outDir);

        List<Attachment> attachments = p.extractAttachments(pdf);
        System.out.println("Extracted " + attachments.size() + " attachment(s):");
        for (Attachment a : attachments) {
            System.out.println("  - " + a.filename() + " (" + a.data().length + " bytes, " + a.contentType() + ")");
        }
    }
}
