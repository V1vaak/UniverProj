import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.util.NoSuchElementException;
import javax.swing.*;

// Практическая работа 22. Стек и калькулятор ОПН
public class Practice22 {
    public static void main(String[] args) {
        runTests();
        if (args.length == 0) {
            SwingUtilities.invokeLater(() ->
                    new CalculatorController(new CalculatorModel(), new CalculatorView()));
        }
    }

    // Задача 1. Стек на массиве
    static class NumberStack {
        private final double[] values;
        private int size;

        NumberStack(int capacity) {
            values = new double[capacity];
        }

        void push(double value) {
            if (size == values.length) {
                throw new IllegalStateException("Стек заполнен");
            }
            values[size++] = value;
        }

        double pop() {
            if (size == 0) {
                throw new NoSuchElementException("Невозможно выполнить POP для пустого стека");
            }
            return values[--size];
        }

        int size() {
            return size;
        }
    }

    static class CalculatorModel {
        double calculate(String expression) {
            if (expression == null || expression.isBlank()) {
                throw new IllegalArgumentException("Введите выражение");
            }

            String[] tokens = expression.trim().split("\\s+");
            NumberStack stack = new NumberStack(tokens.length);
            for (String token : tokens) {
                switch (token) {
                    case "+", "-", "*", "/" -> {
                        // Правый операнд был добавлен в стек позже левого.
                        double right = stack.pop();
                        double left = stack.pop();
                        stack.push(apply(token, left, right));
                    }
                    default -> {
                        double number;
                        try {
                            number = Double.parseDouble(token);
                        } catch (NumberFormatException e) {
                            throw new IllegalArgumentException("Неверное число или операция: " + token);
                        }
                        if (!Double.isFinite(number)) {
                            throw new IllegalArgumentException("Число должно быть конечным");
                        }
                        stack.push(number);
                    }
                }
            }

            if (stack.size() != 1) {
                throw new IllegalArgumentException("В выражении остались лишние числа");
            }
            return stack.pop();
        }

        private double apply(String operation, double left, double right) {
            if (operation.equals("/") && right == 0) {
                throw new ArithmeticException("Деление на ноль");
            }
            double result = switch (operation) {
                case "+" -> left + right;
                case "-" -> left - right;
                case "*" -> left * right;
                default -> left / right;
            };
            if (!Double.isFinite(result)) {
                throw new ArithmeticException("Результат выходит за пределы double");
            }
            return result;
        }
    }

    // Задача 2. Интерфейс и контроллер MVC
    static class CalculatorView {
        private final JFrame window = new JFrame("Калькулятор ОПН");
        private final JTextField input = new JTextField("2 3 * 4 5 * +", 22);
        private final JButton button = new JButton("Вычислить");
        private final JLabel result = new JLabel("Числа и операции вводятся через пробел");

        CalculatorView() {
            JPanel panel = new JPanel(new BorderLayout(8, 8));
            panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            panel.add(input, BorderLayout.CENTER);
            panel.add(button, BorderLayout.EAST);
            panel.add(result, BorderLayout.SOUTH);
            window.setContentPane(panel);
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.getRootPane().setDefaultButton(button);
            window.pack();
            window.setSize(520, window.getHeight());
            window.setLocationRelativeTo(null);
        }

        void onCalculate(ActionListener listener) {
            button.addActionListener(listener);
        }

        String expression() {
            return input.getText();
        }

        void showResult(String message) {
            result.setText(message);
        }
    }

    static class CalculatorController {
        CalculatorController(CalculatorModel model, CalculatorView view) {
            view.onCalculate(event -> {
                try {
                    view.showResult("Ответ: " + model.calculate(view.expression()));
                } catch (IllegalArgumentException | ArithmeticException | NoSuchElementException e) {
                    view.showResult(e.getMessage());
                }
            });
            view.window.setVisible(true);
        }
    }

    // Задача 3. Проверка вычислений и ошибочного ввода
    static void runTests() {
        CalculatorModel calculator = new CalculatorModel();
        check(calculator.calculate("2 3 * 4 5 * +") == 26);
        check(calculator.calculate("9 2 - 7 /") == 1);
        check(calculator.calculate("-2.5 0.5 +") == -2);

        expectError(() -> calculator.calculate("1 2 + *"), NoSuchElementException.class);
        expectError(() -> calculator.calculate("2 0 /"), ArithmeticException.class);
        expectError(() -> calculator.calculate("1 2"), IllegalArgumentException.class);
        expectError(() -> calculator.calculate("1 abc +"), IllegalArgumentException.class);
        expectError(() -> calculator.calculate(""), IllegalArgumentException.class);

        NumberStack stack = new NumberStack(1);
        expectError(stack::pop, NoSuchElementException.class);
        stack.push(5);
        expectError(() -> stack.push(6), IllegalStateException.class);
        check(stack.pop() == 5);
        System.out.println("Проверки калькулятора пройдены");
    }

    static void check(boolean condition) {
        if (!condition) {
            throw new AssertionError("Неправильный результат");
        }
    }

    static void expectError(Runnable action, Class<? extends RuntimeException> expected) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (expected.isInstance(e)) {
                return;
            }
            throw new AssertionError("Неожиданная ошибка", e);
        }
        throw new AssertionError("Ожидалась ошибка " + expected.getSimpleName());
    }
}
