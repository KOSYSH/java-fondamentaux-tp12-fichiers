package com.example.filemanagement;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;

public class Main {
    public static void main(String[] args) throws IOException {
        Path employees = Path.of("data", "employees.txt");
        Path image = Path.of("data", "test.jpg");
        Path output = Files.createTempDirectory(Path.of("data"), "session-");
        Path text = output.resolve("output.txt");
        Path report = output.resolve("report.txt");
        Path nio = output.resolve("nio_output.txt");
        Path backup = output.resolve("employees_backup.txt");
        Path moved = output.resolve("moved_output.txt");
        Path binaryCopy = output.resolve("copy_binary.bin");

        System.out.println("Dossier des résultats : " + output);
        System.out.println("\n=== Lecture et écriture de texte ===");
        System.out.println("BufferedReader · " + employees);
        readFileWithBufferedReader(employees.toString());
        System.out.println("BufferedWriter · " + text.getFileName());
        writeFileWithBufferedWriter(text.toString(), "Contenu de test du TP12.");
        readFileWithBufferedReader(text.toString());

        System.out.println("\nPrintWriter · " + report.getFileName());
        writeWithPrintWriter(report.toString());
        readFileWithBufferedReader(report.toString());

        System.out.println("\n=== API Files · lecture, écriture, copie, déplacement ===");
        System.out.println("Files.readAllLines · " + employees);
        readWithFilesApi(employees.toString());
        writeWithFilesApi(nio.toString(), Files.readString(text));
        System.out.println("Résultat identique à output.txt ? " + (Files.mismatch(nio, text) == -1));
        copyFile(employees.toString(), backup.toString());
        System.out.println("Sauvegarde identique à employees.txt ? " + (Files.mismatch(employees, backup) == -1));
        moveFile(nio.toString(), moved.toString());
        System.out.println("Déplacement vérifié ? " + (!Files.exists(nio) && Files.exists(moved)));
        deleteFile(moved.toString());
        deleteFile(moved.toString());

        System.out.println("\n=== Flux binaires et métadonnées ===");
        byte[] bytes = readBinaryFile(image.toString());
        writeBinaryFile(binaryCopy.toString(), bytes);
        System.out.println("Taille du fichier source (Files.size) : " + Files.size(image) + " octets");
        System.out.println("Copie identique à l'image ? " + (Files.mismatch(image, binaryCopy) == -1));
        getFileMetadata(employees.toString());
    }

    public static void readFileWithBufferedReader(String filePath) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        }
    }

    public static void writeFileWithBufferedWriter(String filePath, String content) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, StandardCharsets.UTF_8))) {
            writer.write(content);
            writer.newLine();
            writer.write("Ligne ajoutée avec succès.");
        }
    }

    public static void writeWithPrintWriter(String filePath) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileOutputStream(filePath), false, StandardCharsets.UTF_8)) {
            writer.println("=== Rapport des employés ===");
            writer.printf("Nom: %s, Âge: %d, Poste: %s%n", "Alice", 25, "Engineer");
            writer.printf("Nom: %s, Âge: %d, Poste: %s%n", "Bob", 30, "Manager");
            writer.println("Fin du rapport.");
            if (writer.checkError()) {
                throw new IOException("Impossible d'écrire le rapport : " + filePath);
            }
        }
    }

    public static void readWithFilesApi(String filePath) throws IOException {
        Files.readAllLines(Path.of(filePath)).forEach(System.out::println);
    }

    public static void writeWithFilesApi(String filePath, String content) throws IOException {
        Path file = Path.of(filePath);
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
        System.out.println("Fichier écrit : " + file.getFileName());
    }

    public static void copyFile(String source, String destination) throws IOException {
        Path from = Path.of(source);
        Path to = Path.of(destination);
        Files.copy(from, to, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Copie : " + from.getFileName() + " → " + to.getFileName());
    }

    public static void moveFile(String source, String destination) throws IOException {
        Path from = Path.of(source);
        Path to = Path.of(destination);
        Files.move(from, to, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Déplacement : " + from.getFileName() + " → " + to.getFileName());
    }

    public static void deleteFile(String filePath) {
        Path file = Path.of(filePath);
        try {
            Files.delete(file);
            System.out.println("Fichier supprimé : " + file.getFileName());
        } catch (NoSuchFileException exception) {
            System.out.println("Le fichier n'existe pas : " + file.getFileName());
        } catch (IOException exception) {
            System.err.println("Erreur lors de la suppression : " + exception.getMessage());
        }
    }

    public static byte[] readBinaryFile(String filePath) throws IOException {
        try (BufferedInputStream input = new BufferedInputStream(new FileInputStream(filePath))) {
            byte[] bytes = input.readAllBytes();
            System.out.println("FileInputStream · " + Path.of(filePath).getFileName() + " · " + bytes.length + " octets lus");
            return bytes;
        }
    }

    public static void writeBinaryFile(String filePath, byte[] data) throws IOException {
        try (BufferedOutputStream output = new BufferedOutputStream(new FileOutputStream(filePath))) {
            output.write(data);
        }
        System.out.println("FileOutputStream · " + Path.of(filePath).getFileName() + " · " + data.length + " octets écrits");
    }

    public static void getFileMetadata(String filePath) throws IOException {
        Path file = Path.of(filePath);
        BasicFileAttributes attributes = Files.readAttributes(file, BasicFileAttributes.class);
        System.out.println("Métadonnées de " + file.getFileName());
        System.out.println("Taille : " + attributes.size() + " octets");
        System.out.println("Dernière modification : " + attributes.lastModifiedTime().toInstant());
        System.out.println("Est un répertoire : " + attributes.isDirectory());
        System.out.println("Est un fichier : " + attributes.isRegularFile());
    }
}
