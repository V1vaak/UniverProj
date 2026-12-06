import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

// Практическая работа №27
public class hashtab {
    private static final int BUCKET_COUNT = 8;
    private final List<List<Entry>> table = new ArrayList<>();

    private static class Entry {
        private final String key;
        private String value;

        Entry(String key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    // Задание 1. Словарь на хеш-таблице
    public hashtab() {
        hashtabInit();
    }

    public void hashtabInit() {
        table.clear();
        for (int i = 0; i < BUCKET_COUNT; i++) {
            table.add(new ArrayList<>());
        }
    }

    public int hashtabHash(String key) {
        return Math.floorMod(key.hashCode(), BUCKET_COUNT);
    }

    public void hashtabAdd(String key, String value) {
        List<Entry> bucket = table.get(hashtabHash(key));
        // При совпадении индексов сравниваем сами ключи.
        for (Entry entry : bucket) {
            if (entry.key.equals(key)) {
                entry.value = value;
                return;
            }
        }
        bucket.add(new Entry(key, value));
    }

    public String hashtabLookup(String key) {
        for (Entry entry : table.get(hashtabHash(key))) {
            if (entry.key.equals(key)) {
                return entry.value;
            }
        }
        return null;
    }

    public boolean hashtabDelete(String key) {
        List<Entry> bucket = table.get(hashtabHash(key));
        for (int i = 0; i < bucket.size(); i++) {
            if (bucket.get(i).key.equals(key)) {
                bucket.remove(i);
                return true;
            }
        }
        return false;
    }

    public static void main(String[] args) {
        // Задание 2. Создаём и проверяем словарь из 10 элементов
        hashtab dictionary = new hashtab();
        for (int i = 1; i <= 10; i++) {
            dictionary.hashtabAdd("key" + i, "value" + i);
        }
        for (int i = 1; i <= 10; i++) {
            if (!("value" + i).equals(dictionary.hashtabLookup("key" + i))) {
                throw new AssertionError("Потерян ключ key" + i);
            }
        }

        // Задание 3. Поиск и удаление
        System.out.println("Поиск key3: " + dictionary.hashtabLookup("key3"));
        System.out.println("Удалён key3: " + dictionary.hashtabDelete("key3"));
        System.out.println("Поиск после удаления: " + dictionary.hashtabLookup("key3"));

        // Задание 4. Приоритетная очередь на Set
        // Меньшее число означает более высокий приоритет.
        int[] values = {8, 3, 10, 2, 6, 9, 1, 7, 5, 4};
        TreeSet<Integer> queue = new TreeSet<>();
        for (int value : values) {
            queue.add(value);
        }

        System.out.println("Первые три элемента по приоритету:");
        for (int i = 0; i < 3; i++) {
            System.out.println(queue.pollFirst());
        }
    }
}
