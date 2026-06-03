package com.agrobunbug;

import java.io.*;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.function.Predicate;

public class Userregistry {
    private final HashMap<UserIdentifier, User> users = new HashMap<>();
    private int nextId = 1;

    public void registerUser(String login, String password) {
        UserIdentifier key = new UserIdentifier(nextId, login);
        if (users.containsKey(key)) {
            System.out.println("User " + login + " already exists");
        } else {
            User newUser = new User(nextId, login, password);
            users.put(newUser.getIdentifier(), newUser);
            nextId++;
            System.out.println("User " + login + " successfully registered");
        }
    }

    public void loginUser(String login, String password) {
        for (User user : users.values()) {
            if (user.getName().equals(login)) {
                if (user.getPassword().equals(password)) {
                    user.setLoggedIn(true);
                    user.setLastLoginDate(LocalDateTime.now());
                    System.out.println("User " + login + " logged in successfully");
                } else {
                    System.out.println("Cannot authenticate user");
                }
                return;
            }
        }
        System.out.println("Cannot authenticate user");
    }

    public void logoutUser(int userId) {
        for (User user : users.values()) {
            if (user.getId() == userId) {
                if (user.isLoggedIn()) {
                    user.setLoggedIn(false);
                    System.out.println("User " + user.getName() + " logged out");
                } else {
                    System.out.println("User " + user.getName() + " is not logged in");
                }
                return;
            }
        }
        System.out.println("User with id=" + userId + " not found");
    }

    public boolean isUserRegistered(String login) {
        for (User user : users.values()) {
            if (user.getName().equals(login))
                return true;
        }
        return false;
    }

    public void removeUser(int id) {
        UserIdentifier toRemove = null;
        for (UserIdentifier key : users.keySet()) {
            if (key.getId() == id) {
                toRemove = key;
                break;
            }
        }
        if (toRemove != null) {
            System.out.println("User " + users.get(toRemove).getName() + " deleted");
            users.remove(toRemove);
        } else {
            System.out.println("User with id=" + id + " not found");
        }
    }

    public void printTotalUniqueUsers() {
        System.out.println("Total unique users: " + users.size());
    }

    public LinkedList<User> getUserList() {
        return new LinkedList<>(users.values());
    }

    public LinkedList<User> getInOrder(Comparator<User> comparator) {
        LinkedList<User> list = getUserList();
        list.sort(comparator);
        return list;
    }

    public LinkedList<User> getFiltered(Predicate<User> predicate) {
        LinkedList<User> result = new LinkedList<>();
        for (User user : users.values()) {
            if (predicate.test(user)) {
                result.add(user);
            }
        }
        return result;
    }

    public void displayAllUsers() {
        System.out.println("\n=== All Users (Alphabetically) ===");
        if (users.isEmpty()) {
            System.out.println("List is empty");
        } else {
            getInOrder(Comparator.comparing(User::getName))
                    .forEach(u -> System.out.println(u.getName()));
        }
        System.out.println("====================================");
    }

    public void printAllUsers() {
        System.out.println("\n=== All Users (with Details) ===");
        if (users.isEmpty()) {
            System.out.println("List is empty");
        } else {
            for (User user : users.values()) {
                System.out.println(user);
            }
        }
        System.out.println("==================================");
    }

    // ========== МЕТОДИ СЕРІАЛІЗАЦІЇ ==========

    /**
     * Зберігає користувачів в бінарний файл
     * 
     * @param filePath шлях до файлу для збереження
     */
    public void saveUsersToFile(String filePath) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(filePath))) {

            // Зберігаємо кількість користувачів
            oos.writeInt(users.size());

            // Зберігаємо кожного користувача
            for (User user : users.values()) {
                oos.writeObject(user);
            }

            // Зберігаємо наступний ID
            oos.writeInt(nextId);

            System.out.println("Users successfully saved to: " + filePath);
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
        }
    }

    /**
     * Завантажує користувачів з бінарного файлу
     * 
     * @param filePath шлях до файлу для завантаження
     */
    public void loadUsersFromFile(String filePath) {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(filePath))) {

            // Очищаємо поточні дані
            users.clear();

            // Завантажуємо кількість користувачів
            int userCount = ois.readInt();

            // Завантажуємо кожного користувача
            for (int i = 0; i < userCount; i++) {
                User user = (User) ois.readObject();
                users.put(user.getIdentifier(), user);
            }

            // Завантажуємо наступний ID
            nextId = ois.readInt();

            System.out.println("Users successfully loaded from: " + filePath);
            System.out.println("Loaded " + userCount + " users");
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + filePath);
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("Error: Invalid file format - " + e.getMessage());
        }
    }

    /**
     * Перевіряє чи користувачі збережені в файлі
     * 
     * @param filePath шлях до файлу
     * @return true якщо файл існує і може бути прочитаний
     */
    public boolean usersFileExists(String filePath) {
        return new File(filePath).exists();
    }

    /**
     * Повертає інформацію про стан реєстру
     */
    public String getRegistryInfo() {
        return "Registry contains " + users.size() + " users. Next ID: " + nextId;
    }
}
