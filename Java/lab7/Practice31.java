import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

// Практическая работа №31. 2–3 дерево микропроцессоров
public class Practice31 {
    static class Processor {
        final int key;
        final String name;
        final double clock;
        final int cache;
        final double bus;
        final int specInt;
        final int specFp;

        Processor(String line) {
            String[] fields = line.split(",", -1);
            if (fields.length != 7) {
                throw new IllegalArgumentException("Ожидается 7 полей через запятую");
            }
            key = Integer.parseInt(fields[0].trim());
            name = fields[1].trim();
            clock = Double.parseDouble(fields[2].trim());
            cache = Integer.parseInt(fields[3].trim());
            bus = Double.parseDouble(fields[4].trim());
            specInt = Integer.parseInt(fields[5].trim());
            specFp = Integer.parseInt(fields[6].trim());
            if (key <= 0 || name.isEmpty() || name.length() > 30 || cache < 0
                    || !Double.isFinite(clock) || clock <= 0
                    || !Double.isFinite(bus) || bus <= 0 || specInt <= 0 || specFp <= 0) {
                throw new IllegalArgumentException("Неверные данные процессора");
            }
        }

        @Override
        public String toString() {
            return key + ", " + name + ", " + clock + ", " + cache
                    + ", " + bus + ", " + specInt + ", " + specFp;
        }
    }

    static class Node {
        final Processor record;
        final List<Node> children = new ArrayList<>();
        int firstKey;

        Node(Processor record) {
            this.record = record;
            firstKey = record.key;
        }

        Node(Node left, Node right) {
            record = null;
            children.add(left);
            children.add(right);
            updateKey();
        }

        boolean isLeaf() {
            return record != null;
        }

        void updateKey() {
            firstKey = children.get(0).firstKey;
        }

        // Разделители — минимальные ключи второго и третьего поддеревьев.
        int childIndex(int key) {
            int index = 0;
            while (index + 1 < children.size() && key >= children.get(index + 1).firstKey) {
                index++;
            }
            return index;
        }

        String label() {
            if (isLeaf()) {
                return String.valueOf(firstKey);
            }
            return children.get(1).firstKey + " "
                    + (children.size() == 3 ? String.valueOf(children.get(2).firstKey) : "–");
        }
    }

    static class Tree {
        Node root;

        boolean contains(int key) {
            Node node = root;
            while (node != null && !node.isLeaf()) {
                node = node.children.get(node.childIndex(key));
            }
            return node != null && node.firstKey == key;
        }

        boolean add(Processor record) {
            if (contains(record.key)) {
                return false;
            }
            Node leaf = new Node(record);
            if (root == null) {
                root = leaf;
            } else if (root.isLeaf()) {
                root = leaf.firstKey < root.firstKey ? new Node(leaf, root) : new Node(root, leaf);
            } else {
                Node right = insert(root, leaf);
                if (right != null) {
                    root = new Node(root, right);
                }
            }
            return true;
        }

        // Возвращает правую половину, если узел пришлось разделить.
        private Node insert(Node node, Node leaf) {
            int index = node.childIndex(leaf.firstKey);
            Node child = node.children.get(index);
            if (child.isLeaf()) {
                int position = leaf.firstKey < child.firstKey ? index : index + 1;
                node.children.add(position, leaf);
            } else {
                Node right = insert(child, leaf);
                if (right != null) {
                    node.children.add(index + 1, right);
                }
            }
            node.updateKey();
            if (node.children.size() == 4) {
                Node right = new Node(node.children.get(2), node.children.get(3));
                node.children.subList(2, 4).clear();
                return right;
            }
            return null;
        }

        boolean delete(int key) {
            if (!contains(key)) {
                return false;
            }
            if (root.isLeaf()) {
                root = null;
            } else {
                remove(root, key);
                if (root.children.size() == 1) {
                    root = root.children.get(0);
                }
            }
            return true;
        }

        private void remove(Node node, int key) {
            int index = node.childIndex(key);
            Node child = node.children.get(index);
            if (child.isLeaf()) {
                node.children.remove(index);
            } else {
                remove(child, key);
                if (child.children.size() == 1) {
                    rebalance(node, index);
                }
            }
            node.updateKey();
        }

        // Сначала пробуем взять потомка у соседа. Если сосед не может поделиться, сливаем узлы.
        private void rebalance(Node parent, int index) {
            Node node = parent.children.get(index);
            Node left = index > 0 ? parent.children.get(index - 1) : null;
            Node right = index + 1 < parent.children.size() ? parent.children.get(index + 1) : null;

            if (left != null && left.children.size() == 3) {
                node.children.add(0, left.children.remove(2));
                node.updateKey();
            } else if (right != null && right.children.size() == 3) {
                node.children.add(right.children.remove(0));
                right.updateKey();
            } else if (left != null) {
                left.children.add(node.children.get(0));
                parent.children.remove(index);
            } else {
                node.children.addAll(right.children);
                parent.children.remove(index + 1);
            }
        }

