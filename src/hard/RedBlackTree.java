package hard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/** Червоно-чорне дерево (CLRS): додавання, видалення, обходи, відображення, перевірка властивостей. */
public class RedBlackTree<T extends Comparable<T>> {
    private static final boolean RED = true;
    private static final boolean BLACK = false;

    private final class Node {
        T key;
        Node left;
        Node right;
        Node parent;
        boolean color;

        Node(T key, boolean color) {
            this.key = key;
            this.color = color;
        }
    }

    private final Node nil;   // спільний чорний листок-«вартовий»
    private Node root;
    private int size;

    public RedBlackTree() {
        nil = new Node(null, BLACK);
        nil.left = nil;
        nil.right = nil;
        nil.parent = nil;
        root = nil;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return root == nil;
    }

    public void clear() {
        root = nil;
        size = 0;
    }

    // ---------------------------------------------------------------- пошук
    public boolean contains(T key) {
        return find(key) != nil;
    }

    private Node find(T key) {
        Node x = root;
        while (x != nil) {
            int c = key.compareTo(x.key);
            if (c == 0) {
                return x;
            }
            x = c < 0 ? x.left : x.right;
        }
        return nil;
    }

    // ---------------------------------------------------------------- додавання
    /** @return false, якщо елемент уже є (дублікати не додаються) */
    public boolean insert(T key) {
        Node parent = nil;
        Node x = root;
        while (x != nil) {
            parent = x;
            int c = key.compareTo(x.key);
            if (c == 0) {
                return false;
            }
            x = c < 0 ? x.left : x.right;
        }
        Node z = new Node(key, RED);
        z.left = nil;
        z.right = nil;
        z.parent = parent;
        if (parent == nil) {
            root = z;
        } else if (key.compareTo(parent.key) < 0) {
            parent.left = z;
        } else {
            parent.right = z;
        }
        fixInsert(z);
        size++;
        return true;
    }

