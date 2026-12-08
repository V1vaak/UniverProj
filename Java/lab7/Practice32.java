import java.util.Arrays;
import java.util.Scanner;

// Практическая работа №32. Перестановки Джонсона — Троттера
public class Practice32 {
    public static void main(String[] args) {
        int n;
        try (Scanner input = new Scanner(System.in)) {
            n = input.nextInt();
        }

        if (n < 1) {
            System.out.println("Введите положительное n");
            return;
        }

        int[] numbers = new int[n];
        int[] direction = new int[n + 1];  // Направление хранится по значению числа.
        Arrays.fill(direction, -1);
        for (int i = 0; i < n; i++) {
            numbers[i] = i + 1;
        }

        System.out.println(Arrays.toString(numbers));
        int index = largestMobile(numbers, direction);
        while (index != -1) {
            int mobile = numbers[index];
            int neighbor = index + direction[mobile];
            numbers[index] = numbers[neighbor];
            numbers[neighbor] = mobile;

            for (int value = mobile + 1; value <= n; value++) {
                direction[value] = -direction[value];
            }

            System.out.println(Arrays.toString(numbers));
            index = largestMobile(numbers, direction);
        }
    }

    private static int largestMobile(int[] numbers, int[] direction) {
        int best = -1;
        for (int i = 0; i < numbers.length; i++) {
            int value = numbers[i];
            int neighbor = i + direction[value];
            if (neighbor >= 0 && neighbor < numbers.length && value > numbers[neighbor]
                    && (best == -1 || value > numbers[best])) {
                best = i;
            }
        }
        return best;
    }
}
