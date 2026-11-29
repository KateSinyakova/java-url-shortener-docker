package org.example;

import java.util.Scanner;
import java.util.UUID;

public class ConsoleMenu {

    private final LinkService service;
    private final Scanner scanner = new Scanner(System.in);
    private final UUID userId;

    public ConsoleMenu(LinkService service, UUID userId) {
        this.service = service;
        this.userId = userId;
    }

    public void start() {
        while (true) {
            System.out.println("\n=== Сервис сокращения ссылок ===");
            System.out.println("1. Создать ссылку");
            System.out.println("2. Открыть ссылку");
            System.out.println("3. Мои ссылки");
            System.out.println("4. Изменить лимит переходов");
            System.out.println("5. Удалить ссылку");
            System.out.println("6. Помощь (help)");
            System.out.println("0. Выход");
            System.out.print("Выберите действие: ");

            String command = scanner.nextLine();

            switch (command) {
                case "1" -> createLink();
                case "2" -> openLink();
                case "3" -> service.showUserLinks(userId);
                case "4" -> changeLimit();
                case "5" -> deleteLink();
                case "0" -> {
                    System.out.println("До свидания!");
                    return;
                }
                case "6", "help" -> HelpMenu.showHelp();
                default -> System.out.println("Неизвестная команда");
            }
        }
    }

    private void createLink() {
        System.out.print("Введите длинный URL: ");
        String url = scanner.nextLine();

        System.out.print("Введите лимит переходов: ");

        try {
            int limit = Integer.parseInt(scanner.nextLine());

            ShortLink link = service.createLink(url, userId, limit);

            System.out.println("Короткая ссылка: " + link.getShortUrl());

        } catch (NumberFormatException e) {
            System.out.println("Ошибка: лимит должен быть числом");
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private void openLink() {
        System.out.print("Введите короткую ссылку: ");
        String shortUrl = scanner.nextLine().trim();

        service.openInBrowser(shortUrl);
    }


    private void changeLimit() {
        System.out.print("Введите короткую ссылку: ");
        String shortUrl = scanner.nextLine().trim();

        System.out.print("Введите новый лимит: ");

        try {
            int newLimit = Integer.parseInt(scanner.nextLine());
            service.updateClickLimit(shortUrl, userId, newLimit);
        } catch (NumberFormatException e) {
            System.out.println("Ошибка: лимит должен быть числом");
        }
    }


    private void deleteLink() {
        System.out.print("Введите короткую ссылку для удаления: ");
        String shortUrl = scanner.nextLine().trim();

        service.deleteLink(shortUrl, userId);
    }


}
