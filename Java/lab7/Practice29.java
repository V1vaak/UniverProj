import java.util.Scanner;

// Практическая работа №29. Графы
public class Practice29 {
    private static final int INF = 1_000_000_000;

    public static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            int n = input.nextInt();
            int[][] matrix = new int[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    matrix[i][j] = input.nextInt();
                }
            }

            // По умолчанию решаем задачу «Города и дороги». Аргумент paths — кратчайшие пути.
            if (args.length > 0 && args[0].equals("paths")) {
                printPaths(shortestPaths(matrix));
            } else {
                System.out.println(countRoads(matrix));
            }
        }
    }

    // Неориентированная дорога отмечена дважды. Берём половину матрицы.
    static int countRoads(int[][] matrix) {
        int roads = 0;
        for (int i = 0; i < matrix.length; i++) {
            for (int j = i + 1; j < matrix.length; j++) {
                roads += matrix[i][j];
            }
        }
        return roads;
    }

    // Флойд — Уоршелл. Проверяем пути через каждую промежуточную вершину k.
    static int[][] shortestPaths(int[][] matrix) {
        int n = matrix.length;
        int[][] distance = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                // Как в листинге методички, учитываются пути хотя бы из одной дуги.
                distance[i][j] = matrix[i][j] == 0 ? INF : matrix[i][j];
            }
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    distance[i][j] = Math.min(distance[i][j], distance[i][k] + distance[k][j]);
                }
            }
        }
        return distance;
    }

    private static void printPaths(int[][] distance) {
        for (int[] row : distance) {
            for (int j = 0; j < row.length; j++) {
                if (j > 0) {
                    System.out.print(" ");
                }
                System.out.print(row[j] == INF ? 0 : row[j]);
            }
            System.out.println();
        }
    }
}
