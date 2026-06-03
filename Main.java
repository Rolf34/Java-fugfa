package com.agrobunbug;

import java.util.LinkedList;
import java.util.Scanner;

public class Main {
    private static final String DEFAULT_SAVE_PATH = "users_database.dat";

    public static void main(String[] args) {
        Userregistry registry = new Userregistry();
        try (Scanner reader = new Scanner(System.in)) {

        // ========== ЗАВАНТАЖЕННЯ КОРИСТУВАЧІВ НА ЗАПУСКУ ==========
        System.out.println("===========================================");
        System.out.println("User Registry System - Object Serialization");
        System.out.println("===========================================\n");

        System.out.print("Do you want to load users from a file? (yes/no): ");
        String loadChoice = reader.nextLine().toLowerCase().trim();

        if (loadChoice.equals("yes") || loadChoice.equals("y")) {
            System.out.print("Enter the path to the file (press Enter for default '" + DEFAULT_SAVE_PATH + "'): ");
            String filePath = reader.nextLine().trim();
            
            if (filePath.isEmpty()) {
                filePath = DEFAULT_SAVE_PATH;
            }

            if (registry.usersFileExists(filePath)) {
                registry.loadUsersFromFile(filePath);
            } else {
                System.out.println("File not found: " + filePath);
                System.out.println("Starting with empty database...\n");
            }
        }

        // ========== ОСНОВНЕ МЕНЮ ==========
        int choice = 0;
        do {
            System.out.println("\n========== MENU ==========");
            System.out.println("1.  Register user");
            System.out.println("2.  Login");
            System.out.println("3.  Logout");
            System.out.println("4.  Check if user exists");
            System.out.println("5.  Delete user");
            System.out.println("6.  Show total users");
            System.out.println("7.  Display all users (alphabetical)");
            System.out.println("8.  Display all users (with details)");
            System.out.println("9.  Get users sorted by name");
            System.out.println("10. Get logged-in users only");
            System.out.println("11. Display registry info");
            System.out.println("0.  Exit");
            System.out.println("==========================");
            System.out.print("Enter choice: ");
            
            try {
                choice = reader.nextInt();
                reader.nextLine();
            } catch (Exception e) {
                reader.nextLine();
                System.out.println("Invalid input! Please enter a number.");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Login: ");
                    String regLogin = reader.nextLine();
                    System.out.print("Password: ");
                    String regPass = reader.nextLine();
                    registry.registerUser(regLogin, regPass);
                    break;

                case 2:
                    System.out.print("Login: ");
                    String logLogin = reader.nextLine();
                    System.out.print("Password: ");
                    String logPass = reader.nextLine();
                    registry.loginUser(logLogin, logPass);
                    break;

                case 3:
                    System.out.print("User ID to logout: ");
                    try {
                        int logoutId = reader.nextInt();
                        reader.nextLine();
                        registry.logoutUser(logoutId);
                    } catch (Exception e) {
                        reader.nextLine();
                        System.out.println("Invalid ID!");
                    }
                    break;

                case 4:
                    System.out.print("Login to check: ");
                    String checkLogin = reader.nextLine();
                    boolean exists = registry.isUserRegistered(checkLogin);
                    System.out.println(exists ? checkLogin + " is registered" 
                                            : checkLogin + " not found");
                    break;

                case 5:
                    System.out.print("User ID to delete: ");
                    try {
                        int removeId = reader.nextInt();
                        reader.nextLine();
                        registry.removeUser(removeId);
                    } catch (Exception e) {
                        reader.nextLine();
                        System.out.println("Invalid ID!");
                    }
                    break;

                case 6:
                    registry.printTotalUniqueUsers();
                    break;

                case 7:
                    registry.displayAllUsers();
                    break;

                case 8:
                    registry.printAllUsers();
                    break;

                case 9:
                    LinkedList<User> sorted = registry.getInOrder(
                        (u1, u2) -> u1.getName().compareTo(u2.getName())
                    );
                    System.out.println("\n=== Sorted by name (getInOrder) ===");
                    sorted.forEach(System.out::println);
                    System.out.println("====================================");
                    break;

                case 10:
                    LinkedList<User> loggedIn = registry.getFiltered(
                        user -> user.isLoggedIn()
                    );
                    System.out.println("\n=== Logged-in users only (getFiltered) ===");
                    if (loggedIn.isEmpty()) {
                        System.out.println("No logged-in users");
                    } else {
                        loggedIn.forEach(System.out::println);
                    }
                    System.out.println("==========================================");
                    break;

                case 11:
                    System.out.println("\nRegistry Info: " + registry.getRegistryInfo());
                    break;

                case 0:
                    // ========== ЗБЕРЕЖЕННЯ КОРИСТУВАЧІВ ПЕРЕД ВИХОДОМ ==========
                    System.out.println("\nExiting program...");
                    System.out.print("Do you want to save users before exit? (yes/no): ");
                    String saveChoice = reader.nextLine().toLowerCase().trim();

                    if (saveChoice.equals("yes") || saveChoice.equals("y")) {
                        System.out.print("Enter the path to save file (press Enter for default '" + DEFAULT_SAVE_PATH + "'): ");
                        String savePath = reader.nextLine().trim();
                        
                        if (savePath.isEmpty()) {
                            savePath = DEFAULT_SAVE_PATH;
                        }
                        
                        registry.saveUsersToFile(savePath);
                    }

                    System.out.println("Thank you for using User Registry System!");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);
        } // end of try-with-resources
    }
}
