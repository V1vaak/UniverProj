import java.util.ArrayDeque;
import java.util.Queue;

// Практическая работа №30. Бинарное поисковое дерево
public class Practice30 {
    static class Node {
        int key;
        Node left;
        Node right;

        Node(int key) {
            this.key = key;
        }
    }

    static Node insert(Node node, int key) {
        if (node == null) {
            return new Node(key);
        }
        if (key < node.key) {
            node.left = insert(node.left, key);
        } else if (key > node.key) {
            node.right = insert(node.right, key);
        }
        return node;
    }

    static boolean contains(Node node, int key) {
        while (node != null && node.key != key) {
            node = key < node.key ? node.left : node.right;
        }
        return node != null;
    }

    static Node delete(Node node, int key) {
        if (node == null) {
            return null;
        }
        if (key < node.key) {
            node.left = delete(node.left, key);
        } else if (key > node.key) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }

            // При двух потомках заменяем ключ минимумом правого поддерева.
            node.key = minimum(node.right).key;
            node.right = delete(node.right, node.key);
        }
        return node;
    }

    static Node minimum(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    static Node maximum(Node node) {
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    // Симметричный обход выводит ключи в порядке возрастания.
    static void printInOrder(Node root) {
        ArrayDeque<Node> stack = new ArrayDeque<>();
        Node node = root;
        while (node != null || !stack.isEmpty()) {
            while (node != null) {
                stack.push(node);
                node = node.left;
            }
            node = stack.pop();
            System.out.print(node.key + " ");
            node = node.right;
        }
        System.out.println();
    }

    static int height(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + Math.max(height(node.left), height(node.right));
    }

    static int size(Node node) {
        if (node == null) {
            return 0;
        }
        return 1 + size(node.left) + size(node.right);
    }

    static int width(Node root) {
        if (root == null) {
            return 0;
        }
        Queue<Node> queue = new ArrayDeque<>();
        queue.add(root);
        int width = 0;
        while (!queue.isEmpty()) {
            int levelSize = queue.size();
            width = Math.max(width, levelSize);
            for (int i = 0; i < levelSize; i++) {
                Node node = queue.remove();
                if (node.left != null) {
                    queue.add(node.left);
                }
                if (node.right != null) {
                    queue.add(node.right);
                }
            }
        }
        return width;
    }

    static void reverse(Node node) {
        if (node != null) {
            Node left = node.left;
            node.left = node.right;
            node.right = left;
            reverse(node.left);
            reverse(node.right);
        }
    }

    static boolean sameTree(Node a, Node b) {
        if (a == null || b == null) {
            return a == b;
        }
        return a.key == b.key && sameTree(a.left, b.left) && sameTree(a.right, b.right);
    }

    static boolean isBST(Node node, long min, long max) {
        return node == null || (node.key > min && node.key < max
                && isBST(node.left, min, node.key) && isBST(node.right, node.key, max));
    }

    private static Node addNumbers(Node root) {
        for (int key = 1; key <= 64; key += 2) {
            root = insert(root, key);
        }
        for (int key = 2; key <= 64; key += 2) {
            root = insert(root, key);
        }
        return root;
    }

    public static void main(String[] args) {
        int[] keys = {8, 4, 12, 2, 6, 10, 14, 1, 3, 5};
        Node root = null;
        Node copy = null;
        for (int key : keys) {
            root = insert(root, key);
            copy = insert(copy, key);
        }

        System.out.print("Дерево из 10 узлов: ");
        printInOrder(root);
        System.out.println("Число узлов: " + size(root) + ", ширина: " + width(root));
        System.out.println("Минимум: " + minimum(root).key + ", максимум: " + maximum(root).key);
        reverse(copy);
        reverse(copy);
        System.out.println("Совпадают после двух отражений: " + sameTree(root, copy));

        root = delete(root, 4);
        System.out.print("После удаления 4: ");
        printInOrder(root);
        System.out.println("Ключ 4 остался: " + contains(root, 4));
        System.out.println("Это поисковое дерево: " + isBST(root, Long.MIN_VALUE, Long.MAX_VALUE));

        // После удаления ссылок узлы доступны сборщику мусора Java.
        root = null;
        copy = null;
        System.out.println("Узлов после очистки: " + size(root));

        Node first = addNumbers(null);
        Node second = insert(insert(insert(null, 32), 16), 48);
        second = addNumbers(second);
        System.out.println("Высота первого дерева: " + height(first) + " уровней");
        System.out.println("Высота второго дерева: " + height(second) + " уровней");
    }
}