        List<String> fileLines() {
            List<String> lines = new ArrayList<>();
            for (Visit visit : walk(false)) {
                if (visit.node.isLeaf()) {
                    lines.add(visit.node.record.toString());
                }
            }
            return lines;
        }

        List<String> listing(int mode) {
            boolean postOrder = mode == 3 || mode == 5;
            List<Visit> visits = walk(postOrder);
            List<String> lines = new ArrayList<>();
            if (mode == 1 || mode == 2) {
                List<List<String>> levels = new ArrayList<>();
                for (Visit visit : visits) {
                    while (levels.size() < visit.level) {
                        levels.add(new ArrayList<>());
                    }
                    levels.get(visit.level - 1).add(visit.node.label());
                }
                for (int i = 0; i < levels.size(); i++) {
                    int level = mode == 1 ? levels.size() - 1 - i : i;
                    lines.add(String.join(", ", levels.get(level)));
                }
            } else {
                List<String> labels = new ArrayList<>();
                for (Visit visit : visits) {
                    String label = visit.node.label();
                    if (mode == 5 || mode == 6) {
                        label += " (уровень " + visit.level + ")";
                    }
                    labels.add(label);
                }
                if (!labels.isEmpty()) {
                    lines.add(String.join(", ", labels));
                }
            }
            return lines;
        }

        // Печать использует явный стек, в том числе для обхода от листьев к корню.
        private List<Visit> walk(boolean postOrder) {
            List<Visit> result = new ArrayList<>();
            ArrayDeque<Visit> stack = new ArrayDeque<>();
            if (root != null) {
                stack.push(new Visit(root, 1, false));
            }
            while (!stack.isEmpty()) {
                Visit visit = stack.pop();
                if (postOrder && !visit.ready && !visit.node.isLeaf()) {
                    stack.push(new Visit(visit.node, visit.level, true));
                } else {
                    result.add(visit);
                }

                if (!visit.ready) {
                    List<Node> children = visit.node.children;
                    for (int i = children.size() - 1; i >= 0; i--) {
                        stack.push(new Visit(children.get(i), visit.level + 1, false));
                    }
                }
            }
            return result;
        }
    }

    static class Visit {
        final Node node;
        final int level;
        final boolean ready;

        Visit(Node node, int level, boolean ready) {
            this.node = node;
            this.level = level;
            this.ready = ready;
        }
    }

    // Аргумент 1: режим печати 1–6 (по умолчанию 6). Аргумент 2: путь к PROCS.TXT.
    public static void main(String[] args) throws IOException {
        if (args.length > 0 && !args[0].matches("[1-6]")) {
            System.out.println("Режим печати должен быть от 1 до 6");
            return;
        }

        int mode = args.length == 0 ? 6 : Integer.parseInt(args[0]);
        Path file = Path.of(args.length < 2 ? "PROCS.TXT" : args[1]);
        Tree tree = new Tree();
        if (Files.exists(file)) {
            for (String line : Files.readAllLines(file)) {
                if (!line.isBlank()) {
                    Processor record = new Processor(line);
                    if (!tree.add(record)) {
                        System.out.println("Повтор ключа в файле: " + record.key);
                    }
                }
            }
        } else {
            System.out.println("PROCS.TXT отсутствует. Начинаем с пустого дерева.");
        }

        System.out.println("Команды: L, A n, D n, S, E");
        try (Scanner input = new Scanner(System.in)) {
            while (input.hasNextLine()) {
                String line = input.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] command = line.split("\\s+", 2);
                try {
                    switch (command[0].toUpperCase(Locale.ROOT)) {
                        case "L" -> {
                            List<String> lines = tree.listing(mode);
                            if (lines.isEmpty()) {
                                System.out.println("Дерево пустое");
                            }
                            for (String text : lines) {
                                System.out.println(text);
                            }
                        }
                        case "D" -> {
                            int key = commandKey(command);
                            System.out.println(tree.delete(key) ? "Запись удалена" : "Ключ не найден");
                        }
                        case "A" -> {
                            int key = commandKey(command);
                            if (tree.contains(key)) {
                                System.out.println("Ключ уже существует");
                            } else {
                                System.out.println("Введите через запятую: название, частота, кеш, шина, SPECint, SPECfp");
                                if (!input.hasNextLine()) {
                                    return;
                                }
                                tree.add(new Processor(key + ", " + input.nextLine()));
                                System.out.println("Запись добавлена");
                            }
                        }
                        case "S" -> {
                            Files.write(file, tree.fileLines());
                            System.out.println("Файл сохранён");
                        }
                        case "E" -> { return; }
                        default -> System.out.println("Неизвестная команда");
                    }
                } catch (IllegalArgumentException | IOException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }
        }
    }

    private static int commandKey(String[] command) {
        if (command.length != 2) {
            throw new IllegalArgumentException("Укажите ключ записи");
        }
        int key = Integer.parseInt(command[1]);
        if (key <= 0) {
            throw new IllegalArgumentException("Ключ должен быть положительным");
        }
        return key;
    }
}
