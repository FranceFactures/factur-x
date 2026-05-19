# Factur-X Tool — Outil Java de validation et extraction Factur-X / ZUGFeRD

[![Java](https://img.shields.io/badge/java-17+-green)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)
[![Maven](https://img.shields.io/badge/build-Maven-success)](pom.xml)

**Factur-X Tool** est une bibliothèque Java open-source et un outil en ligne de commande pour **valider les factures Factur-X**, **extraire le XML embarqué**, **produire un PDF brut** sans données structurées et **récupérer les pièces jointes** (XML, signatures, documents) des fichiers PDF/A-3 conformes EN 16931, Factur-X et ZUGFeRD.

Développé par les équipes de **[Flexina](https://www.myflexina.com/fr-fr)** — logiciel de facturation et de gestion commerciale certifié NF525 pour artisans, TPE et PME — et **[France-Factures](https://www.france-factures.fr)** — plateforme de réception de factures électroniques dès 5€/mois.

## Qu'est-ce que Factur-X ?

Factur-X est le format hybride **PDF/A-3 + XML** pour les **factures électroniques**, standard franco-allemand conforme à la norme **EN 16931**. Il combine un document PDF lisible par l'humain avec des données structurées XML exploitables automatiquement par les logiciels de **gestion commerciale** et de **facturation**, facilitant la conformité à la réforme de la **facturation électronique obligatoire** en France (réception dès septembre 2026, émission pour les PME dès septembre 2027).

📖 En savoir plus sur la [réforme de la facturation électronique](https://www.france-factures.fr) et préparer la transition avec [Flexina — logiciel de facturation et gestion commerciale](https://www.myflexina.com/fr-fr).

## Fonctionnalités

### Validation Factur-X et ZUGFeRD
- Validation du XML embarqué (schéma XSD + Schematron)
- Détection du profil Factur-X : Minimum, Basic, Basic WL, EN 16931, Factur-X 1.08
- Vérification de la conformité PDF/A-3

### Extraction XML Factur-X
- Récupération du fichier `factur-x.xml` embarqué dans le PDF/A-3
- Affichage du profil détecté (Factur-X, ZUGFeRD, XRechnung) et des métadonnées PDF

### Extraction PDF brut
- Nettoyage du PDF Factur-X (suppression de l'attachment XML)
- Production d'un PDF standard sans données structurées

### Extraction des pièces jointes
- Listing de toutes les pièces jointes embarquées dans un PDF Factur-X
- Extraction vers un répertoire de sortie (XML, documents, signatures)

## Installation

### Avec Maven
```xml
<dependency>
    <groupId>com.myflexina</groupId>
    <artifactId>factur-x-tool</artifactId>
    <version>1.0.0</version>
</dependency>
```

### En ligne de commande
```bash
# Build
mvn clean package

# Usage
java -jar target/factur-x-tool-1.0.0.jar --help
```

## Utilisation en ligne de commande

```bash
# Valider une facture Factur-X
java -jar factur-x-tool.jar validate facture.pdf

# Extraire le XML Factur-X vers la sortie standard
java -jar factur-x-tool.jar extract-xml facture.pdf

# Extraire le XML vers un fichier
java -jar factur-x-tool.jar extract-xml facture.pdf facture.xml

# Extraire le PDF brut (sans XML embarqué)
java -jar factur-x-tool.jar extract-pdf facture.pdf

# Extraire le PDF vers un fichier
java -jar factur-x-tool.jar extract-pdf facture.pdf clean.pdf

# Extraire toutes les pièces jointes dans un répertoire
java -jar factur-x-tool.jar extract-attachments facture.pdf ./out/
```

## Utilisation en bibliothèque Java

```java
import com.myflexina.facturx.FacturXProcessor;
import com.myflexina.facturx.model.*;
import java.nio.file.Path;

public class Example {
    public static void main(String[] args) {
        FacturXProcessor processor = new FacturXProcessor();
        Path pdf = Path.of("facture.pdf");

        // Validation Factur-X
        ValidationResult result = processor.validate(pdf);
        System.out.println("Valide : " + result.valid());

        // Extraction XML Factur-X
        FacturXDocument doc = processor.extractXml(pdf);
        System.out.println("Profil : " + doc.profile());
        System.out.println("Taille XML : " + doc.xmlContent().length() + " octets");

        // Extraction PDF brut (sans attachment XML)
        byte[] cleanPdf = processor.extractPdf(pdf);

        // Extraction des pièces jointes
        var attachments = processor.extractAttachments(pdf);
        System.out.println("Pièces jointes : " + attachments.size());
    }
}
```

## API Reference

| Méthode | Description | Retour |
|---|---|---|
| `validate(Path)` | Valide un PDF Factur-X (XSD + Schematron) | `ValidationResult` |
| `extractXml(Path)` | Extrait le XML embarqué | `FacturXDocument` |
| `extractPdf(Path)` | Extrait le PDF sans attachment XML | `byte[]` |
| `extractAttachments(Path)` | Liste les pièces jointes embarquées | `List<Attachment>` |
| `extractAll(Path, Path)` | Extrait les pièces jointes dans un dossier | `void` |

## Profils Factur-X supportés

| Profil | Description |
|---|---|
| **Minimum** | Données minimales de la facture |
| **Basic** | Facture simplifiée |
| **Basic WL** | Facture avec liste de vérification |
| **EN 16931** | Norme européenne complète |
| **Factur-X 1.08** | Dernière version du standard |

## Conformité et normes

- **EN 16931** — Norme européenne de facturation électronique
- **Factur-X 1.08 / ZUGFeRD 2.4** — Standard hybride franco-allemand
- **PDF/A-3** — Format de conservation à long terme avec pièces jointes
- **CIUS-FR** — Spécification d'utilisation commune du secteur France

## Pour votre conformité Factur-X

### Réception de factures électroniques
**[France-Factures](https://www.france-factures.fr)** — Plateforme de réception des factures électroniques (Factur-X, UBL, CII). Inscrivez-vous à partir de 5€/mois avant la deadline de septembre 2026. Compatible avec votre comptable, sans changer de logiciel.

### Logiciel de facturation et gestion commerciale
**[Flexina](https://www.myflexina.com/fr-fr)** — Logiciel de facturation et de gestion commerciale certifié NF525 pour artisans, TPE et PME en France. Gérez vos devis, factures, achats fournisseurs et suivi client dans un seul outil. Prêt pour la facturation électronique avec prise en charge des formats Factur-X, UBL et CII.

## Outil de validation Factur-X — Intégration

Ce projet open-source est conçu pour être intégré dans vos pipelines de traitement de **factures électroniques** : validation automatique des fichiers Factur-X reçus, extraction programmatique du XML structuré pour votre logiciel de **gestion commerciale** ou ERP, et production de PDFs bruts pour archivage.

Mots-clés : *validation Factur-X*, *extraire XML Factur-X*, *outil Factur-X Java*, *facture électronique France*, *ZUGFeRD*, *EN 16931*, *PDF/A-3*, *facturation électronique*, *logiciel de facturation*, *gestion commerciale*, *Flexina*, *France-Factures*.

## License

MIT License — Copyright (c) 2026 France-Factures. See [LICENSE](LICENSE).

## Contribuer

Les contributions sont les bienvenues. Pour toute question, contactez-nous via : [France-Factures](https://www.france-factures.fr) — réception de factures électroniques, et [Flexina](https://www.myflexina.com/fr-fr) — logiciel de facturation et gestion commerciale.
