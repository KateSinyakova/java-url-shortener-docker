package org.example;

import java.util.Scanner;
import java.util.UUID;
import java.io.IOException;

public class UserManager {
    private final UserStorage storage = new UserStorage();

    public UUID selectUser() {
        Scanner scanner = new Scanner(System.in);


        while (true) {
            System.out.println("\n=== Идентификация пользователя ===");
            System.out.println("1. Создать нового пользователя");
            System.out.println("2. Ввести существующий UUID");
            System.out.println("3. Помощь (help)");
            System.out.print("Выберите действие: ");

            String choice = scanner.nextLine().trim().toLowerCase();

            switch (choice) {
                case "1" -> {
                    UUID userId = UUID.randomUUID();

                    try {
                        storage.saveUser(userId);
                        System.out.println("Ваш новый UUID: " + userId);
                        return userId;
                    } catch (IOException e) {
                        System.out.println("Не удалось сохранить пользователя: "
                                + e.getMessage());
                    }
                }
                case "2" -> {
                    System.out.print("Введите UUID: ");
                    String input = scanner.nextLine().trim();


                    try {
                        UUID userId = UUID.fromString(input);

                        if (!storage.loadUsers().contains(userId)) {
                            System.out.println("Пользователь не найден");
                            continue;
                        }

                        System.out.println("Вы вошли с UUID: " + userId);
                        return userId;

                    } catch (IllegalArgumentException e) {
                        System.out.println("Ошибка: некорректный UUID");
                    } catch (IOException e) {
                        System.out.println("Ошибка чтения пользователей: "
                                + e.getMessage());
                    }

                }
                case "3", "help" -> HelpMenu.showHelp();
                default -> System.out.println("Неизвестная команда");
            }
        }
    }
}
