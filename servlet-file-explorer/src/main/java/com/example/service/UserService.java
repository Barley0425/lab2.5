package com.example.service;

import com.example.model.User;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UserService {
    private static final String USERS_FILE = "users.dat";
    private Map<String, User> users = new ConcurrentHashMap<>();

    public UserService() {
        loadUsers();
    }

    // Загрузка пользователей из файла
    private void loadUsers() {
        File file = new File(USERS_FILE);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
                users = (Map<String, User>) ois.readObject();
                System.out.println("Загружено пользователей: " + users.size());
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Ошибка загрузки пользователей: " + e.getMessage());
            }
        }
    }

    // Сохранение пользователей в файл
    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USERS_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            System.err.println("Ошибка сохранения пользователей: " + e.getMessage());
        }
    }

    // Регистрация нового пользователя
    public boolean register(String login, String password, String email) {
        if (users.containsKey(login)) {
            return false; // Пользователь уже существует
        }

        User user = new User(login, password, email);
        users.put(login, user);
        saveUsers();

        // Создаём домашнюю папку пользователя
        createUserHomeDirectory(login);

        return true;
    }

    // Аутентификация пользователя
    public User authenticate(String login, String password) {
        User user = users.get(login);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    // Создание домашней папки пользователя
    private void createUserHomeDirectory(String login) {
        Path userHome = Paths.get("C:\\filemanager", login);
        try {
            if (!Files.exists(userHome)) {
                Files.createDirectories(userHome);
                System.out.println("Создана домашняя папка для " + login + ": " + userHome);
            }
        } catch (IOException e) {
            System.err.println("Ошибка создания домашней папки: " + e.getMessage());
        }
    }

    // Получение домашней папки пользователя
    public Path getUserHomeDirectory(String login) {
        return Paths.get("C:\\filemanager", login);
    }
}