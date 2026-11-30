//Задача 1
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        Integer[] ints = {1, 2, 3};
        String[] strings = {"a", "b", "c"};

        System.out.println(arrayToList(ints));
        System.out.println(arrayToList(strings));
    }

    static <T> ArrayList<T> arrayToList(T[] array) {
        ArrayList<T> list = new ArrayList<>();
        for (T item : array) {
            list.add(item);
        }
        return list;
    }
}
//Задача 2
public class Main {
    public static void main(String[] args) {
        GenericBox<Integer> intBox = new GenericBox<>(new Integer[]{1, 2, 3});
        System.out.println(intBox.get(0));
        
        GenericBox<String> strBox = new GenericBox<>(new String[]{"Hello", "World"});
        System.out.println(strBox.get(1));
    }
}

class GenericBox<T> {
    private T[] array;

    public GenericBox(T[] array) {
        this.array = array;
    }

    public T get(int index) {
        if (index >= 0 && index < array.length) {
            return array[index];
        }
        throw new IndexOutOfBoundsException();
    }
}
//Задача 3
public class Main {
    public static void main(String[] args) {
        Integer[] ints = {10, 20, 30};
        String[] strings = {"A", "B", "C"};

        System.out.println(getElement(ints, 1));
        System.out.println(getElement(strings, 2));
    }

    static <T> T getElement(T[] array, int index) {
        if (index >= 0 && index < array.length) {
            return array[index];
        }
        throw new IndexOutOfBoundsException("Неверный индекс: " + index);
    }
}




//Задача 4
import java.io.File;
import java.util.ArrayList;

public class Main {
    public static void main(String[] args) {
        ArrayList<File> files = listFilesFromDir(".");
        
        if (files.isEmpty()) {
            System.out.println("Каталог пуст или не существует.");
            return;
        }

        System.out.println("Первые 5 элементов каталога:");
        for (int i = 0; i < Math.min(5, files.size()); i++) {
            System.out.println(files.get(i).getName());
        }
    }

    static ArrayList<File> listFilesFromDir(String path) {
        ArrayList<File> result = new ArrayList<>();
        File dir = new File(path);
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                result.add(f);
            }
        }
        return result;
    }
}
