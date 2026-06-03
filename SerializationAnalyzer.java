package com.agrobunbug;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Клас для дослідження та аналізу формату бінарних файлів серіалізації
 */
public class SerializationAnalyzer {

    /**
     * Аналізує бінарний файл серіалізації і виводить інформацію про його структуру
     * @param filePath шлях до файлу
     */
    public static void analyzeSerializedFile(String filePath) {
        File file = new File(filePath);
        
        if (!file.exists()) {
            System.out.println("File not found: " + filePath);
            return;
        }

        System.out.println("========== FILE ANALYSIS ==========");
        System.out.println("File name: " + file.getName());
        System.out.println("File size: " + file.length() + " bytes");
        System.out.println("File path: " + file.getAbsolutePath());
        System.out.println("\n--- BINARY CONTENT (HEX) ---");
        
        // Вивід першого 256 байт у шістнадцятковому форматі
        printHexContent(filePath, 256);
        
        System.out.println("\n--- SERIALIZATION MAGIC NUMBER ---");
        printMagicNumber(filePath);
        
        System.out.println("\n--- DETAILED STRUCTURE ---");
        analyzeStructure(filePath);
    }

    /**
     * Виводить вміст файлу у шістнадцятковому форматі
     */
    private static void printHexContent(String filePath, int maxBytes) {
        try (FileInputStream fis = new FileInputStream(filePath)) {
            byte[] buffer = new byte[maxBytes];
            int bytesRead = fis.read(buffer);
            
            System.out.println("Offset   Hex Values                           ASCII");
            System.out.println("-------  ------------------------------------  ----------------");
            
            for (int i = 0; i < bytesRead; i += 16) {
                System.out.printf("%08X  ", i);
                
                // Вивід HEX
                for (int j = 0; j < 16 && i + j < bytesRead; j++) {
                    System.out.printf("%02X ", buffer[i + j] & 0xFF);
                }
                
                // Вирівнювання
                for (int j = 16; j < (16 - (bytesRead - i < 16 ? 16 - (bytesRead - i) : 0)); j++) {
                    System.out.print("   ");
                }
                
                System.out.print(" ");
                
                // Вивід ASCII
                for (int j = 0; j < 16 && i + j < bytesRead; j++) {
                    byte b = buffer[i + j];
                    if (b >= 32 && b < 127) {
                        System.out.print((char) b);
                    } else {
                        System.out.print(".");
                    }
                }
                System.out.println();
            }
            
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    /**
     * Виводить магічне число Java серіалізації та версію потоку
     */
    private static void printMagicNumber(String filePath) {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(filePath))) {
            // Java серіалізація починається з магічного числа 0xACED та версії 0x0005
            int magic = dis.readInt();
            int version = dis.readShort();
            
            System.out.println("Magic Number: 0x" + Integer.toHexString(magic).toUpperCase());
            System.out.println("Stream Version: 0x" + Integer.toHexString(version & 0xFFFF).toUpperCase());
            System.out.println("\nExpected Magic Number: 0xACED0005");
            System.out.println("Status: " + (magic == 0xACED0005 ? "VALID" : "INVALID") + " Java serialization format");
            
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Детальний аналіз структури файлу
     */
    private static void analyzeStructure(String filePath) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            System.out.println("Attempting to read objects from stream...\n");
            
            int userCount = ois.readInt();
            System.out.println("Number of users: " + userCount);
            System.out.println("\nObjects read:");
            
            for (int i = 0; i < userCount; i++) {
                try {
                    Object obj = ois.readObject();
                    System.out.println("  [" + (i + 1) + "] " + obj.getClass().getName());
                    if (obj instanceof User) {
                        User user = (User) obj;
                        System.out.println("       ID: " + user.getId() + ", Name: " + user.getName());
                    }
                } catch (ClassNotFoundException e) {
                    System.out.println("  [" + (i + 1) + "] Unknown class: " + e.getMessage());
                }
            }
            
            int nextId = ois.readInt();
            System.out.println("\nNext ID: " + nextId);
            System.out.println("\nStream end reached successfully");
            
        } catch (EOFException e) {
            System.out.println("(Normal end of stream)");
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /**
     * Виводить статистику файлу
     */
    public static void printFileStatistics(String filePath) {
        try {
            long fileSize = Files.size(Paths.get(filePath));
            System.out.println("\n========== FILE STATISTICS ==========");
            System.out.println("File size: " + fileSize + " bytes");
            System.out.println("File size: " + String.format("%.2f", fileSize / 1024.0) + " KB");
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    // Для демонстрації
    public static void main(String[] args) {
        String testFile = "users_database.dat";
        
        System.out.println("===================================");
        System.out.println("Java Serialization Format Analyzer");
        System.out.println("===================================\n");
        
        analyzeSerializedFile(testFile);
        printFileStatistics(testFile);
    }
}
