package hard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

/** Самоперевірка червоно-чорного дерева: порівняння з TreeSet і перевірка інваріантів після кожної операції. */
public class RedBlackTreeSelfTest {

    public static void main(String[] args) {
        util.ConsoleUtil.setup();
        Random rnd = new Random(2026);
        int failures = 0;

        // 1) випадкові вставки та видалення; після кожної операції – validate() і звірка з TreeSet
        RedBlackTree<Integer> tree = new RedBlackTree<>();
        TreeSet<Integer> ref = new TreeSet<>();
        int ops = 5000;
        for (int i = 0; i < ops; i++) {
            int v = rnd.nextInt(400);
            boolean insert = rnd.nextInt(100) < 60;
            boolean a = insert ? tree.insert(v) : tree.delete(v);
            boolean b = insert ? ref.add(v) : ref.remove(v);
            if (a != b || !tree.validate().isEmpty() || !tree.inOrder().equals(new ArrayList<>(ref))) {
                failures++;
            }
        }
        System.out.println("1. " + ops + " випадкових операцій (60% додавань, 40% видалень), діапазон 0..399");
        System.out.println("   Розмір дерева: " + tree.size() + " (TreeSet: " + ref.size() + "), порушень: " + failures);

        // 2) впорядковані вставки 1..10000 – дерево не вироджується
        RedBlackTree<Integer> sorted = new RedBlackTree<>();
        int n = 10_000;
        for (int i = 1; i <= n; i++) {
            sorted.insert(i);
        }
        int h = sorted.height();
        double bound = 2 * (Math.log(n + 1) / Math.log(2));
        boolean heightOk = h <= bound;
        System.out.printf("2. Впорядкована вставка 1..%d: висота %d, межа 2·log2(n+1) = %.1f, чорна висота %d%n",
                n, h, bound, sorted.blackHeight());
        System.out.println("   Властивості RB-дерева: " + (sorted.validate().isEmpty() ? "виконано" : "ПОРУШЕНО")
                + "; висота в межах: " + (heightOk ? "так" : "НІ (ПОМИЛКА)"));
        if (!heightOk || !sorted.validate().isEmpty()) {
            failures++;
        }

        // 3) видалення всіх елементів у випадковому порядку
        List<Integer> all = new ArrayList<>(sorted.inOrder());
        Collections.shuffle(all, rnd);
        int bad = 0;
        for (int i = 0; i < all.size(); i++) {
            sorted.delete(all.get(i));
            if (i % 500 == 0 && !sorted.validate().isEmpty()) {
                bad++;
            }
        }
        System.out.println("3. Видалення всіх " + n + " елементів у випадковому порядку: залишилось " + sorted.size()
                + ", порушень під час видалення: " + bad);
        failures += bad + (sorted.isEmpty() ? 0 : 1);

        System.out.println(failures == 0 ? "РЕЗУЛЬТАТ: тест пройдено" : "РЕЗУЛЬТАТ: ПОМИЛКА, збоїв: " + failures);
    }
}