    private void fixInsert(Node z) {
        while (z.parent.color == RED) {
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right;
                if (uncle.color == RED) {                 // випадок 1: дядько червоний – перефарбування
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {            // випадок 2: «коліно» – лівий поворот
                        z = z.parent;
                        rotateLeft(z);
                    }
                    z.parent.color = BLACK;               // випадок 3: правий поворот діда
                    z.parent.parent.color = RED;
                    rotateRight(z.parent.parent);
                }
            } else {
                Node uncle = z.parent.parent.left;
                if (uncle.color == RED) {
                    z.parent.color = BLACK;
                    uncle.color = BLACK;
                    z.parent.parent.color = RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = BLACK;
                    z.parent.parent.color = RED;
                    rotateLeft(z.parent.parent);
                }
            }
        }
        root.color = BLACK;
    }

    // ---------------------------------------------------------------- видалення
    /** @return false, якщо елемента немає в дереві */
    public boolean delete(T key) {
        Node z = find(key);
        if (z == nil) {
            return false;
        }
        Node y = z;
        boolean yOriginalColor = y.color;
        Node x;
        if (z.left == nil) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == nil) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }
        if (yOriginalColor == BLACK) {
            fixDelete(x);
        }
        size--;
        return true;
    }

    private void fixDelete(Node x) {
        while (x != root && x.color == BLACK) {
            if (x == x.parent.left) {
                Node w = x.parent.right;
                if (w.color == RED) {
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateLeft(x.parent);
                    w = x.parent.right;
                }
                if (w.left.color == BLACK && w.right.color == BLACK) {
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.right.color == BLACK) {
                        w.left.color = BLACK;
                        w.color = RED;
                        rotateRight(w);
                        w = x.parent.right;
                    }
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.right.color = BLACK;
                    rotateLeft(x.parent);
                    x = root;
                }
            } else {
                Node w = x.parent.left;
                if (w.color == RED) {
                    w.color = BLACK;
                    x.parent.color = RED;
                    rotateRight(x.parent);
                    w = x.parent.left;
                }
                if (w.right.color == BLACK && w.left.color == BLACK) {
                    w.color = RED;
                    x = x.parent;
                } else {
                    if (w.left.color == BLACK) {
                        w.right.color = BLACK;
                        w.color = RED;
                        rotateLeft(w);
                        w = x.parent.left;
                    }
                    w.color = x.parent.color;
                    x.parent.color = BLACK;
                    w.left.color = BLACK;
                    rotateRight(x.parent);
                    x = root;
                }
            }
        }
        x.color = BLACK;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == nil) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        v.parent = u.parent;
    }

    private Node minimum(Node x) {
        while (x.left != nil) {
            x = x.left;
        }
        return x;
    }

    private void rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != nil) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == nil) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rotateRight(Node x) {
        Node y = x.left;
        x.left = y.right;
        if (y.right != nil) {
            y.right.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == nil) {
            root = y;
        } else if (x == x.parent.right) {
            x.parent.right = y;
        } else {
            x.parent.left = y;
        }
        y.right = x;
        x.parent = y;
    }

    // ---------------------------------------------------------------- обходи
    public List<T> inOrder() {
        List<T> out = new ArrayList<>();
        inOrder(root, out);
        return out;
    }

    private void inOrder(Node n, List<T> out) {
        if (n != nil) {
            inOrder(n.left, out);
            out.add(n.key);
            inOrder(n.right, out);
        }
    }

    public List<T> preOrder() {
        List<T> out = new ArrayList<>();
        preOrder(root, out);
        return out;
    }

    private void preOrder(Node n, List<T> out) {
        if (n != nil) {
            out.add(n.key);
            preOrder(n.left, out);
            preOrder(n.right, out);
        }
    }

    public List<T> postOrder() {
        List<T> out = new ArrayList<>();
        postOrder(root, out);
        return out;
    }

    private void postOrder(Node n, List<T> out) {
        if (n != nil) {
            postOrder(n.left, out);
            postOrder(n.right, out);
            out.add(n.key);
        }
    }

    /** Обхід у ширину. */
    public List<T> levelOrder() {
        List<T> out = new ArrayList<>();
        if (root == nil) {
            return out;
        }
        Queue<Node> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            Node n = q.remove();
            out.add(n.key);
            if (n.left != nil) {
                q.add(n.left);
            }
            if (n.right != nil) {
                q.add(n.right);
            }
        }
        return out;
    }

    public int height() {
        return height(root);
    }

    private int height(Node n) {
        return n == nil ? 0 : 1 + Math.max(height(n.left), height(n.right));
    }

    // ---------------------------------------------------------------- відображення
    /** Дерево, повернуте на 90°: правий підрядок угорі, корінь ліворуч. R – червоний, B – чорний. */
    public String display() {
        if (root == nil) {
            return "(дерево порожнє)";
        }
        StringBuilder sb = new StringBuilder();
        display(root, "", true, true, sb);
        return sb.toString().stripTrailing();
    }

    private void display(Node n, String prefix, boolean isRoot, boolean isLeft, StringBuilder sb) {
        if (n.right != nil) {
            display(n.right, prefix + (isRoot ? "" : (isLeft ? "│   " : "    ")), false, false, sb);
        }
        sb.append(prefix).append(isRoot ? "" : (isLeft ? "└── " : "┌── "))
                .append(n.key).append('[').append(n.color == RED ? 'R' : 'B').append("]\n");
        if (n.left != nil) {
            display(n.left, prefix + (isRoot ? "" : (isLeft ? "    " : "│   ")), false, true, sb);
        }
    }

    // ---------------------------------------------------------------- перевірка
    /** Перевіряє властивості RB-дерева; повертає список порушень (порожній – усе гаразд). */
    public List<String> validate() {
        List<String> errors = new ArrayList<>();
        if (root.color != BLACK) {
            errors.add("Корінь не чорний");
        }
        blackHeight(root, null, null, errors);
        return errors;
    }

    private int blackHeight(Node n, T min, T max, List<String> errors) {
        if (n == nil) {
            return 1;
        }
        if ((min != null && n.key.compareTo(min) <= 0) || (max != null && n.key.compareTo(max) >= 0)) {
            errors.add("Порушено властивість BST у вузлі " + n.key);
        }
        if (n.color == RED && (n.left.color == RED || n.right.color == RED)) {
            errors.add("Червоний вузол " + n.key + " має червоного нащадка");
        }
        int l = blackHeight(n.left, min, n.key, errors);
        int r = blackHeight(n.right, n.key, max, errors);
        if (l != r) {
            errors.add("Різна чорна висота піддерев вузла " + n.key + ": " + l + " і " + r);
        }
        return l + (n.color == BLACK ? 1 : 0);
    }

    /** Чорна висота дерева (кількість чорних вузлів на шляху від кореня до листка). */
    public int blackHeight() {
        int h = 0;
        for (Node n = root; n != nil; n = n.left) {
            if (n.color == BLACK) {
                h++;
            }
        }
        return h;
    }
}
