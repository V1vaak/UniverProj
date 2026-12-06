import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

// Практическая работа №28
public class Practice28 {
    // Задание 1. Преобразование HashSet в TreeSet
    public static TreeSet<Integer> toTreeSet(HashSet<Integer> source) {
        return new TreeSet<>(source);
    }

    // Задание 2. Словарь фамилий и имён
    public static HashMap<String, String> createMap() {
        HashMap<String, String> people = new HashMap<>();
        people.put("Новиков", "Алексей");
        people.put("Иванов", "Иван");
        people.put("Петров", "Алексей");
        people.put("Сидоров", "Дмитрий");
        people.put("Смирнов", "Иван");
        people.put("Кузнецов", "Сергей");
        people.put("Попов", "Александр");
        people.put("Васильев", "Михаил");
        people.put("Морозов", "Антон");
        people.put("Волков", "Денис");
        return people;
    }

    public static int getSameFirstNameCount(Map<String, String> people) {
        return countRepeating(people.values());
    }

    public static int getSameLastNameCount(Map<String, String> people) {
        // Фамилия служит ключом, поэтому в этой Map фамилии уникальны.
        return countRepeating(people.keySet());
    }

    private static int countRepeating(Collection<String> names) {
        Map<String, Integer> counts = new HashMap<>();
        for (String name : names) {
            counts.put(name, counts.getOrDefault(name, 0) + 1);
        }

        int people = 0;
        for (int count : counts.values()) {
            if (count > 1) {
                people += count;
            }
        }
        return people;
    }

    // Задание 3. Хеш-таблица с ключами double
    static class DoubleHashTable {
        private static final int BUCKET_COUNT = 8;
        private final List<List<Entry>> table = new ArrayList<>();

        private static class Entry {
            private final double key;
            private String value;

            Entry(double key, String value) {
                this.key = key;
                this.value = value;
            }
        }

        DoubleHashTable() {
            for (int i = 0; i < BUCKET_COUNT; i++) {
                table.add(new ArrayList<>());
            }
        }

        private int hash(double key) {
            return Math.floorMod(Double.hashCode(key), BUCKET_COUNT);
        }

        void put(double key, String value) {
            List<Entry> bucket = table.get(hash(key));
            for (Entry entry : bucket) {
                if (Double.compare(entry.key, key) == 0) {
                    entry.value = value;
                    return;
                }
            }
            bucket.add(new Entry(key, value));
        }

        String get(double key) {
            for (Entry entry : table.get(hash(key))) {
                if (Double.compare(entry.key, key) == 0) {
                    return entry.value;
                }
            }
            return null;
        }
    }

    public static void main(String[] args) {
        HashSet<Integer> numbers = new HashSet<>(List.of(8, 3, 1, 5));
        TreeSet<Integer> sorted = toTreeSet(numbers);
        if (!new ArrayList<>(sorted).equals(List.of(1, 3, 5, 8))) {
            throw new AssertionError("Ошибка преобразования в TreeSet");
        }

        Map<String, String> people = createMap();
        if (people.size() != 10 || getSameFirstNameCount(people) != 4
                || getSameLastNameCount(people) != 0) {
            throw new AssertionError("Ошибка подсчёта имён и фамилий");
        }

        DoubleHashTable table = new DoubleHashTable();
        // У 1.5 и 2.5 одинаковый индекс корзины, но ключи разные.
        table.put(1.5, "первое");
        table.put(2.5, "второе");
        table.put(-3.25, "третье");
        table.put(1.5, "изменено");

        if (!"изменено".equals(table.get(1.5)) || !"второе".equals(table.get(2.5))
                || !"третье".equals(table.get(-3.25)) || table.get(0.75) != null) {
            throw new AssertionError("Ошибка в хеш-таблице");
        }
    }
}
