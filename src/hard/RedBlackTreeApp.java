package hard;

import util.ConsoleUtil;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Консольний застосунок для червоно-чорного дерева.
 * Необов'язковий аргумент – зерно генератора випадкових чисел (для відтворюваних запусків).
 */
public class RedBlackTreeApp {

    public static void main(String[] args) {
        ConsoleUtil.setup();
        Scanner in = new Scanner(System.in, ConsoleUtil.charset());
        Random random = args.length > 0 ? new Random(Long.parseLong(args[0])) : new Random();
        RedBlackTree<Integer> tree = new RedBlackTree<>();

        boolean running = true;
        while (running) {
            System.out.println("""

                    ===== ЧЕРВОНО-ЧОРНЕ ДЕРЕВО =====
                    1 - Додати випадкові числа (довільний порядок)
                    2 - Додати впорядковані числа (за зростанням)
                    3 - Ввести числа з клавіатури
                    4 - Видалити число
                    5 - Показати дерево
                    6 - Обходи дерева
                    7 - Перевірити властивості червоно-чорного дерева
                    8 - Очистити дерево
                    0 - Вихід""");
            System.out.print("Ваш вибір: ");
            if (!in.hasNextLine()) {
                break;
            }
            switch (in.nextLine().trim()) {
                case "1" -> generate(tree, in, random, false);
                case "2" -> generate(tree, in, random, true);
                case "3" -> {
                    System.out.print("Введіть цілі числа через пробіл: ");
                    String line = in.nextLine().trim();
                    int[] arr;
                    try {
                        arr = Arrays.stream(line.split("\\s+")).mapToInt(Integer::parseInt).toArray();
                    } catch (NumberFormatException e) {
                        System.out.println("Помилка: \"" + line + "\" містить не лише цілі числа.");
                        break;
                    }
                    addAll(tree, arr);
                }
                case "4" -> {
                    System.out.print("Яке число видалити? ");
                    Integer v = parse(in.nextLine());
                    if (v == null) {
                        System.out.println("Помилка: введіть ціле число.");
                    } else if (tree.delete(v)) {
                        System.out.println("Число " + v + " видалено. Розмір дерева: " + tree.size());
                    } else {
                        System.out.println("Числа " + v + " у дереві немає.");
                    }
                }
                case "5" -> {
                    System.out.println("Дерево (розмір " + tree.size() + ", висота " + tree.height()
                            + ", чорна висота " + tree.blackHeight() + "; R – червоний, B – чорний):");
                    System.out.println(tree.display());
                }
                case "6" -> {
                    System.out.println("Симетричний (in-order):   " + tree.inOrder());
                    System.out.println("Прямий (pre-order):       " + tree.preOrder());
                    System.out.println("Зворотний (post-order):   " + tree.postOrder());
                    System.out.println("У ширину (level-order):   " + tree.levelOrder());
                }
                case "7" -> {
                    List<String> errors = tree.validate();
                    if (errors.isEmpty()) {
                        System.out.println("Усі властивості виконано:");
                        System.out.println("  - корінь чорний;");
                        System.out.println("  - немає двох червоних вузлів підряд;");
                        System.out.println("  - чорна висота однакова (" + tree.blackHeight() + ");");
                        System.out.println("  - порядок BST збережено.");
                    } else {
                        errors.forEach(e -> System.out.println("ПОРУШЕННЯ: " + e));
                    }
                }
                case "8" -> {
                    tree.clear();
                    System.out.println("Дерево очищено.");
                }
                case "0" -> running = false;
                default -> System.out.println("Невідомий пункт меню.");
            }
        }
        System.out.println("Роботу завершено.");
    }

    /** Заповнює дерево масивом випадкових чисел; sorted – попередньо впорядкувати масив за зростанням. */
    private static void generate(RedBlackTree<Integer> tree, Scanner in, Random random, boolean sorted) {
        System.out.print("Скільки чисел згенерувати? ");
        Integer n = parse(in.nextLine());
        if (n == null || n < 1 || n > 200) {
            System.out.println("Помилка: потрібне ціле число від 1 до 200.");
            return;
        }
        int[] arr = random.ints(n, 1, 100).toArray();
        System.out.println("Згенерований масив: " + Arrays.toString(arr));
        if (sorted) {
            Arrays.sort(arr);
            System.out.println("Впорядкований масив: " + Arrays.toString(arr));
        }
        addAll(tree, arr);
    }

    private static Integer parse(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static void addAll(RedBlackTree<Integer> tree, int[] values) {
        int added = 0;
        int dup = 0;
        for (int v : values) {
            if (tree.insert(v)) {
                added++;
            } else {
                dup++;
            }
        }
        System.out.println("Додано: " + added + ", пропущено дублікатів: " + dup + ". Розмір дерева: " + tree.size());
    }
}
