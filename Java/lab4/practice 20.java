//Задача 1
public class Main {
    public static void main(String[] args) {
        GenericBox<Integer> intBox = new GenericBox<>();
        intBox.set(100);
        System.out.println(intBox.get());

        GenericBox<String> strBox = new GenericBox<>();
        strBox.set("Hello");
        System.out.println(strBox.get());
    }
}

class GenericBox<T> {
    private T value;

    public void set(T value) {
        this.value = value;
    }

    public T get() {
        return value;
    }
}


//Задача 2
public class Main {
    public static void main(String[] args) {
        Pair<String, Integer> pair = new Pair<>("age", 25);
        System.out.println(pair);
    }
}

class Pair<K, V> {
    private K key;
    private V value;

    public Pair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public String toString() {
        return "Pair{" + key + "=" + value + "}";
    }
}


//Задача 3
public class Main {
    public static void main(String[] args) {
        Integer[] ints = {1, 2, 3, 4};
        swap(ints, 0, 3);
        for (Integer i : ints) System.out.print(i + " ");
        System.out.println();

        String[] strs = {"A", "B", "C"};
        swap(strs, 0, 2);
        for (String s : strs) System.out.print(s + " ");
    }

    static <T> void swap(T[] array, int i, int j) {
        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
}


//Задача 5
import java.util.*;

public class Main {
    public static void main(String[] args) {
        List<String> list = Solution.newArrayList("a", "b", "c");
        Set<Integer> set = Solution.newHashSet(1, 2, 3);
        Map<String, Integer> map = Solution.newHashMap("key", "val", 10);

        System.out.println(list);
        System.out.println(set);
        System.out.println(map);
    }
}

class Solution {
    public static <T> ArrayList<T> newArrayList(T... elements) {
        return new ArrayList<>(Arrays.asList(elements));
    }

    public static <T> HashSet<T> newHashSet(T... elements) {
        return new HashSet<>(Arrays.asList(elements));
    }

    public static <K, V> HashMap<K, V> newHashMap(K key, V value, V dummy) {
        HashMap<K, V> map = new HashMap<>();
        map.put(key, value);
        return map;
    }
}
