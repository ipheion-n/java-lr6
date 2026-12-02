package simple;

import util.ConsoleUtil;

import java.util.Map;
import java.util.Scanner;

/** Консольний застосунок: наповнення словника (код + клавіатура) і переклад фрази. */
public class TranslatorApp {

    public static void main(String[] args) {
        ConsoleUtil.setup();
        Scanner in = new Scanner(System.in, ConsoleUtil.charset());

        Translator translator = new Translator();
        String[][] initial = {
                {"I", "я"}, {"you", "ти"}, {"we", "ми"}, {"love", "люблю"}, {"read", "читаю"},
                {"hello", "привіт"}, {"world", "світ"}, {"good", "добрий"}, {"morning", "ранок"},
                {"student", "студент"}, {"university", "університет"}, {"book", "книга"},
                {"java", "джава"}, {"programming", "програмування"}, {"and", "і"}
        };
        for (String[] pair : initial) {
            translator.addWord(pair[0], pair[1]);
        }
        System.out.println("Словник наповнено початковими даними: " + translator.size() + " слів.");

        boolean running = true;
        while (running) {
            System.out.println("""

                    ===== ПЕРЕКЛАДАЧ (EN -> UA) =====
                    1 - Додати пару слів у словник
                    2 - Перекласти фразу
                    3 - Показати словник
                    0 - Вихід""");
            System.out.print("Ваш вибір: ");
            if (!in.hasNextLine()) {
                break;
            }
            switch (in.nextLine().trim()) {
                case "1" -> {
                    System.out.print("Англійське слово: ");
                    String en = in.nextLine();
                    System.out.print("Український переклад: ");
                    String ua = in.nextLine();
                    try {
                        translator.addWord(en, ua);
                        System.out.println("Додано: " + en.trim().toLowerCase() + " -> " + ua.trim().toLowerCase()
                                + " (у словнику слів: " + translator.size() + ")");
                    } catch (IllegalArgumentException e) {
                        System.out.println("Помилка: " + e.getMessage());
                    }
                }
                case "2" -> {
                    System.out.print("Введіть фразу англійською: ");
                    String phrase = in.nextLine();
                    if (phrase.isBlank()) {
                        System.out.println("Помилка: фраза порожня.");
                    } else {
                        System.out.println("Переклад: " + translator.translate(phrase));
                    }
                }
                case "3" -> {
                    System.out.println("--- Словник (" + translator.size() + ") ---");
                    for (Map.Entry<String, String> e : translator.sortedView().entrySet()) {
                        System.out.printf("%-14s -> %s%n", e.getKey(), e.getValue());
                    }
                }
                case "0" -> running = false;
                default -> System.out.println("Невідомий пункт меню.");
            }
        }
        System.out.println("Роботу завершено.");
    }
}
