import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

// Практическая работа 23. Очередь
public class Practice23 {
    // Очередь работает по принципу FIFO. Индексы и узлы скрыты внутри классов.
    interface Queue {
        // Предусловие: value != null. После вызова элемент в конце, размер на 1 больше.
        void enqueue(Object value);

        // Предусловие: очередь не пуста. Возвращает первый элемент, очередь не меняется.
        Object element();

        // Предусловие: очередь не пуста. Возвращает и удаляет первый элемент.
        Object dequeue();

        // Возвращают текущий размер и признак пустоты, не меняя очередь.
        int size();
        boolean isEmpty();

        // Предусловий нет. После вызова размер равен нулю.
        void clear();
    }

    // Задача 1. Циклическая очередь на массиве
    static class ArrayQueue extends AbstractQueue {
        private Object[] data = new Object[4];
        private int head;

        // Инвариант: 0 <= size <= data.length, 0 <= head < data.length.
        // Элемент с номером i хранится в data[(head + i) % data.length].
        @Override
        protected void addLast(Object value) {
            if (size() == data.length) {
                Object[] expanded = new Object[data.length * 2];
                for (int i = 0; i < size(); i++) {
                    expanded[i] = data[(head + i) % data.length];
                }
                data = expanded;
                head = 0;
            }
            data[(head + size()) % data.length] = value;
        }

        @Override
        protected Object first() {
            return data[head];
        }

        @Override
        protected void removeFirst() {
            data[head] = null;
            head = (head + 1) % data.length;
        }

        @Override
        protected void reset() {
            Arrays.fill(data, null);
            head = 0;
        }
    }

    // Модуль хранит одну общую очередь. Операции имеют тот же контракт.
    static class ArrayQueueModule {
        private static final ArrayQueue queue = new ArrayQueue();

        static void enqueue(Object value) { queue.enqueue(value); }
        static Object element() { return queue.element(); }
        static Object dequeue() { return queue.dequeue(); }
        static int size() { return queue.size(); }
        static boolean isEmpty() { return queue.isEmpty(); }
        static void clear() { queue.clear(); }
    }

    // В АТД экземпляр явно передаётся первым аргументом каждой операции.
    static class ArrayQueueADT {
        private final ArrayQueue queue = new ArrayQueue();

        static void enqueue(ArrayQueueADT adt, Object value) { adt.queue.enqueue(value); }
        static Object element(ArrayQueueADT adt) { return adt.queue.element(); }
        static Object dequeue(ArrayQueueADT adt) { return adt.queue.dequeue(); }
        static int size(ArrayQueueADT adt) { return adt.queue.size(); }
        static boolean isEmpty(ArrayQueueADT adt) { return adt.queue.isEmpty(); }
        static void clear(ArrayQueueADT adt) { adt.queue.clear(); }
    }

    // Задача 2. Общий класс и очередь на связанных узлах
    abstract static class AbstractQueue implements Queue {
        private int size;

        // Инвариант: size всегда равен числу элементов и не бывает отрицательным.
        public void enqueue(Object value) {
            addLast(Objects.requireNonNull(value, "Элемент не может быть null"));
            size++;
        }

        public Object element() {
            if (isEmpty()) {
                throw new NoSuchElementException("Очередь пуста");
            }
            return first();
        }

        public Object dequeue() {
            Object value = element();
            removeFirst();
            size--;
            return value;
        }

        public int size() { return size; }
        public boolean isEmpty() { return size == 0; }

        public void clear() {
            reset();
            size = 0;
        }

        protected abstract void addLast(Object value);
        protected abstract Object first();
        protected abstract void removeFirst();
        protected abstract void reset();
    }

    static class LinkedQueue extends AbstractQueue {
        private Node head;
        private Node tail;

        // В пустой очереди head и tail равны null. Иначе tail — последний узел.
        private static class Node {
            private final Object value;
            private Node next;

            Node(Object value) {
                this.value = value;
            }
        }

        @Override
        protected void addLast(Object value) {
            Node node = new Node(value);
            if (tail == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
        }

        @Override
        protected Object first() {
            return head.value;
        }

        @Override
        protected void removeFirst() {
            head = head.next;
            if (head == null) {
                tail = null;
            }
        }

        @Override
        protected void reset() {
            head = null;
            tail = null;
        }
    }

    public static void main(String[] args) {
        testQueue(new ArrayQueue());
        testQueue(new LinkedQueue());

        ArrayQueueModule.clear();
        check(ArrayQueueModule.isEmpty());
        ArrayQueueModule.enqueue("А");
        ArrayQueueModule.enqueue("Б");
        check(ArrayQueueModule.size() == 2);
        check(ArrayQueueModule.element().equals("А"));
        check(ArrayQueueModule.dequeue().equals("А"));
        ArrayQueueModule.clear();
        check(ArrayQueueModule.isEmpty());

        ArrayQueueADT first = new ArrayQueueADT();
        ArrayQueueADT second = new ArrayQueueADT();
        ArrayQueueADT.enqueue(first, 1);
        ArrayQueueADT.enqueue(second, 2);
        check(ArrayQueueADT.element(first).equals(1));
        check(ArrayQueueADT.dequeue(second).equals(2));
        check(ArrayQueueADT.isEmpty(second));
        check(ArrayQueueADT.size(first) == 1);
        ArrayQueueADT.clear(first);
        check(ArrayQueueADT.isEmpty(first));

        System.out.println("Проверки очередей пройдены");
    }

    private static void testQueue(Queue queue) {
        check(queue.isEmpty());
        try {
            queue.dequeue();
            throw new AssertionError("Из пустой очереди нельзя удалить элемент");
        } catch (NoSuchElementException expected) {
            check(queue.isEmpty());
        }

        // Для массива проверяем переход через конец и расширение после перехода.
        for (int i = 0; i < 4; i++) {
            queue.enqueue(i);
        }
        check(queue.dequeue().equals(0));
        check(queue.dequeue().equals(1));
        for (int i = 4; i < 7; i++) {
            queue.enqueue(i);
        }
        check(queue.size() == 5);
        check(queue.element().equals(2));
        for (int i = 2; i < 7; i++) {
            check(queue.dequeue().equals(i));
        }
        check(queue.isEmpty());

        queue.enqueue("первый");
        queue.clear();
        check(queue.isEmpty());
        queue.enqueue("снова");
        check(queue.dequeue().equals("снова"));
    }

    private static void check(boolean condition) {
        if (!condition) {
            throw new AssertionError("Ошибка в работе очереди");
        }
    }
}
